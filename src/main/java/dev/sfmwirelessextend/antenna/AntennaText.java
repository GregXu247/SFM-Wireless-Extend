package dev.sfmwirelessextend.antenna;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Player-visible text shared by the antenna block and the upgrade items. */
final class AntennaText {
    private AntennaText() {
    }

    static Component tierName(AntennaTier tier) {
        return switch (tier) {
            case BASIC -> Component.translatable("sfm_wireless_extend.tier.basic");
            case ADVANCED -> Component.translatable("sfm_wireless_extend.tier.advanced");
            case DIMENSIONAL -> Component.translatable("sfm_wireless_extend.tier.dimensional");
        };
    }

    static Component reach(AntennaTier tier) {
        Component reach = tier.coversDimension()
                ? Component.translatable("sfm_wireless_extend.reach.dimension")
                : Component.translatable("sfm_wireless_extend.reach.blocks", tier.range());
        return Component.translatable("sfm_wireless_extend.reach", reach).withStyle(ChatFormatting.AQUA);
    }
}
