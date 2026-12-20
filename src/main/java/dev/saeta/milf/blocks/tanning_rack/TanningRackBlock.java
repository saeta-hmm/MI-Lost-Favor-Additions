package dev.saeta.milf.blocks.tanning_rack;

import com.mojang.serialization.MapCodec;
import dev.saeta.milf.blocks.SingleSlotContainerBlock;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlock;
import dev.saeta.milf.blocks.chopping_block.ChoppingBlockBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;

public class TanningRackBlock extends SingleSlotContainerBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final MapCodec<TanningRackBlock> CODEC = simpleCodec(TanningRackBlock::new);
    private static final HashMap<Direction, VoxelShape> SHAPES = new HashMap<>();

    static {
        SHAPES.put(Direction.NORTH, Shapes.or(
                Block.box(1, 0, 11, 3, 16, 13),
                Block.box(13, 0, 11, 15, 16, 13),
                Block.box(-1, 14.25, 10.5, 17, 17.25, 13.5),
                Block.box(0, 5, 10.75, 16, 7.5, 13.25),

                Block.box(14, 0.0, 3.4, 16, 3.1, 5.6),
                Block.box(14, 3.1, 4.6, 16, 6.2, 6.8),
                Block.box(14, 6.2, 5.9, 16, 9.3, 8.1),
                Block.box(14, 9.3, 7.2, 16, 12.4, 9.4),
                Block.box(14, 12.4, 8.5, 16, 15.5, 10.7),

                Block.box(0, 0.0, 3.4, 2, 3.1, 5.6),
                Block.box(0, 3.1, 4.6, 2, 6.2, 6.8),
                Block.box(0, 6.2, 5.9, 2, 9.3, 8.1),
                Block.box(0, 9.3, 7.2, 2, 12.4, 9.4),
                Block.box(0, 12.4, 8.5, 2, 15.5, 10.7)
        ));

        SHAPES.put(Direction.EAST, Shapes.or(
                Block.box(3, 0, 1, 5, 16, 3),
                Block.box(3, 0, 13, 5, 16, 15),
                Block.box(2.5, 14.25, -1, 5.5, 17.25, 17),
                Block.box(2.75, 5, 0, 5.25, 7.5, 16),

                Block.box(10.4, 0.0, 14, 12.6, 3.1, 16),
                Block.box(9.2, 3.1, 14, 11.4, 6.2, 16),
                Block.box(7.9, 6.2, 14, 10.1, 9.3, 16),
                Block.box(6.6, 9.3, 14, 8.8, 12.4, 16),
                Block.box(5.3, 12.4, 14, 7.5, 15.5, 16),

                Block.box(10.4, 0.0, 0, 12.6, 3.1, 2),
                Block.box(9.2, 3.1, 0, 11.4, 6.2, 2),
                Block.box(7.9, 6.2, 0, 10.1, 9.3, 2),
                Block.box(6.6, 9.3, 0, 8.8, 12.4, 2),
                Block.box(5.3, 12.4, 0, 7.5, 15.5, 2)
        ));

        SHAPES.put(Direction.SOUTH, Shapes.or(
                Block.box(13, 0, 3, 15, 16, 5),
                Block.box(1, 0, 3, 3, 16, 5),
                Block.box(-1, 14.25, 2.5, 17, 17.25, 5.5),
                Block.box(0, 5, 2.75, 16, 7.5, 5.25),

                Block.box(0, 0.0, 10.4, 2, 3.1, 12.6),
                Block.box(0, 3.1, 9.2, 2, 6.2, 11.4),
                Block.box(0, 6.2, 7.9, 2, 9.3, 10.1),
                Block.box(0, 9.3, 6.6, 2, 12.4, 8.8),
                Block.box(0, 12.4, 5.3, 2, 15.5, 7.5),

                Block.box(14, 0.0, 10.4, 16, 3.1, 12.6),
                Block.box(14, 3.1, 9.2, 16, 6.2, 11.4),
                Block.box(14, 6.2, 7.9, 16, 9.3, 10.1),
                Block.box(14, 9.3, 6.6, 16, 12.4, 8.8),
                Block.box(14, 12.4, 5.3, 16, 15.5, 7.5)
        ));

        SHAPES.put(Direction.WEST, Shapes.or(
                Block.box(11, 0, 13, 13, 16, 15),
                Block.box(11, 0, 1, 13, 16, 3),
                Block.box(10.5, 14.25, -1, 13.5, 17.25, 17),
                Block.box(10.75, 5, 0, 13.25, 7.5, 16),

                Block.box(3.4, 0.0, 0, 5.6, 3.1, 2),
                Block.box(4.6, 3.1, 0, 6.8, 6.2, 2),
                Block.box(5.9, 6.2, 0, 8.1, 9.3, 2),
                Block.box(7.2, 9.3, 0, 9.4, 12.4, 2),
                Block.box(8.5, 12.4, 0, 10.7, 15.5, 2),

                Block.box(3.4, 0.0, 14, 5.6, 3.1, 16),
                Block.box(4.6, 3.1, 14, 6.8, 6.2, 16),
                Block.box(5.9, 6.2, 14, 8.1, 9.3, 16),
                Block.box(7.2, 9.3, 14, 9.4, 12.4, 16),
                Block.box(8.5, 12.4, 14, 10.7, 15.5, 16)
        ));
    }

    public TanningRackBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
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
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {

        Direction facing = context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TanningRackBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
