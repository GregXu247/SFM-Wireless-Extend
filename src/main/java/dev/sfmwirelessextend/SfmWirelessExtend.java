package dev.sfmwirelessextend;

import com.mojang.logging.LogUtils;
import dev.sfmwirelessextend.registry.ModBlockEntities;
import dev.sfmwirelessextend.registry.ModBlocks;
import dev.sfmwirelessextend.network.SetBatchRadiusPayload;
import dev.sfmwirelessextend.registry.ModCreativeTabs;
import dev.sfmwirelessextend.registry.ModDataComponents;
import dev.sfmwirelessextend.registry.ModItems;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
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
        ModDataComponents.COMPONENTS.register(modBus);
        modBus.addListener(SfmWirelessExtend::registerPayloads);
        dev.sfmwirelessextend.gametest.ModGameTests.init(modBus);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(SetBatchRadiusPayload.TYPE, SetBatchRadiusPayload.STREAM_CODEC,
                SetBatchRadiusPayload::handle);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
