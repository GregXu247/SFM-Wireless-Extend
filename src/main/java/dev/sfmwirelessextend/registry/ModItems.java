package dev.sfmwirelessextend.registry;

import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.antenna.AntennaTier;
import dev.sfmwirelessextend.antenna.AntennaUpgradeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SfmWirelessExtend.MOD_ID);

    public static final RegistryObject<BlockItem> WIRELESS_ANTENNA = ITEMS.register("wireless_antenna",
            () -> new BlockItem(ModBlocks.WIRELESS_ANTENNA.get(), new Item.Properties()));

    public static final RegistryObject<AntennaUpgradeItem> ADVANCED_UPGRADE = ITEMS.register(
            "advanced_antenna_upgrade",
            () -> new AntennaUpgradeItem(AntennaTier.ADVANCED, new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<AntennaUpgradeItem> DIMENSIONAL_UPGRADE = ITEMS.register(
            "dimensional_antenna_upgrade",
            () -> new AntennaUpgradeItem(AntennaTier.DIMENSIONAL, new Item.Properties().rarity(Rarity.EPIC)));

    private ModItems() {
    }
}
