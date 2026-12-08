package dev.sfmwirelessextend.antenna;

import ca.teamdman.sfm.common.block_network.CableNetworkManager;
import ca.teamdman.sfm.common.block_network.ICableBlock;
import com.mojang.serialization.MapCodec;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A wireless antenna. Implementing {@link ICableBlock} makes SFM treat it as a cable, so it joins
 * the manager's cable network like any cable; the wireless reach itself is added by the mixin on
 * {@code CableNetwork} (see {@link WirelessReach}).
 *
 * <p>Shaped like a small mast on a framed base. {@link #FACING} is the direction the mast points:
 * the base sits against the face the player clicked, like an end rod. Network membership does not
 * depend on facing.
 */
public final class WirelessAntennaBlock extends BaseEntityBlock implements ICableBlock {
    public static final MapCodec<WirelessAntennaBlock> CODEC = simpleCodec(WirelessAntennaBlock::new);
    public static final EnumProperty<AntennaTier> TIER = EnumProperty.create("tier", AntennaTier.class);
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public WirelessAntennaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TIER, AntennaTier.BASIC).setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIER, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AntennaShapes.forFacing(state.getValue(FACING));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WirelessAntennaBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof WirelessAntennaBlockEntity antenna) {
            antenna.setOwner(player.getUUID());
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) {
            CableNetworkManager.onCablePlaced(level, pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        boolean leaving = !newState.is(this);
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (leaving) {
            CableNetworkManager.onCableRemoved(level, pos);
        }
    }

    /** Right-click with a higher-tier upgrade installs it; the replaced upgrade (if any) is returned. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof AntennaUpgradeItem upgrade)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        AntennaTier current = state.getValue(TIER);
        if (upgrade.tier().ordinal() <= current.ordinal()) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("sfm_wireless_extend.antenna.upgrade_not_higher"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(TIER, upgrade.tier()), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack returned = AntennaUpgrades.itemFor(current);
            if (!returned.isEmpty() && !player.getInventory().add(returned)) {
                player.drop(returned, false);
            }
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.6F, 1.4F);
            player.displayClientMessage(Component.translatable("sfm_wireless_extend.antenna.upgraded",
                    AntennaText.tierName(upgrade.tier()), AntennaText.reach(upgrade.tier())), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Right-click with an empty hand shows tier, reach and owner. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WirelessAntennaBlockEntity antenna) {
            AntennaTier tier = state.getValue(TIER);
            player.displayClientMessage(Component.translatable("sfm_wireless_extend.antenna.status",
                    AntennaText.tierName(tier), AntennaText.reach(tier),
                    ownerName((ServerLevel) level, antenna.owner())), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Component ownerName(ServerLevel level, @Nullable UUID owner) {
        if (owner == null) {
            return Component.translatable("sfm_wireless_extend.antenna.no_owner");
        }
        var cache = level.getServer().getProfileCache();
        String name = cache == null ? null : cache.get(owner).map(com.mojang.authlib.GameProfile::getName).orElse(null);
        return Component.literal(name != null ? name : owner.toString());
    }
}
