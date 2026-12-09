package dev.sfmwirelessextend.mixin;

import ca.teamdman.sfm.common.label.LabelGunPlanTargets;
import ca.teamdman.sfm.common.label.LabelGunPlanner;
import ca.teamdman.sfm.common.net.ServerboundLabelGunUsePacket;
import dev.sfmwirelessextend.label.BatchLabeling;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Wireless batch labelling: widen the targets SFM picked for a contiguous label-gun click
 * (verified against SFM 4.29.0 and 4.34.0: {@code getLabelGunPlan} calls
 * {@code LabelGunPlanTargets.getTargets(Level, ServerboundLabelGunUsePacket)} once).
 */
@Mixin(value = LabelGunPlanner.class, remap = false)
public abstract class LabelGunPlannerMixin {
    /**
     * Plain Mixin (Forge 1.20.1 does not bundle MixinExtras): intercept the one store into the
     * {@code LabelGunPlanTargets} local, i.e. the result of {@code getTargets}, and pass the
     * target method's own arguments along.
     */
    @ModifyVariable(method = "getLabelGunPlan", at = @At("STORE"), ordinal = 0)
    private static LabelGunPlanTargets sfmWirelessExtend$widen(LabelGunPlanTargets original, Player player,
                                                               ServerboundLabelGunUsePacket msg, boolean flag) {
        return BatchLabeling.widen(original, player, msg);
    }
}
