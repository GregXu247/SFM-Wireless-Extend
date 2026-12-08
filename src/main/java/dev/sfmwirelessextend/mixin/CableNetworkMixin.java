package dev.sfmwirelessextend.mixin;

import ca.teamdman.sfm.common.block_network.CableNetwork;
import ca.teamdman.sfm.common.capability.SFMBlockCapabilityKind;
import ca.teamdman.sfm.common.capability.SFMBlockCapabilityResult;
import ca.teamdman.sfm.common.logging.TranslatableLogger;
import dev.sfmwirelessextend.antenna.WirelessReach;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wireless reach for SFM cable networks (verified against SFM 4.32.0 and 4.34.0).
 *
 * <ul>
 *   <li>{@code isAdjacentToCable}: SFM's single connection test, used both by the runtime capability
 *       lookup and by the disk's "label not connected" warning. A position the network does not touch
 *       counts as adjacent when an antenna in the network reaches it.</li>
 *   <li>{@code getCapability}: SFM consults its capability cache <em>before</em> the connection test,
 *       so a wireless position that resolved once would stay reachable after its claim changes hands
 *       or its antenna is removed. Positions the network does not touch by cable are therefore
 *       re-checked here on every access, ahead of the cache; refusals are written to the manager's log
 *       with the reason. Cable-touching positions keep SFM's original path untouched.</li>
 * </ul>
 */
@Mixin(value = CableNetwork.class, remap = false)
public abstract class CableNetworkMixin {

    @Inject(method = "isAdjacentToCable", at = @At("RETURN"), cancellable = true)
    private void sfmWirelessExtend$wirelessAdjacency(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && sfmWirelessExtend$verdict(pos) == WirelessReach.Verdict.REACHABLE) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getCapability", at = @At("HEAD"), cancellable = true)
    private <CAP> void sfmWirelessExtend$recheckWirelessAccess(SFMBlockCapabilityKind<CAP> capKind, BlockPos pos,
                                                              @Nullable Direction direction, TranslatableLogger logger,
                                                              CallbackInfoReturnable<SFMBlockCapabilityResult<CAP>> cir) {
        CableNetwork self = (CableNetwork) (Object) this;
        if (WirelessReach.touchesByCable(self, pos)) {
            return;
        }
        WirelessReach.Verdict verdict = sfmWirelessExtend$verdict(pos);
        switch (verdict) {
            case REACHABLE -> {
                return;
            }
            case TERRITORY_DENIED -> logger.warn(new TranslatableContents(
                    "log.sfm_wireless_extend.territory_denied", null, new Object[]{pos.toShortString()}));
            case NOT_LOADED -> logger.warn(new TranslatableContents(
                    "log.sfm_wireless_extend.not_loaded", null, new Object[]{pos.toShortString()}));
            case OUT_OF_RANGE -> logger.warn(new TranslatableContents(
                    "log.sfm_wireless_extend.out_of_range", null, new Object[]{pos.toShortString()}));
        }
        cir.setReturnValue(SFMBlockCapabilityResult.empty());
    }

    private WirelessReach.Verdict sfmWirelessExtend$verdict(BlockPos pos) {
        CableNetwork self = (CableNetwork) (Object) this;
        return WirelessReach.check(self.getLevel(), self.getCablePositionsRaw()::contains, pos);
    }
}
