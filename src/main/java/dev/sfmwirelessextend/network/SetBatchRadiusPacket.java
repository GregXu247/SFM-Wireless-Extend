package dev.sfmwirelessextend.network;

import ca.teamdman.sfm.common.item.LabelGunItem;
import dev.sfmwirelessextend.label.BatchRadius;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

/** Client to server: the player moved the batch-radius slider in SFM's label gun screen. */
public record SetBatchRadiusPacket(InteractionHand hand, int radius) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(hand);
        buf.writeVarInt(radius);
    }

    public static SetBatchRadiusPacket decode(FriendlyByteBuf buf) {
        return new SetBatchRadiusPacket(buf.readEnum(InteractionHand.class), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof LabelGunItem) {
                BatchRadius.set(stack, BatchRadius.clamp(radius, BatchRadius.MAX));
            }
        });
        ctx.setPacketHandled(true);
    }
}
