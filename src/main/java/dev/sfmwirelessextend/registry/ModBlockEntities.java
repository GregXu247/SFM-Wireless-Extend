package dev.sfmwirelessextend.registry;

import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.antenna.WirelessAntennaBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SfmWirelessExtend.MOD_ID);

    @SuppressWarnings("DataFlowIssue") // vanilla passes null for the datafixer type
    public static final RegistryObject<BlockEntityType<WirelessAntennaBlockEntity>> WIRELESS_ANTENNA =
            BLOCK_ENTITIES.register("wireless_antenna", () -> BlockEntityType.Builder
                    .of(WirelessAntennaBlockEntity::new, ModBlocks.WIRELESS_ANTENNA.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
