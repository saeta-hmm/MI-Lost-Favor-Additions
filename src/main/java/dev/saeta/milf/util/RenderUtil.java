package dev.saeta.milf.util;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class RenderUtil {

    public static float getInterpolatedProgress(int maxTicks){
        Minecraft minecraft = Minecraft.getInstance();
        if(minecraft.level == null) return 0;
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        long gameTime = minecraft.level.getGameTime();

        long currentTick = (gameTime) % maxTicks;
        long nextTick = (gameTime + 1) % maxTicks;

        if(nextTick == 0 &&  currentTick == maxTicks - 1){
            nextTick = maxTicks;
        }

        return Mth.lerp(partialTick, currentTick, nextTick) / maxTicks;

    }

    public static float mapProgressTo010(float progress){
        return 1 - Math.abs(1 - progress * 2);
    }

    public static float expandProgressToNegativeValues(float progress){
        return -1f + progress * 2f;
    }

    public static float mirrorProgressToNegativeValues(float interpolatedProgress, float progress){
        if(interpolatedProgress < 0.5f){
            return -mapProgressTo010(progress);
        } else {
            return mapProgressTo010(progress);
        }
    }

    public static float lerpClient(float prev, float current){
        return Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), prev, current);
    }

    public static int modifyAlpha(int color, float alphaPercent) {
        int a = (int) (((color >> 24) & 0xFF) * alphaPercent);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    //from ItemInHandRenderer
    public static void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm hand, float swingProgress) {
        int i = hand == HumanoidArm.RIGHT ? 1 : -1;
        float f = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees((float)i * (45.0F + f * -20.0F)));
        float f1 = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        poseStack.mulPose(Axis.ZP.rotationDegrees((float)i * f1 * -20.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(f1 * -80.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees((float)i * -45.0F));
    }

    //from ItemInHandRenderer
    public static void applyItemArmTransform(PoseStack poseStack, HumanoidArm hand, float equippedProg) {
        int i = hand == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate((float)i * 0.56F, -0.52F, -0.72F);
    }

    //from ItemInHandRenderer
    public static void applyEmptyArmTransforms(PoseStack poseStack, HumanoidArm side, float equippedProgress, float swingProgress) {
        boolean flag = side != HumanoidArm.LEFT;
        float f = flag ? 1.0F : -1.0F;
        float f1 = Mth.sqrt(swingProgress);
        float f2 = -0.3F * Mth.sin(f1 * (float) Math.PI);
        float f3 = 0.4F * Mth.sin(f1 * (float) (Math.PI * 2));
        float f4 = -0.4F * Mth.sin(swingProgress * (float) Math.PI);
        poseStack.translate(f * (f2 + 0.64000005F), f3 + -0.6F + equippedProgress * -0.6F, f4 + -0.71999997F);
        poseStack.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        float f5 = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
        float f6 = Mth.sin(f1 * (float) Math.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees(f * f6 * 70.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * f5 * -20.0F));
        poseStack.translate(f * -1.0F, 3.6F, 3.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(200.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        poseStack.translate(f * 5.6F, 0.0F, 0.0F);
    }

    public static void renderGuiStack(
            GuiGraphics guiGraphics,
            ItemStack stackToRender,
            PoseStack poseStack,
            MultiBufferSource bufferSource
    ){
        poseStack.pushPose();
        poseStack.translate(0, 31, 150);
        poseStack.scale(16, -16, 16);

        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(
                stackToRender, Minecraft.getInstance().level, Minecraft.getInstance().player, 109
        );

        if (!model.usesBlockLight()) {
            Lighting.setupForFlatItems();
        }

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stackToRender,
                ItemDisplayContext.GUI,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                bufferSource,
                Minecraft.getInstance().level,
                0
        );

        guiGraphics.flush();

        poseStack.popPose();
    }

    public static void renderCuboidFromBlockItemStack(
            VertexConsumer consumer,
            PoseStack poseStack,
            ItemStack itemStack,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float minY, float maxY,
            float minZ, float maxZ,
            int packedLight, int packedOverlay
    ) {

        BakedModel itemModel = Minecraft.getInstance().getItemRenderer().getModel(itemStack, null, null, 0);

        TextureAtlasSprite sprite = itemModel.getParticleIcon(ModelData.EMPTY);


        renderCuboidWithSprite(
                consumer,
                poseStack,
                sprite,
                snapTextureToGrid,
                minX,maxX,
                minY,maxY,
                minZ, maxZ,
                packedLight, packedOverlay

        );
    }

    public static void renderCuboidWithSprite(
            VertexConsumer consumer,
            PoseStack poseStack,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float minY, float maxY,
            float minZ, float maxZ,
            int packedLight, int packedOverlay
    ) {
        Matrix4f matrix = poseStack.last().pose();

        renderDownFaceWithSprite(consumer, matrix, sprite, snapTextureToGrid, minX, maxX, minY, minZ, maxZ, packedLight, packedOverlay);
        renderUpFaceWithSprite(consumer, matrix, sprite, snapTextureToGrid, minX, maxX, maxY, minZ, maxZ, packedLight, packedOverlay);
        renderNorthFaceWithSprite(consumer, matrix, sprite, snapTextureToGrid, minX, maxX, minY, maxY, minZ, packedLight, packedOverlay);
        renderSouthFaceWithSprite(consumer, matrix, sprite, snapTextureToGrid, minX, maxX, minY, maxY, maxZ, packedLight, packedOverlay);
        renderWestFaceWithSprite(consumer, matrix, sprite, snapTextureToGrid, minY, maxY, minZ, maxZ, minX, packedLight, packedOverlay);
        renderEastFaceWithSprite(consumer, matrix, sprite, snapTextureToGrid, minY, maxY, minZ, maxZ, maxX, packedLight, packedOverlay);
    }

    private static final int UP_COLOR = 0xFFFFFFFF;
    private static final int DOWN_COLOR = 0xFF808080;
    private static final int NS_COLOR = 0xFFCCCCCC;
    private static final int WE_COLOR = 0xFF999999;

    public static void renderUpFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float maxY,
            float minZ, float maxZ,
            int packedLight, int packedOverlay
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u0 = sprite.getU(minX);
            u1 = sprite.getU(maxX);
            v0 = sprite.getV(minZ);
            v1 = sprite.getV(maxZ);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, minX, maxY, minZ).setColor(UP_COLOR).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        consumer.addVertex(matrix, minX, maxY, maxZ).setColor(UP_COLOR).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        consumer.addVertex(matrix, maxX, maxY, maxZ).setColor(UP_COLOR).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        consumer.addVertex(matrix, maxX, maxY, minZ).setColor(UP_COLOR).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);

    }

    public static void renderUpFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float maxY,
            float minZ, float maxZ,
            int packedLight, int packedOverlay,
            int color
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u0 = sprite.getU(minX);
            u1 = sprite.getU(maxX);
            v0 = sprite.getV(minZ);
            v1 = sprite.getV(maxZ);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, minX, maxY, minZ).setColor(color).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        consumer.addVertex(matrix, minX, maxY, maxZ).setColor(color).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        consumer.addVertex(matrix, maxX, maxY, maxZ).setColor(color).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);
        consumer.addVertex(matrix, maxX, maxY, minZ).setColor(color).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 1, 0);

    }

    private static void renderDownFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float minY,
            float minZ, float maxZ,
            int packedLight, int packedOverlay
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u0 = sprite.getU(minX);
            u1 = sprite.getU(maxX);
            v0 = sprite.getV(minZ);
            v1 = sprite.getV(maxZ);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, minX, minY, maxZ).setColor(DOWN_COLOR).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, -1, 0);
        consumer.addVertex(matrix, minX, minY, minZ).setColor(DOWN_COLOR).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, -1, 0);
        consumer.addVertex(matrix, maxX, minY, minZ).setColor(DOWN_COLOR).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, -1, 0);
        consumer.addVertex(matrix, maxX, minY, maxZ).setColor(DOWN_COLOR).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, -1, 0);

    }

    private static void renderNorthFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float minY, float maxY,
            float minZ,
            int packedLight, int packedOverlay
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u1 = sprite.getU(1 - minX);
            u0 = sprite.getU(1 - maxX);
            v0 = sprite.getV(1 - maxY);
            v1 = sprite.getV(1 - minY);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, minX, maxY, minZ).setColor(NS_COLOR).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, -1);
        consumer.addVertex(matrix, maxX, maxY, minZ).setColor(NS_COLOR).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, -1);
        consumer.addVertex(matrix, maxX, minY, minZ).setColor(NS_COLOR).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, -1);
        consumer.addVertex(matrix, minX, minY, minZ).setColor(NS_COLOR).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, -1);

    }

    private static void renderSouthFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minX, float maxX,
            float minY, float maxY,
            float maxZ,
            int packedLight, int packedOverlay
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u0 = sprite.getU(minX);
            u1 = sprite.getU(maxX);
            v0 = sprite.getV(1 - maxY);
            v1 = sprite.getV(1 - minY);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, minX, minY, maxZ).setColor(NS_COLOR).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, 1);
        consumer.addVertex(matrix, maxX, minY, maxZ).setColor(NS_COLOR).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, 1);
        consumer.addVertex(matrix, maxX, maxY, maxZ).setColor(NS_COLOR).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, 1);
        consumer.addVertex(matrix, minX, maxY, maxZ).setColor(NS_COLOR).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0, 0, 1);

    }

    private static void renderWestFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minY, float maxY,
            float minZ, float maxZ,
            float minX,
            int packedLight, int packedOverlay
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u0 = sprite.getU(maxZ);
            u1 = sprite.getU(minZ);
            v0 = sprite.getV(1 - maxY);
            v1 = sprite.getV(1 - minY);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, minX, maxY, maxZ).setColor(WE_COLOR).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(-1, 0, 0);
        consumer.addVertex(matrix, minX, maxY, minZ).setColor(WE_COLOR).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(-1, 0, 0);
        consumer.addVertex(matrix, minX, minY, minZ).setColor(WE_COLOR).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(-1, 0, 0);
        consumer.addVertex(matrix, minX, minY, maxZ).setColor(WE_COLOR).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(-1, 0, 0);

    }

    private static void renderEastFaceWithSprite(
            VertexConsumer consumer,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            boolean snapTextureToGrid,
            float minY, float maxY,
            float minZ, float maxZ,
            float maxX,
            int packedLight, int packedOverlay
    ) {

        float u0, u1, v0, v1;

        if (snapTextureToGrid) {
            u0 = sprite.getU(1 - maxZ);
            u1 = sprite.getU(1 - minZ);
            v0 = sprite.getV(1 - maxY);
            v1 = sprite.getV(1 - minY);
        } else {
            u0 = sprite.getU0();
            u1 = sprite.getU1();
            v0 = sprite.getV0();
            v1 = sprite.getV1();
        }

        consumer.addVertex(matrix, maxX, minY, maxZ).setColor(WE_COLOR).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(1, 0, 0);
        consumer.addVertex(matrix, maxX, minY, minZ).setColor(WE_COLOR).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(1, 0, 0);
        consumer.addVertex(matrix, maxX, maxY, minZ).setColor(WE_COLOR).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(1, 0, 0);
        consumer.addVertex(matrix, maxX, maxY, maxZ).setColor(WE_COLOR).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(1, 0, 0);

    }

    public static Vec3 projectPosToScreen(Vec3 pos){

        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer gameRenderer = minecraft.gameRenderer;
        Window window = minecraft.getWindow();
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(true);
        Camera camera = gameRenderer.getMainCamera();
        PoseStack poseStack = new PoseStack();

        gameRenderer.bobHurt(poseStack, partialTick);
        if(minecraft.options.bobView().get()) {
            gameRenderer.bobView(poseStack, partialTick);
        }

        Matrix4f modelViewMatrix = poseStack.last().pose();

        modelViewMatrix.rotate(camera.rotation().conjugate(new Quaternionf()));
        modelViewMatrix.translate(
                (float) -camera.getPosition().x,
                (float) -camera.getPosition().y,
                (float) -camera.getPosition().z
        );

        Matrix4f projectionMatrix = gameRenderer.getProjectionMatrix(
                gameRenderer.getFov(camera, partialTick, true)
        );

        Vector4f clip = new Vector4f((float) pos.x, (float) pos.y, (float) pos.z, 1f);

        clip.mul(modelViewMatrix);
        clip.mul(projectionMatrix);

        if (clip.w() <= 0) return null;

        float normalizedX = clip.x() / clip.w();
        float normalizedY = clip.y() / clip.w();

        double screenX = (normalizedX * 0.5 + 0.5) * window.getGuiScaledWidth();
        double screenY = (-normalizedY * 0.5 + 0.5) * window.getGuiScaledHeight();

        return new Vec3(screenX, screenY, 0);

    }

    public static Vec3 projectScreenToWorld(Vec3 screenPos){
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer gameRenderer = minecraft.gameRenderer;
        Window window = minecraft.getWindow();
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(true);
        Camera camera = gameRenderer.getMainCamera();
        PoseStack poseStack = new PoseStack();

        gameRenderer.bobHurt(poseStack, partialTick);
        if(minecraft.options.bobView().get()) {
            gameRenderer.bobView(poseStack, partialTick);
        }

        Matrix4f modelViewMatrix = poseStack.last().pose();

        modelViewMatrix.rotate(camera.rotation().conjugate(new Quaternionf()));
        modelViewMatrix.translate(
                (float) -camera.getPosition().x,
                (float) -camera.getPosition().y,
                (float) -camera.getPosition().z
        );

        Matrix4f projectionMatrix = gameRenderer.getProjectionMatrix(
                gameRenderer.getFov(camera, partialTick, true)
        );

        float ndcX = (float) ((screenPos.x / window.getGuiScaledWidth()) * 2 - 1f );
        float ndcY = (float) (1f - (screenPos.y / window.getGuiScaledHeight()) * 2 );

        Vector4f rayNdc = new Vector4f(ndcX, ndcY, (float) -1, 1f);

        Matrix4f viewProjectionMatrix = new Matrix4f(projectionMatrix).mul(modelViewMatrix);
        Matrix4f inverseViewProjection = new Matrix4f(viewProjectionMatrix).invert();

        rayNdc.mul(inverseViewProjection);

        Vector3f worldPoint = new Vector3f(
                rayNdc.x / rayNdc.w,
                rayNdc.y / rayNdc.w,
                rayNdc.z / rayNdc.w
        );

        Vec3 cameraPos = camera.getPosition();

        Vector3f direction = new Vector3f(
                worldPoint.x - (float) cameraPos.x,
                worldPoint.y - (float) cameraPos.y,
                worldPoint.z - (float) cameraPos.z
        );

        direction.normalize();

        return new Vec3(direction.x, direction.y, direction.z);
    }

    public static void fillHorizontalUIGradient(GuiGraphics guiGraphics, int x1, int y1, int x2, int y2, int color1, int color2, boolean fromLeftToRight){

        int leftColor = fromLeftToRight ? color1 : color2;
        int rightColor = fromLeftToRight ? color2 : color1;

        Matrix4f matrix = guiGraphics.pose().last().pose();
        VertexConsumer consumer = guiGraphics.bufferSource().getBuffer(RenderType.guiOverlay());

        consumer.addVertex(matrix, (float) x1, (float) y1, 0).setColor(leftColor);
        consumer.addVertex(matrix, (float) x1, (float) y2, 0).setColor(leftColor);
        consumer.addVertex(matrix, (float) x2, (float) y2, 0).setColor(rightColor);
        consumer.addVertex(matrix, (float) x2, (float) y1, 0).setColor(rightColor);
    }

    public static void renderHand(
            PlayerRenderer playerRenderer,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            AbstractClientPlayer player,
            ModelPart rendererArm,
            ModelPart rendererArmwear
    ) {
        PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();
        playerRenderer.setModelProperties(player);
        ResourceLocation resourcelocation = player.getSkin().texture();

        model.attackTime = 0;
        model.crouching = false;
        model.swimAmount = 0;

        //model.setupAnim(player, 0,0,0,0,0);
        rendererArm.xRot = 0;

        poseStack.pushPose();

        setupModelPose(poseStack, rendererArm);
        for (ModelPart.Cube modelpart : rendererArm.cubes) {
            modelpart.compile(poseStack.last(), multiBufferSource.getBuffer((RenderType.entitySolid(resourcelocation))), packedLight,OverlayTexture.NO_OVERLAY, -1 );
        }

        poseStack.popPose();

        rendererArmwear.xRot = 0;
        poseStack.pushPose();

        setupModelPose(poseStack, rendererArmwear);

        for (ModelPart.Cube modelpart : rendererArmwear.cubes) {
            modelpart.compile(poseStack.last(), multiBufferSource.getBuffer((RenderType.entityTranslucent(resourcelocation))), packedLight,OverlayTexture.NO_OVERLAY, -1 );
        }

        poseStack.popPose();

    }

    private static void setupModelPose(PoseStack poseStack, ModelPart modelPart) {
        poseStack.translate(modelPart.x / 16f, modelPart.y / 16f, modelPart.z / 16f);

        if (modelPart.xScale != 1f || modelPart.yScale != 1f || modelPart.zScale != 1f) {
            poseStack.scale(modelPart.xScale, modelPart.yScale, modelPart.zScale);
        }
    }

    public static boolean isInTheCenterOfScreen(Vec3 screenPos, float threshold){
        if(screenPos == null) return false;
        Minecraft minecraft = Minecraft.getInstance();
        float centerX = (float) minecraft.getWindow().getGuiScaledWidth() / 2;
        float centerY = (float) minecraft.getWindow().getGuiScaledHeight() / 2;
        double dx = screenPos.x - centerX;
        double dy = screenPos.y - centerY;
        return dx * dx + dy * dy <= threshold * threshold;


    }

    public static  boolean isMouseOverGlobal(double x, double y, int width, int height, int mouseX, int mouseY) {

        return mouseX >= x && mouseX < x + width && mouseY >=y && mouseY < y + height;
    }


    public static double toPolar(Vec3 point1, Vec3 point2){
        double dx = point1.x - point2.x;
        double dy = point1.y - point2.y;

        return Math.atan2(dy, dx);
    }


    public static class EasingFunctions{

        public static float easeInQuadOutExpo(float progress) {
            if (progress == 0f) {
                return 0f;
            } else if (progress == 1f) {
                return 1f;
            } else if (progress < 0.5f) {
                return (float) (Math.pow(2, 20 * (double) progress - 10) / 2);
            } else {
                return (float) ((float) 1 - Math.pow(-2 * progress + 2, 2) / 2);
            }
        }

        public static float easeInOutExpo(float progress) {
            if (progress == 0) return 0;
            if (progress == 1) return 1;
            if (progress < 0.5) {
                return (float) (Math.pow(2, 20 * progress - 10) / 2);
            } else {
                return (float) ((2 - Math.pow(2, -20 * progress + 10)) / 2);
            }
        }

        public static float easeOutExpo(float progress) {
            return progress == 1 ? 1 : (float) (1 - Math.pow(2, -10 * progress));
        }

        public static float easeInOutCirc(float progress) {
            return (float) (progress < 0.5 ? (1 - Math.sqrt(1 - Math.pow(2 * progress, 2))) / 2 : (Math.sqrt(1 - Math.pow(-2 * progress + 2, 2)) + 1) / 2);
        }

        public static float easeInBack(float progress) {
            float c1 = 1f;
            float c3 = c1 + 1;

            return (c3 * progress * progress * progress - c1 * progress * progress);
        }

        public static float easeInExpo(float progress) {
            return progress == 0 ? 0 : (float) Math.pow(2, 10 * progress - 10);
        }

        public static float easeInOutQuad(float progress) {
            return progress < 0.5 ? 2 * progress * progress : (float) (1 - Math.pow(-2 * progress + 2, 2) / 2);
        }

        public static float easeInOutSine(float progress) {
            return (float) (-(Math.cos(Math.PI * progress) - 1) / 2);
        }

        public static float easeOutExpo17(float progress) {
            return progress == 1 ? 1 : 1- (float) Math.pow(2, -17 * progress);
        }




    }

}
