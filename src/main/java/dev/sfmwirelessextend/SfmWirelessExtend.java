package dev.sfmwirelessextend;

import com.mojang.logging.LogUtils;
import dev.sfmwirelessextend.registry.ModBlockEntities;
import dev.sfmwirelessextend.registry.ModBlocks;
import dev.sfmwirelessextend.registry.ModCreativeTabs;
import dev.sfmwirelessextend.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(SfmWirelessExtend.MOD_ID)
public final class SfmWirelessExtend {
    public static final String MOD_ID = "sfm_wireless_extend";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SfmWirelessExtend(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
