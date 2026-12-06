package dev.saeta.milf.items;

import aztech.modern_industrialization.machines.MachineBlockEntity;
import dev.saeta.milf.client.notifications.Notification;
import dev.saeta.milf.client.notifications.NotificationManager;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipeInput;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.CommonUtil;
import dev.saeta.milf.util.NotificationUtil;
import dev.saeta.milf.util.RecipeUtil;
import dev.saeta.milf.util.ServerScheduler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class MIUpgraderItem extends Item {
    public MIUpgraderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);

        MIUpgraderRecipeInput miUpgraderRecipeInput = new MIUpgraderRecipeInput(new ItemStack(blockState.getBlock()));
        var recipeHolder = RecipeUtil.getValidRecipe(context.getLevel(), MILFRecipeTypes.MI_UPGRADER, miUpgraderRecipeInput);

        if(recipeHolder.isEmpty() || context.getPlayer() == null) return InteractionResult.PASS;

        var recipe = recipeHolder.get();


        var outputBlockItemsStack = recipe.value().outputBlock();


        if (!(outputBlockItemsStack.getItem() instanceof BlockItem blockItem)) {
            return InteractionResult.PASS;
        }

        var checkResult = CommonUtil.checkAndRemoveItems(
                context.getPlayer(),
                recipe.value().upgradeMaterials().stream().map(sizedIngredient -> sizedIngredient.getItems()[0]).toList(),
                false
        );

        if(checkResult.isEnough()){
            var newBlockState = blockItem.getBlock().defaultBlockState();


            if(level.isClientSide) {

                level.setBlockAndUpdate(blockPos, newBlockState);


            } else {

                BlockEntity blockEntity = level.getBlockEntity(blockPos);

                if(blockEntity instanceof MachineBlockEntity machineBlockEntity) {

                    CompoundTag machineData = machineBlockEntity.saveWithoutMetadata(level.registryAccess());

                    level.removeBlockEntity(blockPos);
                    level.setBlockAndUpdate(blockPos, newBlockState);

                    var newBlockEntity = level.getBlockEntity(blockPos);

                    if(!(newBlockEntity instanceof MachineBlockEntity mewMachineBlockEntity)) {
                        return InteractionResult.FAIL;
                    }

                    mewMachineBlockEntity.load(machineData, level.registryAccess(), true);

                } else if (blockEntity != null) {
                    if(!setBlockAndTransferBEData(blockEntity, level, blockPos, newBlockState)) return InteractionResult.FAIL;
                }
            }

            if(level instanceof ServerLevel serverLevel){
                CommonUtil.particleFrame(ParticleTypes.INSTANT_EFFECT, new Vec3(blockPos.getX(), blockPos.getY(), blockPos.getZ()), new Vec3(1,1,1), serverLevel);
                serverLevel.playSound(null, blockPos.above(), MILFSounds.MI_UPGRADER, SoundSource.BLOCKS, 1f, 1f);
            }


            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {

            if(context.getPlayer() instanceof ServerPlayer serverPlayer){
                int delay = 0;
                for(ItemStack missingItem : checkResult.missingItems()){

                    ServerScheduler.scheduleTask(delay, () -> {
                        NotificationUtil.sendNotification(serverPlayer, Component.translatable("milf.mi_upgrader.missing_item", missingItem.getItem().getDescription(), missingItem.getCount()), 60);
                    });

                    delay+=5;

                }
            }


            return InteractionResult.FAIL;
        }


    }


    private <T extends BlockEntity> boolean setBlockAndTransferBEData(T blockEntity, Level level, BlockPos blockPos, BlockState newBlockState) {
        CompoundTag machineData = blockEntity.saveWithoutMetadata(level.registryAccess());

        level.removeBlockEntity(blockPos);
        level.setBlockAndUpdate(blockPos, newBlockState);

        var newBlockEntity = level.getBlockEntity(blockPos);

        if(newBlockEntity == null) {
            return false;
        }

        newBlockEntity.loadWithComponents(machineData, level.registryAccess());
        newBlockEntity.setChanged();
        return true;
    }

}
