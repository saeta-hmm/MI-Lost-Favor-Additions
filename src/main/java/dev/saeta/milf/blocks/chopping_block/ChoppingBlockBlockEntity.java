package dev.saeta.milf.blocks.chopping_block;

import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import dev.saeta.milf.recipes.SingleRecipeInput;
import dev.saeta.milf.recipes.chopping_block.ChoppingBlockRecipe;
import dev.saeta.milf.registries.MILFBlockEntities;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.util.RecipeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ChoppingBlockBlockEntity extends BaseContainerBlockEntity {

    private NonNullList<ItemStack> item = NonNullList.withSize(1, ItemStack.EMPTY);
    private Optional<ResourceLocation> currentRecipeId = Optional.empty();

    private float recipeProgress = 0;
    private float speedMultiplier = 1;

    public ChoppingBlockBlockEntity(BlockPos pos, BlockState blockState) {
        super(MILFBlockEntities.CHOPPING_BLOCK.get(), pos, blockState);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.milf.chopping_block");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return item;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        item =  items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ChoppingBlockScreenHandler(containerId, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, item, registries);
        currentRecipeId.ifPresent(resourceLocation -> tag.putString("currentRecipeId", resourceLocation.toString()));
        tag.putFloat("recipeProgress", recipeProgress);

        tag.putFloat("speedMultiplier", speedMultiplier);

    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        item = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, item, registries);
        if(tag.contains("currentRecipeId")){
            currentRecipeId = Optional.ofNullable(ResourceLocation.tryParse(tag.getString("currentRecipeId")));
        } else {
            currentRecipeId = Optional.empty();
        }

        if(tag.contains("recipeProgress")){
            recipeProgress = tag.getFloat("recipeProgress");
        }

        if(tag.contains("speedMultiplier")){
            speedMultiplier = tag.getFloat("speedMultiplier");
        }
    }

    @Override
    public boolean stillValid(Player player) {
        Level level = getLevel();
        if (level == null) {
            return false;
        } else {
            return level.getBlockEntity(worldPosition) == this
                    && player.canInteractWithBlock(worldPosition, -2)
                    && !player.getMainHandItem().isEmpty()
                    && (currentRecipeId.isEmpty() || canOpen(player));
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if(level != null && !level.isClientSide() && level.isLoaded(worldPosition)){
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
        var holder = RecipeUtil.getValidRecipe(level, MILFRecipeTypes.CHOPPING_BLOCK, new SingleRecipeInput(getItem(0)));
        currentRecipeId = holder.map(RecipeHolder::id);

    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if(!getItem(slot).isEmpty()){ return false; }
        var holder = RecipeUtil.getValidRecipe(level, MILFRecipeTypes.CHOPPING_BLOCK, new SingleRecipeInput(stack));
        return holder.isPresent();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ChoppingBlockBlockEntity choppingBlockBlockEntity){
        choppingBlockBlockEntity.tick();
    }

    private void tick(){

    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    public float getRecipeProgress() {
        return recipeProgress;
    }


    @Override
    public boolean canOpen(Player player) {
        if(currentRecipeId.isEmpty()){return false;}


        var currentRecipe = level.getRecipeManager().byKey(currentRecipeId.get());
        if(currentRecipe.isEmpty())return false;

        var recipe = currentRecipe.get().value();

        if(!(recipe instanceof ChoppingBlockRecipe choppingBlockRecipe)){ return false;}

        ItemStack tool = player.getMainHandItem();

        return worldPosition.distToCenterSqr(player.position()) < 2 && choppingBlockRecipe.tool().test(tool);
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return false;
    }

    public Optional<ResourceLocation> getCurrentRecipeId(){ return currentRecipeId; }

    public boolean tryInsert(ItemStack toInsert){
        if(item.getFirst().isEmpty() && !toInsert.isEmpty() && canPlaceItem(0, toInsert)) {
            if(!level.isClientSide){
                setItem(0, toInsert);
                level.playSound(
                        null,
                        worldPosition,
                        SoundEvents.BAMBOO_WOOD_PLACE,
                        SoundSource.BLOCKS,
                        1.2f,
                        0.8f
                );
            }

            return true;
        }
        return false;
    }

    public boolean tryExtract(){
        if(!item.getFirst().isEmpty()){
            if(!level.isClientSide){
                Block.popResourceFromFace(level, worldPosition, Direction.UP, removeItem(0, 1));
                level.playSound(
                        null,
                        worldPosition,
                        SoundEvents.BAMBOO_WOOD_BREAK,
                        SoundSource.BLOCKS,
                        1.2f,
                        0.8f
                );
            }

            return true;
        }
        return false;
    }

    public void craft(){
        if(currentRecipeId.isEmpty()){return;}

        var currentRecipe = level.getRecipeManager().byKey(currentRecipeId.get());
        if(currentRecipe.isEmpty())return;

        var recipe = currentRecipe.get().value();

        if(!(recipe instanceof ChoppingBlockRecipe choppingBlockRecipe)){ return;}

        ItemStack output = choppingBlockRecipe.output().copy();

        for(int i = 0; i < output.getCount(); ++i){
            Block.popResourceFromFace(level, worldPosition, Direction.UP, output.copyWithCount(1));
        }


        setItem(0, ItemStack.EMPTY);

    }

    public void handleHit(float accuracy){
        if(level == null) return;
        if(recipeProgress == 0 && accuracy == 1) {
            speedMultiplier=Mth.approach(speedMultiplier, 3, 0.5f);
        } else {
            speedMultiplier=1;
        }
        recipeProgress = Mth.approach(recipeProgress, 1, accuracy);
        if(recipeProgress == 1){
            recipeProgress = 0;
            craft();
            level.playSound(
                    null,
                    worldPosition,
                    SoundEvents.BAMBOO_WOOD_BREAK,
                    SoundSource.BLOCKS,
                    1.2f+ 0.1f*speedMultiplier,
                    0.5f + 0.2f*speedMultiplier
            );

        } else {
            level.playSound(
                    null,
                    worldPosition,
                    SoundEvents.BAMBOO_WOOD_BREAK,
                    SoundSource.BLOCKS,
                    0.7f,
                    1.4f
            );
        }
        setChanged();
    }

    public boolean canNextHitCraft(float accuracy){
        return recipeProgress + accuracy >= 1;
    }
}
