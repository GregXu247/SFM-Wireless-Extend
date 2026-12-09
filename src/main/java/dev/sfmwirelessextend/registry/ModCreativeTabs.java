package dev.sfmwirelessextend.registry;

import dev.sfmwirelessextend.SfmWirelessExtend;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SfmWirelessExtend.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sfm_wireless_extend"))
            .icon(() -> ModItems.WIRELESS_ANTENNA.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.WIRELESS_ANTENNA.get());
                output.accept(ModItems.ADVANCED_UPGRADE.get());
                output.accept(ModItems.DIMENSIONAL_UPGRADE.get());
            })
            .build());

    private ModCreativeTabs() {
    }
}
