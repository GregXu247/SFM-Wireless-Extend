package dev.sfmwirelessextend.client;

import dev.sfmwirelessextend.label.BatchRadius;
import dev.sfmwirelessextend.network.SetBatchRadiusPayload;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** 0..16 slider for the wireless batch-label radius, added to SFM's label gun screen. */
final class BatchRadiusSlider extends AbstractSliderButton {
    private final InteractionHand hand;
    private int sent;

    BatchRadiusSlider(int x, int y, int width, InteractionHand hand, int radius) {
        super(x, y, width, 20, Component.empty(), radius / (double) BatchRadius.MAX);
        this.hand = hand;
        this.sent = radius;
        setTooltip(Tooltip.create(Component.translatable("sfm_wireless_extend.batch_radius.slider.tooltip")));
        updateMessage();
    }

    private int radius() {
        return (int) Math.round(value * BatchRadius.MAX);
    }

    @Override
    protected void updateMessage() {
        int radius = radius();
        setMessage(radius == 0
                ? Component.translatable("sfm_wireless_extend.batch_radius.slider.off")
                : Component.translatable("sfm_wireless_extend.batch_radius.slider", radius));
    }

    @Override
    protected void applyValue() {
        int radius = radius();
        value = radius / (double) BatchRadius.MAX; // snap to whole blocks
        if (radius != sent) {
            sent = radius;
            ClientPacketDistributor.sendToServer(new SetBatchRadiusPayload(hand, radius));
        }
    }
}
