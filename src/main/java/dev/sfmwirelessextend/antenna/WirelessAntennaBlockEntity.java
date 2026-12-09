package dev.sfmwirelessextend.antenna;

import dev.sfmwirelessextend.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
        if (level != null && !level.isClientSide()) {
            AntennaIndex.add(level, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide()) {
            AntennaIndex.remove(level, worldPosition);
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (owner != null) {
            output.store(OWNER_KEY, UUIDUtil.CODEC, owner);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        owner = input.read(OWNER_KEY, UUIDUtil.CODEC).orElse(null);
    }
}
