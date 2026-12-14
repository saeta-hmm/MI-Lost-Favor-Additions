package dev.saeta.milf.blocks.workbench;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;

public class ImprovedWorkbenchBlock extends BaseEntityBlock {

    public static final MapCodec<ImprovedWorkbenchBlock> CODEC = simpleCodec(ImprovedWorkbenchBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty MULTIBLOCK_SLAVE = BooleanProperty.create("multiblock_slave");

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(12, 0, 1, 15, 7, 4),
            Block.box(1, 0, 1, 4, 7, 4),
            Block.box(1, 0, 12, 4, 7, 15),
            Block.box(12, 0, 12, 15, 7, 15),
            Block.box(0, 13, 0, 16, 16, 16),
            Block.box(1, 7, 1, 15, 13, 15)
    );
    private static final HashMap<Direction, VoxelShape> SLAVE_SHAPES = new HashMap<>();

    static {
        SLAVE_SHAPES.put(Direction.NORTH, Shapes.or(
                Block.box(0, 13, 0, 16, 16, 16),
                Block.box(1, 0, 12, 4, 13, 15),
                Block.box(1, 0, 1, 4, 13, 4)
        ));

        SLAVE_SHAPES.put(Direction.EAST, Shapes.or(
                Block.box(0, 13, 0, 16, 16, 16),
                Block.box(1, 0, 1, 4, 13, 4),
                Block.box(12, 0, 1, 15, 13, 4)
        ));

        SLAVE_SHAPES.put(Direction.SOUTH, Shapes.or(
                Block.box(0, 13, 0, 16, 16, 16),
                Block.box(12, 0, 1, 15, 13, 4),
                Block.box(12, 0, 12, 15, 13, 15)
        ));

        SLAVE_SHAPES.put(Direction.WEST, Shapes.or(
                Block.box(0, 13, 0, 16, 16, 16),
                Block.box(12, 0, 12, 15, 13, 15),
                Block.box(1, 0, 12, 4, 13, 15)
        ));
    }

    public ImprovedWorkbenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                defaultBlockState().setValue(MULTIBLOCK_SLAVE, false)
        );
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(MULTIBLOCK_SLAVE) ? SLAVE_SHAPES.get(state.getValue(FACING)) : SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {

        return state.getValue(MULTIBLOCK_SLAVE) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {

        if (!level.isClientSide()) {

            BlockPos mainPos = getMainPos(level, pos);

            var blockEntity = level.getBlockEntity(mainPos);
            if(blockEntity instanceof ImprovedWorkbenchBlockEntity improvedWorkbenchBlockEntity) {
                player.openMenu(improvedWorkbenchBlockEntity, mainPos);
            }


        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }




    public BlockPos getMainPos(Level level, BlockPos pos) {
        BlockState meState = level.getBlockState(pos);
        boolean isSlave =meState.getValue(MULTIBLOCK_SLAVE);
        return isSlave ? pos.relative(meState.getValue(FACING).getClockWise()) : pos;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING).add(MULTIBLOCK_SLAVE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {

        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos blockPos = context.getClickedPos();
        Level level = context.getLevel();

        BlockPos offsetPos = blockPos.offset(BlockPos.ZERO.relative(facing.getCounterClockWise()));
        BlockState rightState = level.getBlockState(offsetPos);

        if(!rightState.canBeReplaced() || !level.isInWorldBounds(offsetPos)){
            return null;
        }

        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if(level.isClientSide) return;

        Direction facing = state.getValue(FACING);
        BlockPos offsetPos = pos.offset(BlockPos.ZERO.relative(facing.getCounterClockWise()));
        level.setBlockAndUpdate(offsetPos, state.setValue(FACING, facing).setValue(MULTIBLOCK_SLAVE, true));

    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if(state.getValue(MULTIBLOCK_SLAVE)) return null;
        return new ImprovedWorkbenchBlockEntity(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {

        if(!state.is(newState.getBlock())) {
            Direction facing = state.getValue(FACING);
            boolean isSlave = state.getValue(MULTIBLOCK_SLAVE);

            if (!isSlave && level.getBlockEntity(pos) instanceof ImprovedWorkbenchBlockEntity improvedWorkbenchBlockEntity) {
                Containers.dropContents(level, pos, improvedWorkbenchBlockEntity);
            }

            BlockPos otherPos = isSlave ? pos.relative(facing.getClockWise()) : pos.relative(facing.getCounterClockWise());

            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(MULTIBLOCK_SLAVE) != isSlave) {
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

}
