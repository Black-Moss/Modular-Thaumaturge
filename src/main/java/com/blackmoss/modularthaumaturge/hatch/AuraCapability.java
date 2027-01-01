package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.MMCR;
import cn.howxu.mmcr.api.capability.*;
import cn.howxu.mmcr.api.capability.facet.CapabilityFacet;
import cn.howxu.mmcr.api.capability.facet.OperationFacet;
import cn.howxu.mmcr.api.capability.plan.CapabilityOperation;
import cn.howxu.mmcr.api.capability.plan.CapabilityRequests;
import cn.howxu.mmcr.api.capability.plan.CapabilityResult;
import cn.howxu.mmcr.api.capability.status.*;
import cn.howxu.mmcr.publicapi.recipe.IoDirection;
import com.blackmoss.modularthaumaturge.block.HatchBlockEntity;
import com.blackmoss.modularthaumaturge.common.AuraAmounts;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import com.leclowndu93150.thaumaturge.api.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public final class AuraCapability implements MachineCapability, OperationFacet {
    public static final float MAX_PER_CHUNK = 32766.0F;

    private final HatchBlockEntity _port;
    private final CapabilityType _type;
    private final boolean _vis;
    private final CapabilityView _view;

    public AuraCapability(HatchBlockEntity port, CapabilityType type, boolean vis) {
        _port = port;
        _type = type;
        _vis = vis;
        _view = new CapabilityView() {
            @Override
            public CapabilityType type() {
                return _type;
            }

            @Override
            public CapabilityDirections directions() {
                return CapabilityDirections.of(_port.ioType());
            }

            @Override
            public Set<Class<? extends CapabilityFacet>> facets() {
                return Set.of(OperationFacet.class);
            }
        };
    }

    private static List<BlockPos> chunkPositions(Level level, BlockPos center, int range) {
        int centerX = center.getX() >> 4;
        int centerZ = center.getZ() >> 4;
        List<BlockPos> positions = new ArrayList<>();
        for (int x = centerX - range; x <= centerX + range; x++) {
            for (int z = centerZ - range; z <= centerZ + range; z++) {
                if (!level.hasChunk(x, z)) continue;
                positions.add(new BlockPos(x << 4, 0, z << 4));
            }
        }
        return positions;
    }

    @Override
    public CapabilityType type() {
        return _type;
    }

    @Override
    public CapabilityDirections directions() {
        return CapabilityDirections.of(_port.ioType());
    }

    @Override
    public CapabilityView view() {
        return _view;
    }

    @Override
    public CapabilityOperation prepare(CapabilityRequest request) {
        return prepareOperation(request);
    }

    @Override
    public CapabilityOperation prepareOperation(CapabilityRequest request) {
        if (!(request instanceof CapabilityRequests.ValueRequest valueRequest))
            return () -> failure(BuiltinFailureReasons.UNSUPPORTED_REQUEST, Map.of());
        IoDirection io = valueRequest.insert() ? IoDirection.OUTPUT : IoDirection.INPUT;
        return () -> {
            try (Transaction transaction = Transaction.openRoot()) {
                boolean applied = apply(io, valueRequest.amount(), 0, 0.0F, MAX_PER_CHUNK, transaction);
                if (!applied)
                    return failure(io == IoDirection.OUTPUT
                                    ? BuiltinFailureReasons.MISSING_OUTPUT : BuiltinFailureReasons.MISSING_INPUT,
                            Map.of("limit", Long.toString(_port.capacity())));
                transaction.commit();
                return CapabilityResult.successful();
            }
        };
    }

    public boolean apply(
            IoDirection io,
            long amountMilli,
            int chunkRange,
            float minPerChunk, float maxPerChunk,
            @Nullable TransactionContext transaction) {
        Level level = _port.getLevel();
        if (!(level instanceof ServerLevel serverLevel))
            return false;

        if (amountMilli > _port.capacity() * AuraAmounts.SCALE)
            return false;

        float amount = AuraAmounts.toAura(amountMilli);
        if (amount <= 0.0F)
            return true;

        List<BlockPos> positions = chunkPositions(serverLevel, _port.getBlockPos(), Math.max(0, chunkRange));
        if (io == IoDirection.INPUT)
            return drain(serverLevel, positions, amount, minPerChunk, transaction);
        return fill(serverLevel, positions, amount, Math.min(maxPerChunk, MAX_PER_CHUNK));
    }

    private boolean drain(
            ServerLevel level,
            List<BlockPos> positions,
            float amount,
            float minPerChunk,
            @Nullable TransactionContext transaction) {
        float remaining = amount;
        for (BlockPos pos : positions) {
            if (remaining <= 0.0001F) break;
            float stored = read(level, pos);
            float available = Math.max(0.0F, stored - minPerChunk);
            if (available <= 0.0F) continue;
            float toDrain = Math.min(available, remaining);
            float drained;
            if (_vis) {
                drained = transaction == null
                        ? AuraHelper.drainVis(level, pos, toDrain, false)
                        : AuraHelper.drainVis(level, pos, toDrain, transaction);
            } else {
                drained = AuraHelper.drainFlux(level, pos, toDrain, false);
            }
            remaining -= drained;
        }
        return remaining <= 0.0001F;
    }

    private boolean fill(
            ServerLevel level,
            List<BlockPos> positions,
            float amount,
            float maxPerChunk) {
        List<BlockPos> sorted = new ArrayList<>(positions);
        sorted.sort(Comparator.comparingDouble(pos -> read(level, pos)));

        float remaining = amount;
        for (BlockPos pos : sorted) {
            if (remaining <= 0.0001F) break;
            if (AuraHelper.getAuraBase(level, pos) <= 0) continue;
            float stored = read(level, pos);
            float capacity = Math.max(0.0F, maxPerChunk - stored);
            if (capacity <= 0.0F) continue;
            float toFill = Math.min(capacity, remaining);
            if (_vis) {
                AuraHelper.addVis(level, pos, toFill);
            } else {
                AuraHelper.polluteAura(level, pos, toFill, true);
            }
            remaining -= toFill;
        }
        return remaining <= 0.0001F;
    }

    private float read(Level level, BlockPos pos) {
        return _vis ? AuraHelper.getVis(level, pos) : AuraHelper.getFlux(level, pos);
    }

    private CapabilityResult failure(FailureReason reason, Map<String, String> details) {
        FailureOccurrence occurrence = FailureOccurrence.at(reason, _type.id(), FailurePhase.CAPABILITY_COMMIT,
                null, null, details);
        return CapabilityResult.failure(ExecutionStatus.blocked(
                reason == BuiltinFailureReasons.MISSING_OUTPUT ? MMCR.id("aura_output_blocked") : MMCR.id("aura_input_missing"),
                _type.id(), occurrence));
    }
}
