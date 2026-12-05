package dev.saeta.milf.items.recall_concoction;

import dev.saeta.milf.networking.payloads.NotificationPayload;
import dev.saeta.milf.registries.MILFAttachmentTypes;
import dev.saeta.milf.registries.MILFBlockTags;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.util.NotificationUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class RecallConcoctionItem extends Item {
    public RecallConcoctionItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 80;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (level.isClientSide()) return stack;
        if (!(livingEntity instanceof ServerPlayer player)) return stack;

        Vec3 returnPos;
        ResourceKey<Level> returnDim;

        if(player.hasData(MILFAttachmentTypes.RECALL_CONCOCTION)){
            RecallConcoctionAttachmentType savedData = player.getData(MILFAttachmentTypes.RECALL_CONCOCTION);
            returnPos = savedData.returnPos();
            returnDim = savedData.returnDim();
        } else if (player.getRespawnPosition() != null){
            returnPos = player.getRespawnPosition().getCenter();
            returnDim = player.getRespawnDimension();
        } else {
            returnPos = player.level().getSharedSpawnPos().getCenter();
            returnDim = player.getRespawnDimension();
        }


        player.getCooldowns().addCooldown(stack.getItem(), 40);

        player.teleportTo(player.server.getLevel(returnDim), returnPos.x, returnPos.y, returnPos.z, player.getYRot(), player.getXRot());

        player.serverLevel().playSound(null,player.blockPosition(),SoundEvents.VEX_AMBIENT, SoundSource.MASTER, 1f, 0.5f);

        stack.shrink(1);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {

        if(context.getHand() != InteractionHand.MAIN_HAND) return InteractionResult.PASS;

        if(!context.getLevel().getBlockState(context.getClickedPos()).is(MILFBlockTags.RECALL_CONCOCTION_BLOCKS)) return InteractionResult.PASS;

        Player player = context.getPlayer();

        if(!context.getLevel().isClientSide() && player instanceof ServerPlayer serverPlayer){

            var data = new RecallConcoctionAttachmentType(player.position(), context.getLevel().dimension());
            player.setData(MILFAttachmentTypes.RECALL_CONCOCTION, data);
            NotificationUtil.sendNotification(serverPlayer, Component.translatable("milf.recall_concoction.new_pos"), 80);

        }


        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
