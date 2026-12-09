package dev.sfmwirelessextend.label;

import ca.teamdman.sfm.common.label.LabelGunPlanTargets;
import ca.teamdman.sfm.common.net.ServerboundLabelGunUsePacket;
import ca.teamdman.sfm.common.util.BlockPosSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Widens SFM's contiguous label-gun selection: besides SFM's own result (same-type blocks that
 * touch each other and a cable), every loaded block of the clicked type within the gun's
 * {@link BatchRadius} is selected. Runs on both sides, like SFM's planner (the client uses it to
 * size the confirmation prompt).
 */
public final class BatchLabeling {
    private BatchLabeling() {
    }

    public static LabelGunPlanTargets widen(LabelGunPlanTargets original, Player player,
                                            ServerboundLabelGunUsePacket msg) {
        if (!msg.isContiguousModifierActive()) {
            return original;
        }
        int radius = BatchRadius.effective(player.getItemInHand(msg.hand()));
        if (radius <= 0) {
            return original;
        }
        Level level = player.level();
        BlockPos center = msg.pos();
        BlockState clicked = level.getBlockState(center);
        if (clicked.isAir()) {
            return original;
        }
        Block type = clicked.getBlock();
        BlockPosSet positions = new BlockPosSet(original.positions());
        BlockPosSet skipped = new BlockPosSet(original.warnBecauseNoCableNeighbour());
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (level.isLoaded(pos) && level.getBlockState(pos).is(type)) {
                positions.add(pos);
                skipped.remove(pos);
            }
        }
        return new LabelGunPlanTargets(positions, skipped);
    }
}
