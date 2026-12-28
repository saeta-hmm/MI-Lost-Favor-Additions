package dev.saeta.milf.client.blocks.crafting_platform;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformBlockEntity;
import dev.saeta.milf.blocks.crafting_platform.CraftingPlatformScreen;
import dev.saeta.milf.client.rendering.AlphaMultiBufferSource;
import dev.saeta.milf.registries.MILFBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class CraftingPlatform {

    private static boolean isRenderingArms = false;

    private final static int MAX_USE_TICKS = 10;
    private static int useTicks = 0;
    private static int prevUseTicks = 0;

    private static float preparePlaceAnimationProgress = 0;
    private static float prevPlacePrepareAnimationProgress = 0;

    private static float prepareTakeAnimationProgress = 0;
    private static float prevTakePrepareAnimationProgress = 0;

    private static boolean isPrepareAnimation = false;
    public static Vec3i currentlySelectedGridPos = null;

    private static ItemStack lastCarriedStack = null;

    private static float currentYawOffset = 0;
    private static float currentPitchOffset = 0;
    private static float zoomProgress = 0;

    private static float lastItemRotation = 0;

    private final static HashSet<ResourceLocation> LAYERS = new HashSet<>(List.of(new ResourceLocation[]{
            VanillaGuiLayers.HOTBAR, VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.CROSSHAIR
    }));

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        prevUseTicks = useTicks;
        prevPlacePrepareAnimationProgress = preparePlaceAnimationProgress;
        prevTakePrepareAnimationProgress = prepareTakeAnimationProgress;
        if (useTicks != 0) {
            useTicks--;
        }


        if (isPrepareAnimation) {
            preparePlaceAnimationProgress = Mth.approach(preparePlaceAnimationProgress, 1, 0.09f);
        } else {
            preparePlaceAnimationProgress = Mth.approach(preparePlaceAnimationProgress, 0, -0.09f);
            if (prevPlacePrepareAnimationProgress == 0) {
                lastCarriedStack = null;
            }
        }

        if (currentlySelectedGridPos != null) {
            prepareTakeAnimationProgress = Mth.approach(prepareTakeAnimationProgress, 1, 0.14f);
        } else {
            if (useTicks == 0) {
                prepareTakeAnimationProgress = Mth.approach(prepareTakeAnimationProgress, 0, -0.14f);

            }
        }

    }

    @SubscribeEvent
    public static void onComputeCameraAngle(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player != null && minecraft.screen instanceof CraftingPlatformScreen) {

            double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
            double mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();

            float screenWidth = minecraft.getWindow().getGuiScaledWidth();
            float screenHeight = minecraft.getWindow().getGuiScaledHeight();
            float normX = (float) ((mouseX / screenWidth) - 0.5) * 2f;
            float normY = (float) ((mouseY / screenHeight) - 0.5) * 2f;

            float targetYaw = normX * 16;
            float targetPitch = normY * 10;

            float yawFactor = Mth.clamp(Math.abs(targetYaw - currentYawOffset) * 0.001f + 0.012f, 0.01f, 0.5f);
            currentYawOffset = Mth.lerp(yawFactor, currentYawOffset, targetYaw);

            float pitchFactor = Mth.clamp(Math.abs(targetPitch - currentPitchOffset) * 0.00009f + 0.0008f, 0.01f, 0.1f);
            currentPitchOffset = Mth.lerp(pitchFactor, currentPitchOffset, targetPitch);

        } else {
            currentYawOffset = Mth.lerp(0.01f, currentYawOffset, 0);
            currentPitchOffset = Mth.lerp(0.01f, currentPitchOffset, 0);
        }

        event.setYaw(event.getYaw() + currentYawOffset);
        event.setPitch(event.getPitch() + currentPitchOffset);

    }

    @SubscribeEvent
    public static void onComputePov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null) {
            return;
        }
        float deltaTicks = minecraft.getTimer().getRealtimeDeltaTicks();
        float target = (minecraft.screen instanceof CraftingPlatformScreen) ? 1 : 0;

        if (zoomProgress < target) {
            zoomProgress = Math.min(target, zoomProgress + deltaTicks * 0.02f);
        } else if (zoomProgress > target) {
            zoomProgress = Math.max(target, zoomProgress - deltaTicks * 0.2f);
        }

        if (zoomProgress > 0) {

            float eased = RenderUtil.EasingFunctions.easeInOutQuad(zoomProgress);
            double newFov = Math.max(10, event.getFOV() - (5 * eased));
            event.setFOV(newFov);
        }

    }

    @SubscribeEvent
    public static void onRenderHud(RenderGuiLayerEvent.Pre event) {
        if (LAYERS.contains(event.getName())) {

            if (Minecraft.getInstance().screen instanceof CraftingPlatformScreen) {
                event.setCanceled(true);

            }

        }
    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {

        if (Minecraft.getInstance().screen instanceof CraftingPlatformScreen) {
            event.setCanceled(true);

        }

    }

    @SubscribeEvent
    public static void handleClick(InputEvent.MouseButton.Pre event) {


        if (event.getButton() == InputConstants.MOUSE_BUTTON_LEFT && event.getAction() == InputConstants.PRESS) {

            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.screen instanceof CraftingPlatformScreen craftingPlatformScreen) {

                BlockHitResult blockHitResult = getCurrentHitResult();

                if (blockHitResult.getType() != BlockHitResult.Type.BLOCK) {
                    return;
                }

                if (!minecraft.level.getBlockState(blockHitResult.getBlockPos()).is(MILFBlocks.CRAFTING_PLATFORM)) {
                    return;
                }

                if (!(Objects.equals(minecraft.level.getBlockEntity(blockHitResult.getBlockPos()), craftingPlatformScreen.getMenu().getBlockEntity())))
                    return;

                useTicks = MAX_USE_TICKS;

            }


        }

    }

    public static float getLastItemRotation() {
        return lastItemRotation;
    }

    public static BlockHitResult getCurrentHitResult() {


        Minecraft minecraft = Minecraft.getInstance();

        if (!(minecraft.screen instanceof CraftingPlatformScreen craftingPlatformScreen)) return null;

        double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        double mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();

        Vec3 worldPos = RenderUtil.projectScreenToWorld(new Vec3(mouseX, mouseY, 0));
        Vec3 cameraPos = minecraft.gameRenderer.getMainCamera().getPosition();

        BlockHitResult blockHitResult = minecraft.level.clip(
                new ClipContext(
                        cameraPos,
                        cameraPos.add(worldPos.scale(3f)),
                        ClipContext.Block.OUTLINE,
                        ClipContext.Fluid.NONE,
                        minecraft.player
                )
        );

        return blockHitResult;
    }

    public static Vec3 getTargetPlatformPos(BlockHitResult blockHitResult) {
        BlockPos blockPos = blockHitResult.getBlockPos();

        Vec3i gridPos = getPlaceGridPos(blockHitResult, blockPos);

        return getTargetPlatformPos(gridPos, blockPos);
    }

    public static Vec3 getTargetPlatformPos(Vec3i gridPos, BlockPos blockPos) {

        double snappedX = blockPos.getX() + (gridPos.getX() + 0.5) / 3f;
        double snappedY = blockPos.getY() + (gridPos.getY() + 0.5) / 3f;
        double snappedZ = blockPos.getZ() + (gridPos.getZ() + 0.5) / 3f;

        return new Vec3(snappedX, snappedY, snappedZ);
    }

    public static Vec3i getPlaceGridPos(BlockHitResult blockHitResult, BlockPos blockPos) {

        Vec3 hitLocation = blockHitResult.getLocation();

        Direction direction = blockHitResult.getDirection();

        hitLocation = hitLocation.add(
                direction.getStepX() * 0.001f,
                direction.getStepY() * 0.001f,
                direction.getStepZ() * 0.001f
        );


        double relativeX = hitLocation.x - blockPos.getX();
        double relativeY = hitLocation.y - blockPos.getY() - (3f / 16f);
        double relativeZ = hitLocation.z - blockPos.getZ();

        int gridX = Mth.clamp(Mth.floor(relativeX * 3), 0, 2);
        int gridY = Mth.clamp(Mth.floor(relativeY * 3), 0, 2);
        int gridZ = Mth.clamp(Mth.floor(relativeZ * 3), 0, 2);

        return new Vec3i(gridX, gridY, gridZ);
    }

    public static Vec3i getTakeGridPos(BlockHitResult blockHitResult, BlockPos blockPos) {

        Vec3 hitLocation = blockHitResult.getLocation();

        Direction direction = blockHitResult.getDirection();

        hitLocation = hitLocation.add(
                direction.getStepX() * -0.01f,
                direction.getStepY() * -0.01f,
                direction.getStepZ() * -0.01f
        );


        double relativeX = hitLocation.x - blockPos.getX();
        double relativeY = hitLocation.y - blockPos.getY() - (3f / 16f);
        double relativeZ = hitLocation.z - blockPos.getZ();

        int gridX = Mth.clamp(Mth.floor(relativeX * 3), 0, 2);
        int gridY = Mth.clamp(Mth.floor(relativeY * 3), 0, 2);
        int gridZ = Mth.clamp(Mth.floor(relativeZ * 3), 0, 2);

        return new Vec3i(gridX, gridY, gridZ);
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.screen instanceof CraftingPlatformScreen craftingPlatformScreen)) {
            return;
        }

        craftingPlatformScreen.getMenu().getBlockEntity().setInterpolatedClientUseProgress(
                Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(false), (float) prevUseTicks / MAX_USE_TICKS, (float) useTicks / MAX_USE_TICKS)
        );
        BlockHitResult blockHitResult = getCurrentHitResult();

        if (blockHitResult.getType() != BlockHitResult.Type.BLOCK) {
            currentlySelectedGridPos = null;
            craftingPlatformScreen.getMenu().getBlockEntity().setClientSelectedGridPos(null);
            return;
        }

        if (!minecraft.level.getBlockState(blockHitResult.getBlockPos()).is(MILFBlocks.CRAFTING_PLATFORM)) {
            currentlySelectedGridPos = null;
            craftingPlatformScreen.getMenu().getBlockEntity().setClientSelectedGridPos(null);
            return;
        }

        if (!(minecraft.level.getBlockEntity(blockHitResult.getBlockPos()) instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity)) {
            return;
        }

        if (!craftingPlatformBlockEntity.equals(craftingPlatformScreen.getMenu().getBlockEntity())) return;
        ItemStack carriedItem = craftingPlatformScreen.getCarriedStack();

        if (carriedItem.isEmpty()) {
            Vec3i gridPos = getTakeGridPos(blockHitResult, blockHitResult.getBlockPos());
            if (craftingPlatformBlockEntity.checkGridPos(gridPos)) {
                craftingPlatformBlockEntity.setClientSelectedGridPos(gridPos);
                currentlySelectedGridPos = gridPos;
            } else {
                craftingPlatformBlockEntity.setClientSelectedGridPos(null);
                currentlySelectedGridPos = null;
            }

            return;
        }


        PoseStack poseStack = event.getPoseStack();

        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();


        Vec3i gridPos = getPlaceGridPos(blockHitResult, blockHitResult.getBlockPos());

        if (!craftingPlatformBlockEntity.checkGridPos(gridPos)) {
            currentlySelectedGridPos = null;
            craftingPlatformBlockEntity.setClientSelectedGridPos(null);
            poseStack.pushPose();

            Vec3 cameraPos = minecraft.gameRenderer.getMainCamera().getPosition();

            Vec3 targetPlatformPos = getTargetPlatformPos(gridPos, blockHitResult.getBlockPos());

            poseStack.translate(
                    targetPlatformPos.x - cameraPos.x,
                    targetPlatformPos.y - cameraPos.y + 3 / 16f,
                    targetPlatformPos.z - cameraPos.z
            );

            float yaw = (float) Math.atan2(-(targetPlatformPos.x - cameraPos.x), -(targetPlatformPos.z - cameraPos.z));
            if (!minecraft.getItemRenderer().getModel(carriedItem, minecraft.level, minecraft.player, 0).isGui3d()) {
                lastItemRotation = yaw;
            } else {
                lastItemRotation = (float) (Math.round(yaw / Mth.HALF_PI) * Mth.HALF_PI + Math.PI);
            }

            poseStack.mulPose(Axis.YP.rotation(lastItemRotation));


            poseStack.scale(0.32f, 0.32f, 0.32f);


            minecraft.getItemRenderer().renderStatic(
                    carriedItem,
                    ItemDisplayContext.NONE,
                    LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(targetPlatformPos)),
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    renderType -> new AlphaMultiBufferSource(bufferSource, 0.35f).getBuffer(renderType),
                    minecraft.level,
                    0
            );


            poseStack.popPose();

        }


    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {

        if (isRenderingArms) return;

        if (Minecraft.getInstance().screen instanceof CraftingPlatformScreen craftingPlatformScreen) {

            event.setCanceled(true);

            ItemStack carriedItem = craftingPlatformScreen.getCarriedStack();

            Minecraft minecraft = Minecraft.getInstance();
            double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
            double mouseY = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
            if (event.getHand() == InteractionHand.MAIN_HAND) {
                if ((!carriedItem.isEmpty() && mouseY < craftingPlatformScreen.height - 46)) {

                    isRenderingArms = true;
                    isPrepareAnimation = true;
                    lastCarriedStack = carriedItem;

                    try {
                        renderPlaceHands(
                                ItemStack.EMPTY,
                                event.getPoseStack(),
                                event.getMultiBufferSource(),
                                event.getPackedLight(),
                                mouseX,
                                mouseY
                        );
                    } finally {
                        isRenderingArms = false;
                    }

                } else {
                    isPrepareAnimation = false;
                    if (preparePlaceAnimationProgress > 0) {
                        isRenderingArms = true;

                        try {
                            renderPlaceHands(
                                    ItemStack.EMPTY,
                                    event.getPoseStack(),
                                    event.getMultiBufferSource(),
                                    event.getPackedLight(),
                                    mouseX,
                                    mouseY
                            );
                        } finally {
                            isRenderingArms = false;
                        }
                    } else if (currentlySelectedGridPos != null || prepareTakeAnimationProgress != 0) {
                        isRenderingArms = true;

                        try {
                            renderTakeHands(
                                    ItemStack.EMPTY,
                                    event.getPoseStack(),
                                    event.getMultiBufferSource(),
                                    event.getPackedLight(),
                                    mouseX,
                                    mouseY
                            );
                        } finally {
                            isRenderingArms = false;
                        }
                    }
                }
            }


        }

    }

    private static void renderPlaceHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            double mouseX,
            double mouseY
    ) {


        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) return;

        if (!(Minecraft.getInstance().screen instanceof CraftingPlatformScreen craftingPlatformScreen)) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        ItemStack stackToRender = stack.copy();


        ItemStack carriedItem = craftingPlatformScreen.getCarriedStack();

        float screenWidth = minecraft.getWindow().getGuiScaledWidth();
        float screenHeight = minecraft.getWindow().getGuiScaledHeight();
        float normX = (float) ((mouseX / screenWidth) - 0.5) * 2f;
        float normY = (float) ((mouseY / screenHeight) - 0.5) * 2f;

        if (!carriedItem.isEmpty()) {
            stackToRender = carriedItem.copy();

            poseStack.mulPose(Axis.YP.rotationDegrees(-normX * 24));
            poseStack.mulPose(Axis.XP.rotationDegrees(-normY * 14));
        } else if (lastCarriedStack != null) {
            stackToRender = lastCarriedStack;

            poseStack.mulPose(Axis.YP.rotationDegrees(-normX * 24));
            poseStack.mulPose(Axis.XP.rotationDegrees(-normY * 14));
        }

        poseStack.pushPose();

        float useProgress = (float) useTicks / MAX_USE_TICKS;
        float prevUseProgress = (float) prevUseTicks / MAX_USE_TICKS;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevPlacePrepareAnimationProgress, preparePlaceAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);

        poseStack.translate(0.19 - 0.2 * easedPrepareAnimationProgress, -1.21 + 0.3 * easedPrepareAnimationProgress, -0.28);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-180));

        poseStack.mulPose(Axis.XP.rotationDegrees(-130 * easedPrepareAnimationProgress));


        poseStack.pushPose();

        if (easedUseProgress < 0.5) {

        } else {
            poseStack.translate(0, (easedUseProgress - 0.5) * 2 * 0.13, (easedUseProgress - 0.5) * 2 * 0.09);
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (15 * (easedUseProgress - 0.5) * 2)));
        }

        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(-8 * easedPrepareAnimationProgress));
        if (!carriedItem.isEmpty()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(5 * normX));
        }
        if (easedUseProgress > 0.6) {
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress - 0.5) * 2)));
        }

        PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();

        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.rightArm,
                model.rightSleeve
        );

        poseStack.popPose();

        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(8 * easedPrepareAnimationProgress));
        if (!carriedItem.isEmpty()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(5 * normX));
        }
        if (easedUseProgress > 0.6) {
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (5 * (easedUseProgress - 0.5) * 2)));
        }

        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.leftArm,
                model.leftSleeve
        );

        poseStack.popPose();

        poseStack.scale(1 - easedUseProgress / 11, 1 - easedUseProgress / 11, 1 - easedUseProgress / 11);
        poseStack.translate(0, 0.12 * easedUseProgress, 0);


        poseStack.translate(0.0, 0.6, -0.20);


        poseStack.scale(0.9f, 0.9f, 0.9f);

        poseStack.mulPose(Axis.XP.rotationDegrees(-55));

        if (!carriedItem.isEmpty()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(10 * normX));
            poseStack.mulPose(Axis.XP.rotationDegrees(13 * normY));

        }

        itemRenderer.renderStatic(
                stackToRender,
                ItemDisplayContext.GROUND,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                multiBufferSource,
                player.level(),
                0
        );

        poseStack.popPose();


        poseStack.popPose();

    }

    private static void renderTakeHands(
            ItemStack stack,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            double mouseX,
            double mouseY
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) return;

        if (!(Minecraft.getInstance().screen instanceof CraftingPlatformScreen craftingPlatformScreen)) return;

        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();


        if (!(dispatcher.getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;

        float screenWidth = minecraft.getWindow().getGuiScaledWidth();
        float screenHeight = minecraft.getWindow().getGuiScaledHeight();
        float normX = (float) ((mouseX / screenWidth) - 0.5) * 2f;
        float normY = (float) ((mouseY / screenHeight) - 0.5) * 2f;

        poseStack.pushPose();

        float useProgress = (float) useTicks / MAX_USE_TICKS;
        float prevUseProgress = (float) prevUseTicks / MAX_USE_TICKS;

        float interpolatedUseProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevUseProgress, useProgress);
        float easedUseProgress = RenderUtil.EasingFunctions.easeInOutExpo(interpolatedUseProgress);

        float interpolatedPrepareAnimationProgress = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(true), prevTakePrepareAnimationProgress, prepareTakeAnimationProgress);
        float easedPrepareAnimationProgress = RenderUtil.EasingFunctions.easeInQuadOutExpo(interpolatedPrepareAnimationProgress);

        poseStack.translate(0.19 - 0.2 * easedPrepareAnimationProgress, -1.21 + 0.3 * easedPrepareAnimationProgress, -0.28);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-180));

        poseStack.mulPose(Axis.XP.rotationDegrees(-130 * easedPrepareAnimationProgress));


        poseStack.pushPose();

        if (easedUseProgress < 0.5) {

        } else {
            poseStack.translate(0, (easedUseProgress - 0.5) * 2 * 0.13, (easedUseProgress - 0.5) * 2 * 0.09);
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (15 * (easedUseProgress - 0.5) * 2)));
        }

        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(-8 * easedPrepareAnimationProgress));

        poseStack.mulPose(Axis.ZP.rotationDegrees(40 * normX));
        poseStack.mulPose(Axis.XP.rotationDegrees(25 * normY));
        if (easedUseProgress > 0.6) {
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (-5 * (easedUseProgress - 0.5) * 2)));
        }

        PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();

        RenderUtil.renderHand(
                playerRenderer,
                poseStack,
                multiBufferSource,
                packedLight,
                player,
                model.rightArm,
                model.rightSleeve
        );

        poseStack.popPose();


        poseStack.popPose();


        poseStack.popPose();
    }
}
