package dev.sfmwirelessextend.antenna;

import dev.sfmwirelessextend.registry.ModItems;
import net.minecraft.world.item.ItemStack;

/** Maps a tier to the upgrade item that installs it (none for the basic tier). */
final class AntennaUpgrades {
    private AntennaUpgrades() {
    }

    static ItemStack itemFor(AntennaTier tier) {
        return switch (tier) {
            case BASIC -> ItemStack.EMPTY;
            case ADVANCED -> new ItemStack(ModItems.ADVANCED_UPGRADE.get());
            case DIMENSIONAL -> new ItemStack(ModItems.DIMENSIONAL_UPGRADE.get());
        };
    }
}
