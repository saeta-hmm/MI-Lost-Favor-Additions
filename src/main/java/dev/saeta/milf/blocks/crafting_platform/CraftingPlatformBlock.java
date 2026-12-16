package dev.saeta.milf.blocks.crafting_platform;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.brazen_bull.BrazenBullBlock;
import dev.saeta.milf.blocks.brazen_bull.BrazenBullBlockEntity;
import dev.saeta.milf.blocks.workbench.ImprovedWorkbenchBlock;
import dev.saeta.milf.blocks.workbench.ImprovedWorkbenchBlockEntity;
import dev.saeta.milf.registries.MILFBlockEntities;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.function.Function;

public class CraftingPlatformBlock extends BaseEntityBlock {

    public static final MapCodec<CraftingPlatformBlock> CODEC = simpleCodec(CraftingPlatformBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(5, 0, 5, 11, 1, 11),
            Block.box(7, 1, 7, 9, 2, 9),
            Block.box(0, 2, 0, 16, 3, 16)
    );

    private static final HashMap<Integer, VoxelShape> cachedShapes = new HashMap<>();
    private static final HashMap<Integer, VoxelShape> cachedCollisionShapes = new HashMap<>();

    public CraftingPlatformBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if(level.getBlockEntity(pos) instanceof CraftingPlatformBlockEntity blockEntity) {
            return cachedShapes.computeIfAbsent(blockEntity.getSlotsMask(), mask -> computeShape(mask, false));
        }
        return SHAPE;
    }

    @Override
    public @org.jetbrains.annotations.Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (!level.isClientSide()) return null;
        return createTickerHelper(blockEntityType, MILFBlockEntities.CRAFTING_PLATFORM.get(), CraftingPlatformBlock::clientTick);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CraftingPlatformBlockEntity craftingPlatformBlockEntity) {
        CraftingPlatformBlockEntity.clientTick(level, pos, state, craftingPlatformBlockEntity);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof CraftingPlatformBlockEntity blockEntity) {
            return cachedCollisionShapes.computeIfAbsent(blockEntity.getSlotsMask(), mask -> computeShape(mask, true));
        }
        return SHAPE;
    }

    private static VoxelShape computeShape(int mask, boolean forCollision) {
        VoxelShape shape = SHAPE;
        float half = 0.167f;

        for (int i = 0; i < 27; i++) {
            if ((mask & (1 << i)) != 0) {
                float centerX = (i % 3 + 0.5f) / 3f;
                float centerY = (i / 9 + 0.5f) / 3f + 3f / 16f;
                float centerZ = ((i / 3) % 3 + 0.5f) / 3f;

                VoxelShape itemBox = Shapes.box(
                        centerX - half, centerY - half, centerZ - half,
                        centerX + half, (forCollision ? Math.min(1, (centerY + half)) : (centerY + half)), centerZ + half
                );

                shape = Shapes.or(shape, itemBox);
            }
        }

        return shape.optimize();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CraftingPlatformBlockEntity(pos, state);
    }
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {



        var blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity) {

            if(!craftingPlatformBlockEntity.getCurrentOutput().isEmpty()){

                if (!level.isClientSide()) {
                    craftingPlatformBlockEntity.extractOutput();

                }

                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            var recipeHolder = craftingPlatformBlockEntity.getCurrentRecipe();

            if(recipeHolder.isPresent()) {

                var recipe = recipeHolder.get().value();

                if(recipe.tool().test(stack)) {

                    craftingPlatformBlockEntity.onToolHit();

                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }

            }

            if (!level.isClientSide()) {
                player.openMenu(craftingPlatformBlockEntity, pos);
            }

        }



        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }


    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {

        if(!state.is(newState.getBlock())) {

            if (level.getBlockEntity(pos) instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity) {
                Containers.dropContents(level, pos, craftingPlatformBlockEntity);
                if(!craftingPlatformBlockEntity.getCurrentOutput().isEmpty()){
                    craftingPlatformBlockEntity.extractOutput();
                }
            }

        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
