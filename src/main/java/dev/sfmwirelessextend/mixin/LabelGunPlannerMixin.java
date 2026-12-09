package dev.sfmwirelessextend.mixin;

import ca.teamdman.sfm.common.label.LabelGunPlanTargets;
import ca.teamdman.sfm.common.label.LabelGunPlanner;
import ca.teamdman.sfm.common.net.ServerboundLabelGunUsePacket;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.sfmwirelessextend.label.BatchLabeling;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Wireless batch labelling: widen the targets SFM picked for a contiguous label-gun click
 * (verified against SFM 4.29.0 and 4.34.0: {@code getLabelGunPlan} calls
 * {@code LabelGunPlanTargets.getTargets(Level, ServerboundLabelGunUsePacket)} once).
 */
@Mixin(value = LabelGunPlanner.class, remap = false)
public abstract class LabelGunPlannerMixin {
    @ModifyExpressionValue(method = "getLabelGunPlan", at = @At(value = "INVOKE",
            target = "Lca/teamdman/sfm/common/label/LabelGunPlanTargets;getTargets(Lnet/minecraft/world/level/Level;Lca/teamdman/sfm/common/net/ServerboundLabelGunUsePacket;)Lca/teamdman/sfm/common/label/LabelGunPlanTargets;"))
    private static LabelGunPlanTargets sfmWirelessExtend$widen(LabelGunPlanTargets original,
                                                               @Local(argsOnly = true) Player player,
                                                               @Local(argsOnly = true) ServerboundLabelGunUsePacket msg) {
        return BatchLabeling.widen(original, player, msg);
    }
}
