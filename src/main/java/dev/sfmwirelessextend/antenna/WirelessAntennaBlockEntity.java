package dev.sfmwirelessextend.antenna;

import dev.sfmwirelessextend.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Holds the antenna owner (the placing player) and registers loaded antennas in {@link AntennaIndex}. */
public final class WirelessAntennaBlockEntity extends BlockEntity {
    private static final String OWNER_KEY = "owner";

    private @Nullable UUID owner;

    public WirelessAntennaBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WIRELESS_ANTENNA.get(), pos, state);
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public AntennaTier tier() {
        return getBlockState().getValue(WirelessAntennaBlock.TIER);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            AntennaIndex.add(level, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide) {
            AntennaIndex.remove(level, worldPosition);
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            tag.putUUID(OWNER_KEY, owner);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID(OWNER_KEY) ? tag.getUUID(OWNER_KEY) : null;
    }
}
