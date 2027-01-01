package com.blackmoss.modularthaumaturge.block;

import cn.howxu.mmcr.api.capability.MachineCapability;
import cn.howxu.mmcr.util.IOType;
import com.blackmoss.modularthaumaturge.hatch.EssentiaCapability;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKind;
import com.blackmoss.modularthaumaturge.registry.MTBlockEntities;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectSource;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaAccess;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaStorage;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaTransport;
import com.leclowndu93150.thaumaturge.api.transaction.SnapshotJournal;
import com.leclowndu93150.thaumaturge.api.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})
public final class EssentiaHatchBlockEntity extends HatchBlockEntity implements IEssentiaTransport, IAspectSource {
    private static final String ESSENTIA_KEY = "essentia";
    private static final int INPUT_SUCTION = 128;
    private static final int PULL_INTERVAL = 5;
    private static final int PULL_AMOUNT = 1;

    private final ContentsJournal journal = new ContentsJournal();
    private final IEssentiaStorage storageView = new StorageView();
    private AspectList contents = AspectList.EMPTY;
    private long revision;
    private int pullTicks;

    public EssentiaHatchBlockEntity(BlockPos pos, BlockState state, MTHatchKind kind) {
        super(typeFor(kind), pos, state, kind);
    }

    private static BlockEntityType<?> typeFor(MTHatchKind kind) {
        return MTBlockEntities.byId(kind.id()).get();
    }

    @Override
    public MachineCapability createMachineCapability() {
        return new EssentiaCapability(this, kind().capabilityType());
    }

    public IEssentiaStorage storage() {
        return storageView;
    }

    public int essentiaCapacity() {
        return (int) Math.min(kind().capacity(), Integer.MAX_VALUE);
    }

    public int insert(Holder<IAspect> aspect, int amount, TransactionContext transaction) {
        if (amount <= 0) return 0;
        int accepted = Math.clamp(essentiaCapacity() - contents.totalAmount(), 0, amount);
        if (accepted <= 0) return 0;
        journal.updateSnapshots(transaction);
        contents = contents.add(aspect, accepted);
        return accepted;
    }

    public int extract(Holder<IAspect> aspect, int amount, TransactionContext transaction) {
        if (amount <= 0) return 0;
        int taken = Math.min(amount, contents.amountOf(aspect));
        if (taken <= 0) return 0;
        journal.updateSnapshots(transaction);
        contents = contents.remove(aspect, taken);
        return taken;
    }

    private int directInsert(Holder<IAspect> aspect, int amount, boolean simulate) {
        int accepted = Math.clamp(essentiaCapacity() - contents.totalAmount(), 0, amount);
        if (accepted <= 0) return 0;
        if (!simulate) {
            contents = contents.add(aspect, accepted);
            committed();
        }
        return accepted;
    }

    private int directExtract(Holder<IAspect> aspect, int amount, boolean simulate) {
        int taken = Math.min(amount, contents.amountOf(aspect));
        if (taken <= 0) return 0;
        if (!simulate) {
            contents = contents.remove(aspect, taken);
            committed();
        }
        return taken;
    }

