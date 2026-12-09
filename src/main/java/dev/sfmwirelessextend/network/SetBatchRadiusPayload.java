package dev.sfmwirelessextend.network;

import ca.teamdman.sfm.common.item.LabelGunItem;
import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.label.BatchRadius;
import dev.sfmwirelessextend.registry.ModDataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server: the player moved the batch-radius slider in SFM's label gun screen. */
public record SetBatchRadiusPayload(InteractionHand hand, int radius) implements CustomPacketPayload {
    public static final Type<SetBatchRadiusPayload> TYPE = new Type<>(SfmWirelessExtend.id("set_batch_radius"));
    public static final StreamCodec<FriendlyByteBuf, SetBatchRadiusPayload> STREAM_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(InteractionHand.class), SetBatchRadiusPayload::hand,
            ByteBufCodecs.VAR_INT, SetBatchRadiusPayload::radius,
            SetBatchRadiusPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetBatchRadiusPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ItemStack stack = context.player().getItemInHand(payload.hand());
            if (stack.getItem() instanceof LabelGunItem) {
                stack.set(ModDataComponents.BATCH_RADIUS.get(), BatchRadius.clamp(payload.radius(), BatchRadius.MAX));
            }
        });
    }
}
