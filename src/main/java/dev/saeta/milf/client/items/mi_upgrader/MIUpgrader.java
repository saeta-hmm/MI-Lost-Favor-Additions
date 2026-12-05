package dev.saeta.milf.client.items.mi_upgrader;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.client.notifications.Notification;
import dev.saeta.milf.client.notifications.NotificationManager;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipe;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipeInput;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFRecipeTypes;
import dev.saeta.milf.util.CommonUtil;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.HashSet;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class MIUpgrader {

    public final static ResourceLocation ID = MILostFavor.locate("mi_upgrader_overlay");
    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/mi_upgrader_gui.png");
    private final static ResourceLocation GUI_F_TEXTURE = MILostFavor.locate("textures/gui/mi_upgrader_gui_f.png");

    private static final HashSet<Block> upgradableBlocks = new HashSet<>();

    private final static float UPGRADABLE_SCALE = 2.5f;
    private final static int TOOLTIP_HEIGHT = 52;

    private static Block lastTargetedBlock = null;
    private static MIUpgraderRecipe currentRecipe = null;

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker){
        if(Minecraft.getInstance().player == null || !Minecraft.getInstance().player.getMainHandItem().is(MILFItems.MI_UPGRADER)) {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MIUpgrader.id);
            return;
        }
        BlockPos pos = getUpgradablePos();
        if(pos != null) {

            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(pos));

            if (screenPos == null) return;

            HighlightRenderer.setTargetBlock(new HighlightRenderer.TargetBlock(pos, 0xf8e0bb, HighlightRenderer.Sources.MIUpgrader.id ));

            BlockState blockState = Minecraft.getInstance().level.getBlockState(pos);

            if(blockState.getBlock() != lastTargetedBlock){
                lastTargetedBlock = blockState.getBlock();
                Level level = Minecraft.getInstance().level;
                var holder = level.getRecipeManager().getRecipeFor(
                        MILFRecipeTypes.MI_UPGRADER,
                        new MIUpgraderRecipeInput(new ItemStack(lastTargetedBlock.asItem())),
                        level
                );
                holder.ifPresent(miUpgraderRecipeRecipeHolder -> currentRecipe = miUpgraderRecipeRecipeHolder.value());
            }

            renderOutput(guiGraphics, deltaTracker, screenPos, blockState, pos);



        } else {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MIUpgrader.id);
        }
    }

    private static void renderOutput(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Vec3 screenPos, BlockState blockState, BlockPos blockPos) {

        ClientLevel clientLevel = Minecraft.getInstance().level;

        VoxelShape shape = blockState.getShape(clientLevel, blockPos);
        AABB aabb = shape.bounds().move(blockPos);

        double[][] corners = new double[][]{
            {aabb.minX, aabb.minY, aabb.minZ}, {aabb.maxX, aabb.minY, aabb.minZ},
            {aabb.maxX, aabb.minY, aabb.maxZ}, {aabb.minX, aabb.minY, aabb.maxZ},
            {aabb.minX, aabb.maxY, aabb.minZ}, {aabb.maxX, aabb.maxY, aabb.minZ},
            {aabb.maxX, aabb.maxY, aabb.maxZ}, {aabb.minX, aabb.maxY, aabb.maxZ}
        };

        Vec3 blockCenter = new Vec3(
                (aabb.minX + aabb.maxX) / 2,
                (aabb.minY + aabb.maxY) / 2,
                (aabb.minZ + aabb.maxZ) / 2
        );

        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        boolean anyValid = false;
        for(var corner : corners) {
            Vec3 pos = new Vec3(corner[0], corner[1], corner[2]);
            Vec3 screenCoordinates = RenderUtil.projectPosToScreen(pos);
            if(screenCoordinates != null) {
                anyValid = true;
                if(screenCoordinates.x > maxX) maxX = screenCoordinates.x;
                if(screenCoordinates.y < minY) minY = screenCoordinates.y;
            }
        }

        if(!anyValid) {
            return;
        }

        Vec3 screenBlockCenter = RenderUtil.projectPosToScreen(blockCenter);

        if(screenBlockCenter == null) return;

        double offsetX = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 65f;
        double offsetY = -TOOLTIP_HEIGHT - Minecraft.getInstance().getWindow().getGuiScaledHeight() / 12f;
        double pointerOffset = 5;

        double baseX = (maxX + offsetX);
        double baseY = (minY + offsetY);

        PoseStack pose = guiGraphics.pose();

        pose.pushPose();
        pose.translate(baseX, baseY, 0);

        pose.pushPose();
        pose.translate(0, TOOLTIP_HEIGHT, 0);

        double angle = RenderUtil.toPolar(screenBlockCenter, new Vec3(baseX, baseY+ TOOLTIP_HEIGHT, 0));

        pose.mulPose(Axis.ZP.rotation((float) (Math.PI * 1.5 + angle)));
        pose.translate(-9, pointerOffset, 0);

        guiGraphics.blit(GUI_F_TEXTURE, 0,0,18,18,0,0, 18, 18, 18, 18);
        pose.popPose();

        guiGraphics.blit(GUI_TEXTURE, 0,0,148,52,0,0, 148, 52, 148, 52);


        pose.pushPose();
        pose.translate(6, 6, 0);
        pose.scale(UPGRADABLE_SCALE, UPGRADABLE_SCALE, 1);
        ItemStack blockToUpgrade = new ItemStack(blockState.getBlock().asItem());
        guiGraphics.renderFakeItem(blockToUpgrade, 0, 0);
        pose.popPose();


        pose.pushPose();

        pose.translate(55 + 12, 6 + 12, 0);

        var upgradeMaterials = currentRecipe.upgradeMaterials();
        double yOffset = upgradeMaterials.size() > 2 ? -10 : 0;
        double xOffset = upgradeMaterials.size() % 2 == 0 ? -11 : 0;

        for (int i = 0; i < upgradeMaterials.size(); i++) {
            SizedIngredient ingredient = upgradeMaterials.get(i);

            if (i % 2 == 0 && i != 0) {
                yOffset += 20;
                xOffset = -11;
            }
            pose.pushPose();

            pose.translate(xOffset, yOffset, 0);
            var upgradeMaterial = ingredient.getItems()[0];
            guiGraphics.renderFakeItem(upgradeMaterial, 0, 0);
            guiGraphics.renderItemDecorations(Minecraft.getInstance().font, upgradeMaterial, 0, 0, String.valueOf(ingredient.count()));
            xOffset+= 20;
            pose.popPose();

        }

        pose.popPose();

        pose.pushPose();
        pose.translate(102, 6, 0);
        pose.scale(UPGRADABLE_SCALE, UPGRADABLE_SCALE, 1);
        var upgradesTo = currentRecipe.outputBlock();
        guiGraphics.renderFakeItem(upgradesTo, 0, 0);
        pose.popPose();

        pose.popPose();


    }

    private static BlockPos getUpgradablePos(){
        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.level == null || minecraft.player == null || minecraft.screen != null ) return null;

        HitResult hitResult = minecraft.hitResult;

        if(hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() != HitResult.Type.MISS){
            Level level= minecraft.level;
            BlockPos pos = blockHitResult.getBlockPos();
            Block block = level.getBlockState(pos).getBlock();

            if (upgradableBlocks.contains(block)) {
                return pos;
            }
        }

        return null;
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event){
        upgradableBlocks.clear();

        RecipeManager recipeManager = event.getRecipeManager();

        for(RecipeHolder<MIUpgraderRecipe> holder : recipeManager.getAllRecipesFor(MILFRecipeTypes.MI_UPGRADER)){

            for(ItemStack itemStack : holder.value().inputBlock().getItems()){
                if(itemStack.getItem() instanceof BlockItem blockItem){
                    upgradableBlocks.add(blockItem.getBlock());
                }
            }


        }


    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event){

        if(event.getHand() != InteractionHand.MAIN_HAND || !event.getLevel().isClientSide()) return;

        if( upgradableBlocks.contains(Minecraft.getInstance().level.getBlockState(event.getPos()).getBlock())) {

            if(currentRecipe == null || Minecraft.getInstance().player == null || !Minecraft.getInstance().player.getMainHandItem().is(MILFItems.MI_UPGRADER)) return;

            var checkResult = CommonUtil.checkAndRemoveItems(
                    Minecraft.getInstance().player,
                    currentRecipe.upgradeMaterials().stream().map(sizedIngredient -> sizedIngredient.getItems()[0]).toList(),
                    true
            );

            if(!checkResult.isEnough()){
                for(ItemStack missingItem : checkResult.missingItems()){
                    NotificationManager.push(
                            new Notification(Component.translatable("milf.mi_upgrader.missing_item", missingItem.getItem().getDescription(), missingItem.getCount()), 60)
                    );
                }
            }

        }


    }

}
