package dev.sfmwirelessextend.antenna;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Installed by right-clicking a wireless antenna; the antenna block handles the interaction. */
public final class AntennaUpgradeItem extends Item {
    private final AntennaTier tier;

    public AntennaUpgradeItem(AntennaTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public AntennaTier tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(AntennaText.reach(tier));
        tooltip.add(Component.translatable("item.sfm_wireless_extend.antenna_upgrade.tooltip.install")
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