    private void committed() {
        revision++;
        setChanged();
        notifyStorageChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void tick() {
        super.tick();
        if (!isInputBus() || level == null || level.isClientSide()) return;
        if (++pullTicks < PULL_INTERVAL) return;
        pullTicks = 0;
        pullFromNeighbours();
    }

    private void pullFromNeighbours() {
        int ownSuction = getSuctionAmount(null);
        if (ownSuction <= 0 || level == null) return;
        for (Direction side : Direction.values()) {
            if (!canInputFrom(side)) continue;
            BlockPos neighbourPos = worldPosition.relative(side);
            if (!level.hasChunkAt(neighbourPos)) continue;
            Direction touching = side.getOpposite();
            IEssentiaTransport source = EssentiaAccess.transport(level, neighbourPos, touching);
            if (source == null || !source.isConnectable(touching) || !source.canOutputTo(touching)) continue;
            if (source.getSuctionAmount(touching) >= ownSuction || ownSuction < source.getMinimumSuction()) continue;
            Holder<IAspect> offered = source.getEssentiaType(touching);
            if (offered == null || source.getEssentiaAmount(touching) < PULL_AMOUNT) continue;
            int taken = source.takeEssentia(offered, PULL_AMOUNT, touching);
            if (taken <= 0) continue;
            int accepted = directInsert(offered, taken, false);
            if (accepted < taken) {
                source.addEssentia(offered, taken - accepted, touching);
            }
        }
    }

    private boolean isInputBus() {
        return ioType() == IOType.INPUT;
    }

    private boolean isOutputBus() {
        return ioType() == IOType.OUTPUT;
    }

    @Override
    public boolean isConnectable(Direction side) {
        return side != null;
    }

    @Override
    public boolean canInputFrom(Direction side) {
        return side != null && isInputBus();
    }

    @Override
    public boolean canOutputTo(Direction side) {
        return side != null && isOutputBus();
    }

    @Override
    public int getSuctionAmount(@Nullable Direction side) {
        if (!isInputBus() || (side != null && !canInputFrom(side))) return 0;
        return contents.totalAmount() < essentiaCapacity() ? INPUT_SUCTION : 0;
    }

    @Override
    public @Nullable Holder<IAspect> getSuctionType(@Nullable Direction side) {
        return null;
    }

    @Override
    public void setSuction(@Nullable Holder<IAspect> aspect, int amount) {
    }

    @Override
    public int getMinimumSuction() {
        return 0;
    }

    @Override
    public @Nullable Holder<IAspect> getEssentiaType(@Nullable Direction side) {
        AspectInstance lead = leadingStock(side);
        return lead == null ? null : lead.aspect();
    }

    @Override
    public int getEssentiaAmount(@Nullable Direction side) {
        AspectInstance lead = leadingStock(side);
        return lead == null ? 0 : lead.amount();
    }

    private @Nullable AspectInstance leadingStock(@Nullable Direction side) {
        if (!isOutputBus() || (side != null && !canOutputTo(side)) || contents.isEmpty()) return null;
        return contents.entries().getFirst();
    }

    @Override
    public int addEssentia(Holder<IAspect> aspect, int amount, Direction side) {
        if (amount <= 0 || !canInputFrom(side)) return 0;
        return directInsert(aspect, amount, false);
    }

    @Override
    public int takeEssentia(Holder<IAspect> aspect, int amount, Direction side) {
        if (amount <= 0 || !canOutputTo(side)) return 0;
        return directExtract(aspect, amount, false);
    }

    @Override
    public int spaceFor(Holder<IAspect> aspect, Direction side) {
        if (!canInputFrom(side)) return 0;
        return Math.max(0, essentiaCapacity() - contents.totalAmount());
    }

    @Override
    public AspectList getAspects() {
        return contents;
    }

    @Override
    public void setAspects(AspectList aspects) {
        AspectList next = AspectList.EMPTY;
        int remaining = essentiaCapacity();
        for (AspectInstance entry : aspects.entries()) {
            if (remaining <= 0) break;
            int take = Math.min(remaining, entry.amount());
            if (take > 0) {
                next = next.add(entry.aspect(), take);
                remaining -= take;
            }
        }
        contents = next;
        committed();
    }

    @Override
    public boolean accepts(Holder<IAspect> aspect) {
        return isInputBus();
    }

    @Override
    public int fill(Holder<IAspect> aspect, int amount) {
        if (amount <= 0 || !isInputBus()) return amount;
        return amount - directInsert(aspect, amount, false);
    }

    @Override
    public boolean drain(Holder<IAspect> aspect, int amount) {
        if (amount <= 0 || !isOutputBus() || contents.amountOf(aspect) < amount) return false;
        return directExtract(aspect, amount, false) == amount;
    }

    @Override
    public boolean isBlocked() {
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        AspectList.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), contents)
                .result().ifPresent(encoded -> tag.put(ESSENTIA_KEY, encoded));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        AspectList loaded = tag.getCompound(ESSENTIA_KEY).isEmpty()
                ? AspectList.EMPTY
                : AspectList.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.getCompound(ESSENTIA_KEY))
                .resultOrPartial().orElse(AspectList.EMPTY);
        contents = loaded.totalAmount() > essentiaCapacity() ? AspectList.EMPTY : loaded;
    }

    private final class ContentsJournal extends SnapshotJournal<AspectList> {
        @Override
        protected AspectList createSnapshot() {
            return contents;
        }

        @Override
        protected void revertToSnapshot(AspectList snapshot) {
            contents = snapshot;
        }

        @Override
        protected void onRootCommit(AspectList original) {
            if (original != null && !original.equals(contents)) committed();
        }
    }

    private final class StorageView implements IEssentiaStorage {
        @Override
        public AspectList contents() {
            return contents;
        }

        @Override
        public int insert(Holder<IAspect> aspect, int amount, boolean simulate) {
            return isInputBus() ? EssentiaHatchBlockEntity.this.directInsert(aspect, amount, simulate) : 0;
        }

        @Override
        public int insert(Holder<IAspect> aspect, int amount, TransactionContext transaction) {
            return isInputBus() ? EssentiaHatchBlockEntity.this.insert(aspect, amount, transaction) : 0;
        }

        @Override
        public int extract(Holder<IAspect> aspect, int amount, boolean simulate) {
            return isOutputBus() ? EssentiaHatchBlockEntity.this.directExtract(aspect, amount, simulate) : 0;
        }

        @Override
        public int extract(Holder<IAspect> aspect, int amount, TransactionContext transaction) {
            return isOutputBus() ? EssentiaHatchBlockEntity.this.extract(aspect, amount, transaction) : 0;
        }

        @Override
        public long contentRevision() {
            return revision;
        }
    }
}
