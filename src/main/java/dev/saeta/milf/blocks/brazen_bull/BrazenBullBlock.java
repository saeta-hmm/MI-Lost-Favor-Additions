package dev.saeta.milf.blocks.brazen_bull;

import com.mojang.serialization.MapCodec;
import dev.saeta.milf.blocks.BaseDirectionalEntityBlock;
import dev.saeta.milf.blocks.DirectionalItemHandlerBlock;
import dev.saeta.milf.blocks.roasting_contraption.RoastingContraptionBlockEntity;
import dev.saeta.milf.capabilities.CapabilityProvider;
import dev.saeta.milf.registries.MILFBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public class BrazenBullBlock extends DirectionalItemHandlerBlock implements CapabilityProvider {

    public static final MapCodec<BrazenBullBlock> CODEC = simpleCodec(BrazenBullBlock::new);

    public static final BooleanProperty KISU_INSIDE = BooleanProperty.create("kisu_inside");


    private static final HashMap<Direction, VoxelShape> SHAPES = new HashMap<>();

    static {
        SHAPES.put(Direction.NORTH, Shapes.or(
                Block.box(11, 0, 0, 13, 2, 2),
                Block.box(11, 0, 12, 13, 2, 14),
                Block.box(3, 0, 12, 5, 2, 14),
                Block.box(3, 1, 2, 5, 4, 4),
                Block.box(10, 4, 11, 12, 8, 14),
                Block.box(4, 4, 11, 6, 8, 14),
                Block.box(4, 4, 2, 6, 8, 5),
                Block.box(3, 0, 0, 5, 2, 2),
                Block.box(10, 4, 2, 12, 8, 5),
                Block.box(11, 1, 2, 13, 4, 4),
                Block.box(10, 1, 13, 12, 4, 15),
                Block.box(4, 1, 13, 6, 4, 15),
                Block.box(5, 5, 1, 11, 10, 15),
                Block.box(7, 3, 15, 9, 9, 16),
                Block.box(5, 10, 1, 11, 12, 5),
                Block.box(4, 6, -1, 12, 13, 1),
                Block.box(5, 6, -5, 11, 11, -1),
                Block.box(7, 11, -3, 9, 12, -1),
                Block.box(6, 10, 5, 10, 11, 12),
                Block.box(4, 6, 9, 5, 8, 11),
                Block.box(4, 8, 9, 5, 9, 13),
                Block.box(11, 8, 9, 12, 9, 13),
                Block.box(11, 6, 9, 12, 8, 11),
                Block.box(4, 9, -4, 5, 10, -3),
                Block.box(11, 9, -4, 12, 10, -3),
                Block.box(3, 10, -5, 5, 11, -4),
                Block.box(11, 10, -5, 13, 11, -4),
                Block.box(3, 11, -6, 4, 13, -5),
                Block.box(12, 11, -6, 13, 13, -5)
        ));

        SHAPES.put(Direction.EAST, Shapes.or(
                Block.box(14, 0, 11, 16, 2, 13),
                Block.box(2, 0, 11, 4, 2, 13),
                Block.box(2, 0, 3, 4, 2, 5),
                Block.box(12, 1, 3, 14, 4, 5),
                Block.box(2, 4, 10, 5, 8, 12),
                Block.box(2, 4, 4, 5, 8, 6),
                Block.box(11, 4, 4, 14, 8, 6),
                Block.box(14, 0, 3, 16, 2, 5),
                Block.box(11, 4, 10, 14, 8, 12),
                Block.box(12, 1, 11, 14, 4, 13),
                Block.box(1, 1, 10, 3, 4, 12),
                Block.box(1, 1, 4, 3, 4, 6),
                Block.box(1, 5, 5, 15, 10, 11),
                Block.box(0, 3, 7, 1, 9, 9),
                Block.box(11, 10, 5, 15, 12, 11),
                Block.box(15, 6, 4, 17, 13, 12),
                Block.box(17, 6, 5, 21, 11, 11),
                Block.box(17, 11, 7, 19, 12, 9),
                Block.box(4, 10, 6, 11, 11, 10),
                Block.box(5, 6, 4, 7, 8, 5),
                Block.box(3, 8, 4, 7, 9, 5),
                Block.box(3, 8, 11, 7, 9, 12),
                Block.box(5, 6, 11, 7, 8, 12),
                Block.box(19, 9, 4, 20, 10, 5),
                Block.box(19, 9, 11, 20, 10, 12),
                Block.box(20, 10, 3, 21, 11, 5),
                Block.box(20, 10, 11, 21, 11, 13),
                Block.box(21, 11, 3, 22, 13, 4),
                Block.box(21, 11, 12, 22, 13, 13)
        ));

        SHAPES.put(Direction.SOUTH, Shapes.or(
                Block.box(3, 0, 14, 5, 2, 16),
                Block.box(3, 0, 2, 5, 2, 4),
                Block.box(11, 0, 2, 13, 2, 4),
                Block.box(11, 1, 12, 13, 4, 14),
                Block.box(4, 4, 2, 6, 8, 5),
                Block.box(10, 4, 2, 12, 8, 5),
                Block.box(10, 4, 11, 12, 8, 14),
                Block.box(11, 0, 14, 13, 2, 16),
                Block.box(4, 4, 11, 6, 8, 14),
                Block.box(3, 1, 12, 5, 4, 14),
                Block.box(4, 1, 1, 6, 4, 3),
                Block.box(10, 1, 1, 12, 4, 3),
                Block.box(5, 5, 1, 11, 10, 15),
                Block.box(7, 3, 0, 9, 9, 1),
                Block.box(5, 10, 11, 11, 12, 15),
                Block.box(4, 6, 15, 12, 13, 17),
                Block.box(5, 6, 17, 11, 11, 21),
                Block.box(7, 11, 17, 9, 12, 19),
                Block.box(6, 10, 4, 10, 11, 11),
                Block.box(11, 6, 5, 12, 8, 7),
                Block.box(11, 8, 3, 12, 9, 7),
                Block.box(4, 8, 3, 5, 9, 7),
                Block.box(4, 6, 5, 5, 8, 7),
                Block.box(11, 9, 19, 12, 10, 20),
                Block.box(4, 9, 19, 5, 10, 20),
                Block.box(11, 10, 20, 13, 11, 21),
                Block.box(3, 10, 20, 5, 11, 21),
                Block.box(12, 11, 21, 13, 13, 22),
                Block.box(3, 11, 21, 4, 13, 22)
        ));

        SHAPES.put(Direction.WEST, Shapes.or(
                Block.box(0, 0, 3, 2, 2, 5),
                Block.box(12, 0, 3, 14, 2, 5),
                Block.box(12, 0, 11, 14, 2, 13),
                Block.box(2, 1, 11, 4, 4, 13),
                Block.box(11, 4, 4, 14, 8, 6),
                Block.box(11, 4, 10, 14, 8, 12),
                Block.box(2, 4, 10, 5, 8, 12),
                Block.box(0, 0, 11, 2, 2, 13),
                Block.box(2, 4, 4, 5, 8, 6),
                Block.box(2, 1, 3, 4, 4, 5),
                Block.box(13, 1, 4, 15, 4, 6),
                Block.box(13, 1, 10, 15, 4, 12),
                Block.box(1, 5, 5, 15, 10, 11),
                Block.box(15, 3, 7, 16, 9, 9),
                Block.box(1, 10, 5, 5, 12, 11),
                Block.box(-1, 6, 4, 1, 13, 12),
                Block.box(-5, 6, 5, -1, 11, 11),
                Block.box(-3, 11, 7, -1, 12, 9),
                Block.box(5, 10, 6, 12, 11, 10),
                Block.box(9, 6, 11, 11, 8, 12),
                Block.box(9, 8, 11, 13, 9, 12),
                Block.box(9, 8, 4, 13, 9, 5),
                Block.box(9, 6, 4, 11, 8, 5),
                Block.box(-4, 9, 11, -3, 10, 12),
                Block.box(-4, 9, 4, -3, 10, 5),
                Block.box(-5, 10, 11, -4, 11, 13),
                Block.box(-5, 10, 3, -4, 11, 5),
                Block.box(-6, 11, 12, -5, 13, 13),
                Block.box(-6, 11, 3, -5, 13, 4)
        ));
    }

    public BrazenBullBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) return null;
        return createTickerHelper(blockEntityType, MILFBlockEntities.BRAZEN_BULL.get(), BrazenBullBlock::serverTick);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BrazenBullBlockEntity brazenBullBlockEntity) {
        BrazenBullBlockEntity.serverTick(level, pos, state, brazenBullBlockEntity);
    }

    @Override
    public SoundEvent getInsertSound(boolean isFailed, UseItemOnContext context) {
        return isFailed ? SoundEvents.COPPER_TRAPDOOR_OPEN : SoundEvents.COPPER_TRAPDOOR_CLOSE;
    }

    @Override
    public SoundEvent getExtractSound(UseItemOnContext context) {
        return SoundEvents.IRON_TRAPDOOR_OPEN;
    }

    @Override
    protected MapCodec<? extends BaseDirectionalEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getClockWise())
                .setValue(KISU_INSIDE, false);
    }

    @Override
    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                MILFBlockEntities.BRAZEN_BULL.get(),
                ( blockEntity,  direction) -> blockEntity.getItemHandler()
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new BrazenBullBlockEntity(blockPos, blockState);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KISU_INSIDE);
        super.createBlockStateDefinition(builder);
    }
}
