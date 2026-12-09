package dev.sfmwirelessextend.client;

import ca.teamdman.sfm.client.screen.LabelGunScreen;
import ca.teamdman.sfm.common.item.LabelGunItem;
import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.label.BatchRadius;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only additions to SFM's label gun: the radius slider and a tooltip line. */
@Mod.EventBusSubscriber(modid = SfmWirelessExtend.MOD_ID, value = Dist.CLIENT)
public final class LabelGunClientHooks {
    private LabelGunClientHooks() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof LabelGunScreen)) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof LabelGunItem) {
                event.addListener(new BatchRadiusSlider(5, 5, 150, hand, BatchRadius.chosen(stack)));
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof LabelGunItem) {
            int radius = BatchRadius.chosen(stack);
            event.getToolTip().add((radius == 0
                    ? Component.translatable("sfm_wireless_extend.batch_radius.tooltip.off")
                    : Component.translatable("sfm_wireless_extend.batch_radius.tooltip", radius))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
