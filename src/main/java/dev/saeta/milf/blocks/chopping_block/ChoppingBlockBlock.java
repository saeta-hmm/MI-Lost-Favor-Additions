package dev.saeta.milf.blocks.chopping_block;

import com.mojang.serialization.MapCodec;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlock;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import dev.saeta.milf.registries.MILFBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class ChoppingBlockBlock extends BaseEntityBlock {

    public static final MapCodec<ChoppingBlockBlock> CODEC = simpleCodec(ChoppingBlockBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 4, 15),
            Block.box(2, 4, 2, 14, 14, 14)
    );

    public ChoppingBlockBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChoppingBlockBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, MILFBlockEntities.CHOPPING_BLOCK.get(), ChoppingBlockBlock::tick);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ChoppingBlockBlockEntity choppingBlockBlockEntity) {
        ChoppingBlockBlockEntity.tick(level, pos, state, choppingBlockBlockEntity);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        var blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof ChoppingBlockBlockEntity choppingBlockBlockEntity) {

            if(player.isShiftKeyDown() && stack.isEmpty() && choppingBlockBlockEntity.tryExtract()){
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if(choppingBlockBlockEntity.tryInsert(stack.copyWithCount(1))){
                if(!level.isClientSide){
                    stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if(choppingBlockBlockEntity.tryInsert(player.getOffhandItem().copyWithCount(1))){
                if(!level.isClientSide){
                    player.getOffhandItem().shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (!level.isClientSide()) {



                if(choppingBlockBlockEntity.canOpen(player)) {
                    player.openMenu(choppingBlockBlockEntity, pos);

                }
            }

            return ItemInteractionResult.CONSUME;
        }



        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {

        if(!state.is(newState.getBlock())) {

            if (level.getBlockEntity(pos) instanceof ChoppingBlockBlockEntity choppingBlockBlockEntity) {
                Containers.dropContents(level, pos, choppingBlockBlockEntity);
            }

        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
