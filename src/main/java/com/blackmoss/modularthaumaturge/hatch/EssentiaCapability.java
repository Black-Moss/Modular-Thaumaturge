package com.blackmoss.modularthaumaturge.hatch;

import cn.howxu.mmcr.MMCR;
import cn.howxu.mmcr.api.capability.*;
import cn.howxu.mmcr.api.capability.facet.CapabilityFacet;
import cn.howxu.mmcr.api.capability.facet.OperationFacet;
import cn.howxu.mmcr.api.capability.facet.ResourceFacet;
import cn.howxu.mmcr.api.capability.plan.CapabilityOperation;
import cn.howxu.mmcr.api.capability.plan.CapabilityRequests;
import cn.howxu.mmcr.api.capability.plan.CapabilityResult;
import cn.howxu.mmcr.api.capability.status.*;
import cn.howxu.mmcr.api.capability.storage.ResourceStorage;
import cn.howxu.mmcr.publicapi.recipe.IoDirection;
import cn.howxu.mmcr.util.IOType;
import com.blackmoss.modularthaumaturge.block.EssentiaHatchBlockEntity;
import com.blackmoss.modularthaumaturge.block.HatchBlockEntity;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.Aspects;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class EssentiaCapability implements MachineCapability, OperationFacet, ResourceFacet<EssentiaCapability.AspectResource> {
    private final HatchBlockEntity _port;
    private final CapabilityType _type;
    private final CapabilityView _view;
    private final ResourceStorage<AspectResource> _storage;

    public EssentiaCapability(HatchBlockEntity port, CapabilityType type) {
        _port = port;
        _type = type;
        _storage = new EssentiaStorage();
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
                return Set.of(OperationFacet.class, ResourceFacet.class);
            }
        };
    }

    private @Nullable EssentiaHatchBlockEntity hatch() {
        return _port instanceof EssentiaHatchBlockEntity hatch ? hatch : null;
    }

    private static @Nullable Holder<IAspect> resolve(EssentiaHatchBlockEntity hatch, AspectResource resource) {
        Level level = hatch.getLevel();
        if (level == null) return null;
        Identifier aspectId = Identifier.tryParse(resource.tag());
        if (aspectId == null) return null;
        return Aspects.resolve(level, ResourceKey.create(IAspect.REGISTRY_KEY, aspectId));
    }

    private static int toIntAmount(long amount) {
        return (int) Math.min(amount, Integer.MAX_VALUE);
    }

    private static List<IEssentiaStorage> adjacentStorages(Level level, BlockPos pos) {
        List<IEssentiaStorage> result = new ArrayList<>();
        for (Direction side : Direction.values()) {
            IEssentiaStorage storage = level.getCapability(
                    EssentiaCapabilities.STORAGE, pos.relative(side), side.getOpposite());
            if (storage != null)
                result.add(storage);
        }
        return result;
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
    public Class<AspectResource> resourceType() {
        return AspectResource.class;
    }

    @Override
    public ResourceStorage<AspectResource> storage() {
        return _storage;
    }

    @Override
    public CapabilityOperation prepare(CapabilityRequest request) {
        return prepareOperation(request);
    }

    @Override
    public CapabilityOperation prepareOperation(CapabilityRequest request) {
        if (!(request instanceof CapabilityRequests.ResourceRequest<?> resourceRequest))
            return _ -> failure(BuiltinFailureReasons.UNSUPPORTED_REQUEST, Map.of());
        boolean output = request.ioType() == IOType.OUTPUT;
        return transaction -> {
            for (CapabilityRequests.ResourceAction<?> action : resourceRequest.actions()) {
                if (!(action.resource() instanceof AspectResource(String tag)))
                    return failure(BuiltinFailureReasons.WRONG_RESOURCE_TYPE, Map.of());
                if (action.amount() > _port.capacity())
                    return failure(output
                                    ? BuiltinFailureReasons.MISSING_OUTPUT : BuiltinFailureReasons.MISSING_INPUT,
                            Map.of("limit", Long.toString(_port.capacity())));
                boolean done = apply(output ? IoDirection.OUTPUT : IoDirection.INPUT,
                        tag, Math.toIntExact(action.amount()), transaction);
                if (!done)
                    return failure(output
                                    ? BuiltinFailureReasons.MISSING_OUTPUT : BuiltinFailureReasons.MISSING_INPUT,
                            Map.of("limit", Long.toString(_port.capacity())));
            }
            return CapabilityResult.successful();
        };
    }

    public boolean apply(
            IoDirection io,
            String aspectTag,
            int amount,
            TransactionContext transaction) {
        Level level = _port.getLevel();
        if (level == null || amount <= 0)
            return false;
        if (amount > _port.capacity())
            return false;

        Identifier aspectId = Identifier.tryParse(aspectTag);
        Holder<IAspect> aspect = aspectId == null ? null
                : Aspects.resolve(level, ResourceKey.create(IAspect.REGISTRY_KEY, aspectId));
        if (aspect == null)
            return false;

        List<IEssentiaStorage> storages = adjacentStorages(level, _port.getBlockPos());
        EssentiaHatchBlockEntity hatch = hatch();
        int remaining = amount;
        if (io == IoDirection.INPUT && hatch != null) {
            remaining -= hatch.extract(aspect, remaining, transaction);
        }
        for (IEssentiaStorage storage : storages) {
            if (remaining <= 0) break;
            int moved = io == IoDirection.INPUT
                    ? storage.extract(aspect, remaining, transaction)
                    : storage.insert(aspect, remaining, transaction);
            remaining -= moved;
        }
        if (io == IoDirection.OUTPUT && remaining > 0 && hatch != null) {
            remaining -= hatch.insert(aspect, remaining, transaction);
        }
        return remaining <= 0;
    }

    private CapabilityResult failure(FailureReason reason, Map<String, String> details) {
        FailureOccurrence occurrence = FailureOccurrence.at(reason, _type.id(), FailurePhase.CAPABILITY_COMMIT,
                null, null, details);
        return CapabilityResult.failure(ExecutionStatus.blocked(
                reason == BuiltinFailureReasons.MISSING_OUTPUT ? MMCR.id("essentia_output_blocked")
                        : MMCR.id("essentia_input_missing"),
                _type.id(), occurrence));
    }

    private final class EssentiaStorage implements ResourceStorage<AspectResource> {
        @Override
        public Class<AspectResource> resourceType() {
            return AspectResource.class;
        }

        @Override
        public int size() {
            return Math.max(1, entries().size());
        }

        @Override
        public @Nullable AspectResource resource(int slot) {
            AspectInstance entry = entry(slot);
            if (entry == null) return null;
            return entry.aspect().unwrapKey()
                    .map(key -> new AspectResource(key.identifier().toString()))
                    .orElse(null);
        }

        @Override
        public long amount(int slot) {
            AspectInstance entry = entry(slot);
            return entry == null ? 0L : entry.amount();
        }

        @Override
        public long capacity(int slot, @Nullable AspectResource resource) {
            EssentiaHatchBlockEntity hatch = hatch();
            return hatch == null ? 0L : hatch.essentiaCapacity();
        }

        @Override
        public boolean isValid(int slot, AspectResource resource) {
            return resource != null;
        }

        @Override
        public long insert(int slot, AspectResource resource, long amount, TransactionContext transaction) {
            if (amount <= 0L) return 0L;
            EssentiaHatchBlockEntity hatch = hatch();
            if (hatch == null) return 0L;
            Holder<IAspect> aspect = resolve(hatch, resource);
            return aspect == null ? 0L : hatch.insert(aspect, toIntAmount(amount), transaction);
        }

        @Override
        public long extract(int slot, AspectResource resource, long amount, TransactionContext transaction) {
            if (amount <= 0L) return 0L;
            EssentiaHatchBlockEntity hatch = hatch();
            if (hatch == null) return 0L;
            Holder<IAspect> aspect = resolve(hatch, resource);
            return aspect == null ? 0L : hatch.extract(aspect, toIntAmount(amount), transaction);
        }

        private List<AspectInstance> entries() {
            EssentiaHatchBlockEntity hatch = hatch();
            return hatch == null ? List.of() : hatch.storage().contents().entries();
        }

        private @Nullable AspectInstance entry(int slot) {
            List<AspectInstance> entries = entries();
            return slot < 0 || slot >= entries.size() ? null : entries.get(slot);
        }
    }

    public record AspectResource(String tag) {
        @Override
        public @NonNull String toString() {
            return tag;
        }
    }
}
