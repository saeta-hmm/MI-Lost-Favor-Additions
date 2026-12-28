package dev.saeta.milf.blocks.crafting_platform;

import dev.saeta.handbaglib.util.RecipeUtil;
import dev.saeta.milf.recipes.crafting_platform.CraftingPlatformRecipe;
import dev.saeta.milf.recipes.crafting_platform.CraftingPlatformRecipeInput;
import dev.saeta.milf.registries.MILFBlockEntities;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class CraftingPlatformBlockEntity extends BaseContainerBlockEntity {

    private ItemStack currentOutput = ItemStack.EMPTY;


    private NonNullList<ItemStack> craftingGrid = NonNullList.withSize(27, ItemStack.EMPTY);
    private int slotsMask = 0;

    private Vec3i clientSelectedGridPos = null;
    private float interpolatedClientUseProgress = 0;

    private float clientSpinDegrees = 0;
    private float prevClientSpinDegrees = 0;

    private int clientSelectTicks = 0;
    private int prevClientSelectTicks = 0;
    private final static int MAX_SELECT_TICKS = 100;

    private Direction lastDirection = Direction.NORTH;

    private int toolHits = 0;

    private HashMap<Integer, Float> indexToItemRotationMap = new HashMap<>();

    public CraftingPlatformBlockEntity(BlockPos pos, BlockState blockState) {
        super(MILFBlockEntities.CRAFTING_PLATFORM.get(), pos, blockState);
    }

    public void setClientSpinDegrees(float clientSpinDegrees) {
        this.clientSpinDegrees = clientSpinDegrees;
        prevClientSpinDegrees = clientSpinDegrees;
    }


    public Direction getLastDirection() {
        return lastDirection;
    }

    public float getClientSpinDegrees() {
        return clientSpinDegrees;
    }

    public float getInterpolatedClientSpinDegrees(float partialTicks) {
        return Mth.lerp(partialTicks, prevClientSpinDegrees, clientSpinDegrees);
    }

    public float getInterpolatedSelectProgress(float partialTicks) {
        return Mth.lerp(partialTicks, (float) prevClientSelectTicks / MAX_SELECT_TICKS, (float) clientSelectTicks / MAX_SELECT_TICKS);
    }

    public int getSlotsMask() {
        if (!currentOutput.isEmpty()) {
            return (1 << getContainerSize()) - 1;
        }
        return slotsMask;
    }

    private void computeSlotsMask() {
        int mask = 0;
        for (int i = 0; i < getContainerSize(); i++) {
            if (!getItem(i).isEmpty()) {
                mask |= (1 << i);
            }
        }
        slotsMask = mask;
    }

    public void setInterpolatedClientUseProgress(float interpolatedClientUseProgress) {
        this.interpolatedClientUseProgress = interpolatedClientUseProgress;
    }

    public float getInterpolatedClientUseProgress() {
        return interpolatedClientUseProgress;
    }

    public Vec3i getClientSelectedGridPos() {
        return clientSelectedGridPos;
    }

    public boolean checkGridPos(Vec3i gridPos) {
        int index = gridPos.getX() + gridPos.getZ() * 3 + gridPos.getY() * 9;
        return (slotsMask & (1 << index)) != 0;
    }

    public void setClientSelectedGridPos(Vec3i gridPos) {
        if (gridPos == null || !gridPos.equals(clientSelectedGridPos)) {
            clientSelectTicks = 0;
            prevClientSelectTicks = 0;
        }
        clientSelectedGridPos = gridPos;

    }

    public int gentIndexFromGridPos(Vec3i gridPos) {
        return gridPos.getX() + gridPos.getZ() * 3 + gridPos.getY() * 9;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CraftingPlatformBlockEntity craftingPlatformBlockEntity) {
        craftingPlatformBlockEntity.tick();
    }

    private void tick() {
        if (level == null) return;
        prevClientSpinDegrees = clientSpinDegrees;

        if (clientSpinDegrees > 0) {
            clientSpinDegrees -= 15;
            if (clientSpinDegrees < 0) {
                clientSpinDegrees = 0;
            }
        }

        if (clientSelectedGridPos != null) {
            prevClientSelectTicks = clientSelectTicks;
            clientSelectTicks++;
            if (clientSelectTicks % 100 == 0) {
                prevClientSelectTicks = 0;
                clientSelectTicks = 0;
            }

        }


    }

    public static int rotateSlotIndex(int index, Direction direction) {

        int x = index % 3;
        int z = (index / 3) % 3;
        int y = index / 9;

        int rotX;
        int rotZ;

        switch (direction) {
            case SOUTH -> {
                rotX = x;
                rotZ = z;

            }
            case EAST -> {
                rotX = z;
                rotZ = 2 - x;

            }
            case WEST -> {
                rotX = 2 - z;
                rotZ = x;
            }
            default -> {
                rotX = 2 - x;
                rotZ = 2 - z;
            }
        }

        return rotX + rotZ * 3 + y * 9;
    }

    public Optional<RecipeHolder<CraftingPlatformRecipe>> getCurrentRecipe() {

        for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {

            List<ItemStack> possibleInput = NonNullList.withSize(craftingGrid.size(), ItemStack.EMPTY);

            for (int i = 0; i < craftingGrid.size(); i++) {
                ItemStack stack = craftingGrid.get(i);
                possibleInput.set(rotateSlotIndex(i, direction), stack);
            }

            var possibleRecipe = RecipeUtil.getValidRecipe(level, MILFRecipeTypes.CRAFTING_PLATFORM, new CraftingPlatformRecipeInput(possibleInput));

            if (possibleRecipe.isPresent()) {
                lastDirection = direction;
                setChanged();
                return possibleRecipe;
            }

        }

        return Optional.empty();

    }

    public void extractOutput() {
        level.playSound(
                null,
                worldPosition,
                SoundEvents.CHISELED_BOOKSHELF_INSERT,
                SoundSource.BLOCKS,
                1.3f,
                0.3f
        );

        Block.popResource(level, worldPosition, currentOutput);

        currentOutput = ItemStack.EMPTY;
        setChanged();
    }

    public void onToolHit() {
        toolHits++;

        if (level.isClientSide) {
            clientSpinDegrees = 45 * (toolHits + 1);
            if (clientSpinDegrees > 360) {
                clientSpinDegrees = 360;
            }
        } else {
            level.playSound(
                    null,
                    worldPosition,
                    SoundEvents.CHISELED_BOOKSHELF_INSERT,
                    SoundSource.BLOCKS,
                    0.6f + 0.1f * toolHits,
                    0.4f + 0.3f * toolHits
            );
        }

        if (toolHits % 3 == 0) {
            toolHits = 0;

            if (level.isClientSide) {
                return;
            }

            var holder = getCurrentRecipe();

            if (holder.isPresent()) {
                var recipe = holder.get().value();

                currentOutput = recipe.result().copy();
                craftingGrid = NonNullList.withSize(27, ItemStack.EMPTY);
                setChanged();
            }

        }

    }

    public ItemStack getCurrentOutput() {
        return currentOutput;
    }

    public void setItemRotation(int index, float rotation) {
        indexToItemRotationMap.put(index, rotation);
        setChanged();
    }

    public Float getItemRotation(int index) {
        return indexToItemRotationMap.get(index);
    }

    public void setItemRotationsFromDirection(Direction direction) {
        for (int i = 0; i < 27; i++) {
            indexToItemRotationMap.put(i, direction.toYRot() * Mth.DEG_TO_RAD);
        }
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return false;
    }


    @Override
    public boolean canOpen(Player player) {
        return currentOutput.isEmpty();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.milf.crafting_platform");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return craftingGrid;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        craftingGrid = items;
        computeSlotsMask();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CraftingPlatformScreenHandler(containerId, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return craftingGrid.size();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveAllItems(tag, craftingGrid, true, registries);

        if (!currentOutput.isEmpty()) {
            tag.put("currentOutputItem", currentOutput.save(registries));
        }

    }

    //same as ContainerHelper.saveAllItems
    private CompoundTag saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, boolean alwaysPutTag, HolderLookup.Provider levelRegistry) {
        ListTag listtag = new ListTag();

        for (int i = 0; i < items.size(); i++) {
            ItemStack itemstack = items.get(i);
            if (!itemstack.isEmpty()) {
                CompoundTag compoundtag = new CompoundTag();
                compoundtag.putByte("Slot", (byte) i);
                if (indexToItemRotationMap.containsKey(i)) {
                    compoundtag.putFloat("Rotation", indexToItemRotationMap.get(i));
                }
                listtag.add(itemstack.save(levelRegistry, compoundtag));
            }
        }

        if (!listtag.isEmpty() || alwaysPutTag) {
            tag.put("Items", listtag);
        }

        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        craftingGrid.clear();
        loadAllItems(tag, craftingGrid, registries);
        computeSlotsMask();

        if (tag.contains("currentOutputItem")) {
            currentOutput = ItemStack.parseOptional(registries, tag.getCompound("currentOutputItem"));
        } else {
            currentOutput = ItemStack.EMPTY;
        }
    }

    //same as ContainerHelper.loadAllItems
    public void loadAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider levelRegistry) {
        ListTag listtag = tag.getList("Items", 10);

        for (int i = 0; i < listtag.size(); i++) {
            CompoundTag compoundtag = listtag.getCompound(i);
            int j = compoundtag.getByte("Slot") & 255;
            if (j >= 0 && j < items.size()) {
                items.set(j, ItemStack.parse(levelRegistry, compoundtag).orElse(ItemStack.EMPTY));
                if (compoundtag.contains("Rotation")) {
                    indexToItemRotationMap.put(j, compoundtag.getFloat("Rotation"));
                }
            }

        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        computeSlotsMask();
        if (level != null && !level.isClientSide() && level.isLoaded(worldPosition)) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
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


}
