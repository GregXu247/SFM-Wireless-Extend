package dev.sfmwirelessextend.registry;

import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.antenna.AntennaTier;
import dev.sfmwirelessextend.antenna.AntennaUpgradeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SfmWirelessExtend.MOD_ID);

    public static final DeferredItem<BlockItem> WIRELESS_ANTENNA =
            ITEMS.registerSimpleBlockItem(ModBlocks.WIRELESS_ANTENNA);

    public static final DeferredItem<AntennaUpgradeItem> ADVANCED_UPGRADE = ITEMS.registerItem(
            "advanced_antenna_upgrade",
            properties -> new AntennaUpgradeItem(AntennaTier.ADVANCED, properties),
            () -> new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final DeferredItem<AntennaUpgradeItem> DIMENSIONAL_UPGRADE = ITEMS.registerItem(
            "dimensional_antenna_upgrade",
            properties -> new AntennaUpgradeItem(AntennaTier.DIMENSIONAL, properties),
            () -> new Item.Properties().rarity(Rarity.EPIC));

    private ModItems() {
    }
}
