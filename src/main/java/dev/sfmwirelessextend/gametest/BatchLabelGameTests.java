package dev.sfmwirelessextend.gametest;

import ca.teamdman.sfm.common.item.LabelGunItem;
import ca.teamdman.sfm.common.label.LabelGunPlan;
import ca.teamdman.sfm.common.label.LabelGunPlanner;
import ca.teamdman.sfm.common.label.LabelPositionHolder;
import ca.teamdman.sfm.common.net.ServerboundLabelGunUsePacket;
import ca.teamdman.sfm.common.registry.registration.SFMItems;
import dev.sfmwirelessextend.registry.ModDataComponents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

/** Wireless batch labelling through SFM's real label-gun planner (no cables anywhere). */
public final class BatchLabelGameTests {
    private static final String FIELD = "empty_field"; // 24 x 4 x 5, all air
    private static final String LABEL = "batch";
    private static final BlockPos CLICKED = new BlockPos(10, 1, 2);
    private static final BlockPos GAP_3 = new BlockPos(13, 1, 2);      // not touching the clicked chest
    private static final BlockPos DIAGONAL = new BlockPos(7, 2, 4);    // 3 / 1 / 2 away
    private static final BlockPos EDGE_8 = new BlockPos(2, 1, 2);      // exactly 8 away
    private static final BlockPos FAR_10 = new BlockPos(20, 1, 2);     // beyond 8
    private static final BlockPos OTHER_TYPE = new BlockPos(11, 1, 2); // a barrel next to the chest

    private BatchLabelGameTests() {
    }

    public static void radiusLabelsEverySameTypeBlockInRange(GameTestHelper helper) {
        LabelPositionHolder labels = click(helper, 8, true);
        assertLabelled(helper, labels, List.of(CLICKED, GAP_3, DIAGONAL, EDGE_8), List.of(FAR_10, OTHER_TYPE));
        helper.succeed();
    }

    public static void smallerRadiusStopsEarlier(GameTestHelper helper) {
        LabelPositionHolder labels = click(helper, 3, true);
        assertLabelled(helper, labels, List.of(CLICKED, GAP_3, DIAGONAL), List.of(EDGE_8, FAR_10, OTHER_TYPE));
        helper.succeed();
    }

    public static void radiusZeroKeepsSfmBehaviour(GameTestHelper helper) {
        LabelPositionHolder labels = click(helper, 0, true);
        assertLabelled(helper, labels, List.of(CLICKED), List.of(GAP_3, DIAGONAL, EDGE_8, FAR_10, OTHER_TYPE));
        helper.succeed();
    }

    public static void withoutContiguousKeyOnlyTheClickedBlock(GameTestHelper helper) {
        LabelPositionHolder labels = click(helper, 8, false);
        assertLabelled(helper, labels, List.of(CLICKED), List.of(GAP_3, DIAGONAL, EDGE_8, FAR_10));
        helper.succeed();
    }

    public static void unsetRadiusDefaultsToEight(GameTestHelper helper) {
        LabelPositionHolder labels = click(helper, null, true);
        assertLabelled(helper, labels, List.of(CLICKED, GAP_3, DIAGONAL, EDGE_8), List.of(FAR_10));
        helper.succeed();
    }

    static void register(ModGameTests.Registrar registrar) {
        registrar.add("radiusLabelsEverySameTypeBlockInRange", BatchLabelGameTests::radiusLabelsEverySameTypeBlockInRange, 100, ModGameTests.Env.DEFAULT);
        registrar.add("smallerRadiusStopsEarlier", BatchLabelGameTests::smallerRadiusStopsEarlier, 100, ModGameTests.Env.DEFAULT);
        registrar.add("radiusZeroKeepsSfmBehaviour", BatchLabelGameTests::radiusZeroKeepsSfmBehaviour, 100, ModGameTests.Env.DEFAULT);
        registrar.add("withoutContiguousKeyOnlyTheClickedBlock", BatchLabelGameTests::withoutContiguousKeyOnlyTheClickedBlock, 100, ModGameTests.Env.DEFAULT);
        registrar.add("unsetRadiusDefaultsToEight", BatchLabelGameTests::unsetRadiusDefaultsToEight, 100, ModGameTests.Env.DEFAULT);
    }

    private static LabelPositionHolder click(GameTestHelper helper, @Nullable Integer radius, boolean contiguous) {
        for (BlockPos pos : List.of(CLICKED, GAP_3, DIAGONAL, EDGE_8, FAR_10)) {
            helper.setBlock(pos, Blocks.CHEST);
        }
        helper.setBlock(OTHER_TYPE, Blocks.BARREL);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack gun = new ItemStack(SFMItems.LABEL_GUN.get());
        LabelGunItem.setActiveLabel(gun, LABEL);
        if (radius != null) {
            gun.set(ModDataComponents.BATCH_RADIUS.get(), radius);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);

        var msg = new ServerboundLabelGunUsePacket(InteractionHand.MAIN_HAND, helper.absolutePos(CLICKED),
                contiguous, false, false, false, false);
        LabelGunPlan plan = LabelGunPlanner.getLabelGunPlan(player, msg, false);
        helper.assertTrue(plan != null, "SFM should plan a label action");
        plan.run();
        return LabelPositionHolder.from(player.getItemInHand(InteractionHand.MAIN_HAND));
    }

    private static void assertLabelled(GameTestHelper helper, LabelPositionHolder labels,
                                       List<BlockPos> labelled, List<BlockPos> notLabelled) {
        for (BlockPos pos : labelled) {
            helper.assertTrue(labels.contains(LABEL, helper.absolutePos(pos)), pos + " should be labelled");
        }
        for (BlockPos pos : notLabelled) {
            helper.assertFalse(labels.contains(LABEL, helper.absolutePos(pos)), pos + " must not be labelled");
        }
    }
}
