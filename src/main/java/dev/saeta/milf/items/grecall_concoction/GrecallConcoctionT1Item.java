package dev.saeta.milf.items.grecall_concoction;

import dev.saeta.milf.items.recall_concoction.RecallConcoctionAttachmentType;
import dev.saeta.milf.networking.ClientRequestsManager;
import dev.saeta.milf.networking.data.GrecallConcoctionTier;
import dev.saeta.milf.networking.payloads.GrecallConcoctionRequestPayload;
import dev.saeta.milf.registries.MILFAttachmentTypes;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.GraveUtil;
import dev.saeta.milf.util.NotificationUtil;
import dev.saeta.milf.util.ServerScheduler;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class GrecallConcoctionT1Item extends Item {
    public GrecallConcoctionT1Item(Properties properties) {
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (level.isClientSide()) return stack;
        if (!(livingEntity instanceof ServerPlayer player)) return stack;
        if (!(level instanceof ServerLevel serverLevel)) return stack;

        var lastGrave = GraveUtil.getLastGrave(player);

        if(lastGrave == null) {
            NotificationUtil.sendNotification(player, Component.translatable("milf.grecall_concoction.no_grave"), 100);
            return stack;
        }

        if(!GraveUtil.isGraveInSameDimension(lastGrave, serverLevel)){
            NotificationUtil.sendNotification(player, Component.translatable("milf.grecall_concoction.wrong_dimension"), 100);
            return stack;
        }

        if(!GraveUtil.isGraveInRange(lastGrave, player, 1000)){
            NotificationUtil.sendNotification(player, Component.translatable("milf.grecall_concoction.grave_too_far"), 100);
            return stack;
        }

        serverLevel.playSound(null, player.blockPosition().above(), MILFSounds.WHISPER, SoundSource.MASTER);

        ServerScheduler.scheduleTask(5, () -> ClientRequestsManager.sendRequest(player, new GrecallConcoctionRequestPayload(GrecallConcoctionTier.T1)));

        stack.shrink(1);
        return stack;
    }
}
