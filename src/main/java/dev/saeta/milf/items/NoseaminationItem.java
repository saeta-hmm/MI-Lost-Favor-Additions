package dev.saeta.milf.items;

import com.alessandro.astages.AStages;
import com.alessandro.astages.api.holder.AHolder;
import com.alessandro.astages.api.util.AStagesUtils;
import com.alessandro.astages.engine.server.MiscStorage;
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
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class NoseaminationItem extends Item {

    public static int USE_TICKS = 60;

    public NoseaminationItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {




        if(level instanceof ServerLevel serverLevel && livingEntity instanceof Player player) {

            HashMap<String, Deposit> stageToDepositMap = Deposit.getStageToDepositMap(serverLevel.registryAccess());
            Set<String> stages = MiscStorage.ALL_STAGES;

            ArrayList<Deposit> depositsToScan = new ArrayList<>();

            stages.forEach(stage -> {
                if(AStagesUtils.hasStage(AHolder.player(player), stage) && stageToDepositMap.containsKey(stage) ) {
                    depositsToScan.add(stageToDepositMap.get(stage));
                }
            });

            var deposits = DepositUtil.getAllDepositsInRange(depositsToScan.toArray(new Deposit[0]), livingEntity.getOnPos(), serverLevel, 333);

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


}
