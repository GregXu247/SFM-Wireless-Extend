package dev.sfmwirelessextend.registry;

import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.antenna.WirelessAntennaBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SfmWirelessExtend.MOD_ID);

    @SuppressWarnings("DataFlowIssue") // vanilla passes null for the datafixer type
    public static final Supplier<BlockEntityType<WirelessAntennaBlockEntity>> WIRELESS_ANTENNA =
            BLOCK_ENTITIES.register("wireless_antenna", () -> BlockEntityType.Builder
                    .of(WirelessAntennaBlockEntity::new, ModBlocks.WIRELESS_ANTENNA.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
