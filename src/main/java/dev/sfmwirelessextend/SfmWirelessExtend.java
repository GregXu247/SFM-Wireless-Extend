package dev.sfmwirelessextend;

import com.mojang.logging.LogUtils;
import dev.sfmwirelessextend.network.ModNetwork;
import dev.sfmwirelessextend.registry.ModBlockEntities;
import dev.sfmwirelessextend.registry.ModBlocks;
import dev.sfmwirelessextend.registry.ModCreativeTabs;
import dev.sfmwirelessextend.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SfmWirelessExtend.MOD_ID)
public final class SfmWirelessExtend {
    public static final String MOD_ID = "sfm_wireless_extend";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SfmWirelessExtend() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
