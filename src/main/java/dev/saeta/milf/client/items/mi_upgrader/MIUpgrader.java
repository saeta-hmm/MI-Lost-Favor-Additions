package dev.saeta.milf.client.items.mi_upgrader;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.highlight.HighlightRenderer;
import dev.saeta.milf.client.render_stuff.BlockActionPanel;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipe;
import dev.saeta.milf.recipes.mi_upgrader.MIUpgraderRecipeInput;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFRecipeTypes;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.HashSet;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class MIUpgrader {

    public final static ResourceLocation ID = MILostFavor.locate("mi_upgrader_overlay");

    private final static BlockActionPanel PANEL = new BlockActionPanel(
            MILostFavor.locate("textures/gui/mi_upgrader_gui.png"),
            MILostFavor.locate("textures/gui/mi_upgrader_gui_f.png")
    );

    private static final HashSet<Block> upgradableBlocks = new HashSet<>();

    private static Block lastTargetedBlock = null;
    private static MIUpgraderRecipe currentRecipe = null;

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || !minecraft.player.getMainHandItem().is(MILFItems.MI_UPGRADER)) {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MI_UPGRADER.id);
            return;
        }

        BlockPos pos = BlockActionPanel.getTargetedPos(state -> upgradableBlocks.contains(state.getBlock()));
        if (pos == null) {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MI_UPGRADER.id);
            return;
        }

        BlockState blockState = minecraft.level.getBlockState(pos);

        if (blockState.getBlock() != lastTargetedBlock) {
            lastTargetedBlock = blockState.getBlock();
            Level level = minecraft.level;

            currentRecipe = level.getRecipeManager().getRecipeFor(
                    MILFRecipeTypes.MI_UPGRADER,
                    new MIUpgraderRecipeInput(new ItemStack(lastTargetedBlock.asItem())),
                    level
            ).map(RecipeHolder::value).orElse(null);
        }

        if (currentRecipe == null) {
            HighlightRenderer.clearTargetBlock(HighlightRenderer.Sources.MI_UPGRADER.id);
            return;
        }

        HighlightRenderer.setTargetBlock(pos, 0xf8e0bb, HighlightRenderer.Sources.MI_UPGRADER.id);

        PANEL.render(guiGraphics, pos, blockState, currentRecipe.outputBlock(), graphics -> renderMaterials(graphics, currentRecipe));
    }

    private static void renderMaterials(GuiGraphics guiGraphics, MIUpgraderRecipe recipe) {
        var pose = guiGraphics.pose();
        var materials = recipe.upgradeMaterials();

        pose.pushPose();
        pose.translate(55 + 12, 6 + 12, 0);

        double yOffset = materials.size() > 2 ? -10 : 0;
        double xOffset = materials.size() % 2 == 0 ? -11 : 0;

        for (int i = 0; i < materials.size(); i++) {
            SizedIngredient ingredient = materials.get(i);

            if (i % 2 == 0 && i != 0) {
                yOffset += 20;
                xOffset = -11;
            }

            pose.pushPose();
            pose.translate(xOffset, yOffset, 0);
            ItemStack material = ingredient.getItems()[0];
            guiGraphics.renderFakeItem(material, 0, 0);
            guiGraphics.renderItemDecorations(Minecraft.getInstance().font, material, 0, 0, String.valueOf(ingredient.count()));
            xOffset += 20;
            pose.popPose();
        }

        pose.popPose();
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        upgradableBlocks.clear();
        lastTargetedBlock = null;
        currentRecipe = null;

        for (RecipeHolder<MIUpgraderRecipe> holder : event.getRecipeManager().getAllRecipesFor(MILFRecipeTypes.MI_UPGRADER)) {
            for (ItemStack itemStack : holder.value().inputBlock().getItems()) {
                if (itemStack.getItem() instanceof BlockItem blockItem) {
                    upgradableBlocks.add(blockItem.getBlock());
                }
            }
        }
    }

}
