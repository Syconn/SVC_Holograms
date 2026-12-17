package mod.syconn.svc.blockentity;

//? if >=1.21.1
//import net.minecraft.core.HolderLookup;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public abstract class SyncedBlockEntity extends BlockEntity {

    public SyncedBlockEntity(BlockEntityType<?> pType, BlockPos pWorldPosition, BlockState pBlockState) {
        super(pType, pWorldPosition, pBlockState);
    }

    @Override
    @NotNull
    //? if 1.20.1
    public CompoundTag getUpdateTag() {
    //? if >=1.21.1
    //public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag compoundTag = new CompoundTag();
        //? if 1.20.1
        this.saveSyncData(compoundTag);
        //? if >=1.21.1
        //this.saveSyncData(compoundTag, registries);
        return compoundTag;
    }

    //? if 1.20.1
    protected abstract void saveSyncData(CompoundTag tag);
    //? if >=1.21.1
    //protected abstract void saveSyncData(CompoundTag tag, HolderLookup.Provider registries);

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    protected void markDirty() {
        if (this.level != null) {
            setChanged();
            this.level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }
}
