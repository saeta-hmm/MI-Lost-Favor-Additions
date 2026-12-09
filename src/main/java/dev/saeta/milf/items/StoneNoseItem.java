package dev.saeta.milf.items;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.Deposit;
import dev.saeta.milf.networking.payloads.DepositsScanPayload;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFRegistryKeys;
import dev.saeta.milf.util.DepositUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.network.PacketDistributor;

public class StoneNoseItem extends Item {

    public static int USE_TICKS = 60;

    public StoneNoseItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {

        ResourceLocation depositId = stack.get(MILFDataComponents.DEPOSIT_ID);
        if (depositId == null) {
            return stack;
        }

        Deposit deposit = level.registryAccess().registry(MILFRegistryKeys.DEPOSITS).map(registry -> registry.get(depositId)).orElse(null);

        if(deposit == null){
            return stack;
        }

        if(level instanceof ServerLevel serverLevel){
            var deposits = DepositUtil.getAllDepositsInRange(new Deposit[]{deposit}, livingEntity.getOnPos(), serverLevel, 666);

            if(livingEntity instanceof ServerPlayer serverPlayer){
                serverPlayer.getCooldowns().addCooldown(stack.getItem(), 100);
                PacketDistributor.sendToPlayer(serverPlayer, new DepositsScanPayload(deposits));

            }

        }

        livingEntity.playSound(SoundEvents.TURTLE_AMBIENT_LAND, 1f, 1.4f);


        stack.shrink(1);

        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        //player.playSound(SoundEvents.SNIFFER_SNIFFING);

        player.startUsingItem(hand);

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return Integer.MAX_VALUE;
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation depositId = stack.get(MILFDataComponents.DEPOSIT_ID);
        if (depositId == null || !FMLEnvironment.dist.isClient()) {
            return super.getName(stack);
        }

        return ClientName.getDepositName(stack, depositId);


    }

    private static class ClientName{
        private static Component getDepositName(ItemStack stack,  ResourceLocation depositId){
            Component baseName = Component.translatable("item.milf.stone_nose");

            ClientLevel level = Minecraft.getInstance().level;
            if(level == null){
                return baseName;
            }

            Deposit deposit = level.registryAccess().registry(MILFRegistryKeys.DEPOSITS).map(registry -> registry.get(depositId)).orElse(null);

            if(deposit == null){
                return baseName;
            }


            return Component.translatable("milf.stone_nose.name_and_ore", deposit.oreItem().getDefaultInstance().getHoverName());
        }
    }
}
