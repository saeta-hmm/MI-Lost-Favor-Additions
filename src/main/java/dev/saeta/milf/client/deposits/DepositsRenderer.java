package dev.saeta.milf.client.deposits;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.handbaglib.client.rendering.GenericNumberTextWidget;
import dev.saeta.handbaglib.client.rendering.TimerWidget;
import dev.saeta.milf.data.Deposit;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class DepositsRenderer {
    public final static ResourceLocation ID = MILostFavor.locate("deposits_renderer");

    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/stone_nose_gui.png");
    private final static ResourceLocation GUI_TEXTURE_ACTIVE = MILostFavor.locate("textures/gui/stone_nose_gui_active.png");
    private final static ResourceLocation GUI_TEXTURE_TIMER = MILostFavor.locate("textures/gui/stone_nose_gui_timer.png");

    private static BlockPos targetDepositPos = null;
    private static final HashMap<BlockPos, Integer> depositOrder = new HashMap<>();
    private static int orderTicks = 0;

    private static final CopyOnWriteArrayList<DepositsRenderBundle> depositBundles = new CopyOnWriteArrayList<>();
    private final static GenericNumberTextWidget distanceWidget = new GenericNumberTextWidget(0xFFaea994).stripDecimalPart().centered();
    private final static GenericNumberTextWidget timerWidget = new TimerWidget(0xFFaea994).centered();

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {

        if (!depositBundles.isEmpty()) {

            for (DepositsRenderBundle bundle : depositBundles) {
                bundle.render(guiGraphics, deltaTracker);
            }

            for (int i = 0; i < depositBundles.size(); i++) {
                DepositsRenderBundle bundle = depositBundles.get(i);
                bundle.renderTimer(guiGraphics, deltaTracker, i);
                bundle.renderTarget(guiGraphics, deltaTracker);

            }

        }
    }

    public static void addDepositBundle(HashMap<Deposit, ArrayList<BlockPos>> deposits, int lifespan) {
        depositBundles.add(new DepositsRenderBundle(deposits, lifespan));
        reorderDeposits();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        if (!depositBundles.isEmpty()) {

            resetTargetPos();

            depositBundles.removeIf(DepositsRenderBundle::tick);

            orderTicks++;
            if (orderTicks % 9 == 0) {
                orderTicks = 0;
                reorderDeposits();
            }

        }
    }

    private static void resetTargetPos() {

        if (Minecraft.getInstance().player == null) return;

        targetDepositPos = depositBundles.stream().flatMap(buncle ->
                buncle.deposits.values().stream()
        ).flatMap(List::stream).sorted(Comparator.comparingDouble(blockPos ->
                blockPos.distSqr(Minecraft.getInstance().player.getOnPos()))
        ).filter(blockPos -> {
            Vec3 screenPos = RenderUtil.projectPosToScreen(blockPos.getCenter());
            return RenderUtil.isInTheCenterOfScreen(screenPos, 19);
        }).findFirst().orElse(null);

    }

    private static void reorderDeposits() {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        ArrayList<BlockPos> deposits = new ArrayList<>();
        for (DepositsRenderBundle bundle : depositBundles) {
            for (ArrayList<BlockPos> blockPosList : bundle.deposits.values()) {
                deposits.addAll(blockPosList);
            }
        }

        deposits.sort(Comparator.comparingDouble(blockPos -> blockPos.distSqr(player.getOnPos())));
        depositOrder.clear();
        for (int i = 0; i < deposits.size(); i++) {
            depositOrder.put(deposits.get(i), i);
        }
    }

    private static class DepositsRenderBundle {

        private final HashSet<BlockPos> revealedDeposits = new HashSet<>();
        private int revealedDistance;
        private int ticks;
        private final HashMap<Deposit, ArrayList<BlockPos>> deposits;

        private final int lifespan;

        public DepositsRenderBundle(HashMap<Deposit, ArrayList<BlockPos>> deposits, int lifespan) {
            this.deposits = deposits;
            this.ticks = lifespan;
            this.lifespan = lifespan;
        }

        public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {

            PoseStack poseStack = guiGraphics.pose();

            if (Minecraft.getInstance().player == null) return;
            for (Map.Entry<Deposit, ArrayList<BlockPos>> entry : deposits.entrySet()) {
                Deposit deposit = entry.getKey();
                ArrayList<BlockPos> depositBlockPosArray = entry.getValue();

                for (BlockPos blockPos : depositBlockPosArray) {

                    if (blockPos.distSqr(Minecraft.getInstance().player.getOnPos()) >= revealedDistance * revealedDistance) {
                        continue;
                    } else {
                        if (revealedDeposits.add(blockPos)) {
                            float soundPitch = Math.min(1.4f, 0.8f + revealedDeposits.size() * 0.05f);
                            float soundVolume = (float) Math.max(0.3f, (700 - Math.sqrt(blockPos.distSqr(Minecraft.getInstance().player.getOnPos()))) / 500f);
                            Minecraft.getInstance().player.playSound(SoundEvents.ITEM_PICKUP, soundVolume, soundPitch);
                        }
                    }

                    Vec3 screenPos = RenderUtil.projectPosToScreen(blockPos.getCenter());

                    if (screenPos != null && !blockPos.equals(targetDepositPos)) {

                        poseStack.pushPose();
                        poseStack.translate(screenPos.x, screenPos.y, -(depositOrder.getOrDefault(blockPos, 1) + 1) * 2);
                        guiGraphics.blit(GUI_TEXTURE, -19, -17, 38, 34, 0, 0, 38, 34, 38, 34);
                        ItemStack oreStack = deposit.oreItem().getDefaultInstance();

                        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(oreStack, null, null, 0);
                        TextureAtlasSprite sprite = model.getParticleIcon(ModelData.EMPTY);

                        poseStack.translate(0, 0, 1);

                        guiGraphics.blit(-8, -8, 0, 16, 16, sprite);
                        poseStack.popPose();

                    }

                }


            }
        }

        public void renderTarget(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
            if (targetDepositPos != null && revealedDeposits.contains(targetDepositPos)) {

                PoseStack poseStack = guiGraphics.pose();

                Vec3 screenPos = RenderUtil.projectPosToScreen(targetDepositPos.getCenter());
                if (screenPos != null) {
                    poseStack.pushPose();
                    poseStack.translate(screenPos.x, screenPos.y, 0);

                    guiGraphics.blit(GUI_TEXTURE_ACTIVE, -19, -17, 38, 34, 0, 0, 38, 34, 38, 34);

                    poseStack.translate(0.5, 8, 10);
                    double distanceToDeposit = Minecraft.getInstance().player.position().distanceTo(targetDepositPos.getCenter());
                    distanceWidget.render(0, 0, guiGraphics, deltaTracker.getGameTimeDeltaPartialTick(false), distanceToDeposit);

                    poseStack.popPose();
                }

            }
        }

        public void renderTimer(GuiGraphics guiGraphics, DeltaTracker deltaTracker, int index) {
            PoseStack poseStack = guiGraphics.pose();

            poseStack.pushPose();
            poseStack.translate((float) guiGraphics.guiWidth() / 2, guiGraphics.guiHeight() - 42 - 13 * (index + 1), 0);
            guiGraphics.blit(GUI_TEXTURE_TIMER, -20, 0, 40, 13, 0, 0, 40, 13, 40, 13);
            poseStack.translate(0.5, 0, 10);

            timerWidget.render(0, 4, guiGraphics, deltaTracker.getGameTimeDeltaPartialTick(false), (float) lifespan / 20f - ((float) (lifespan - ticks) / 20f));

            poseStack.popPose();
        }

        public boolean tick() {
            revealedDistance += ticks / 38;
            ticks--;
            return ticks <= 0;
        }

    }
}
