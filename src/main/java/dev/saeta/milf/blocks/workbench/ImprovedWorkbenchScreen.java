package dev.saeta.milf.blocks.workbench;

import blusunrize.immersiveengineering.api.IEApiDataComponents;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import blusunrize.immersiveengineering.common.register.IEItems;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.render_stuff.GenericNumberTextWidget;
import dev.saeta.milf.networking.payloads.ImprovedWorkbenchCraftPayload;
import dev.saeta.milf.util.RecipeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class ImprovedWorkbenchScreen extends AbstractContainerScreen<ImprovedWorkbenchScreenHandler> {

    public static final ResourceLocation BACKGROUND = MILostFavor.locate("textures/gui/container/improved_workbench_ui.png");

    private List<RecipeHolder<BlueprintCraftingRecipe>> currentRecipes = new ArrayList<>();
    private HashMap<Integer, ArrayList<Component>> indexToTooltipMap = new HashMap<>();


    private int craftableRecipesCount = 0;
    private int currentPage = 0;

    private EditBox searchBox;
    private final GenericNumberTextWidget pageWidget = new GenericNumberTextWidget(0xFFd37c3e);

    public ImprovedWorkbenchScreen(ImprovedWorkbenchScreenHandler menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageHeight = 169;
    }

    @Override
    protected void init() {
        super.init();


        searchBox = new EditBox(font, leftPos+21, topPos+12, 50, 8, Component.literal(""));
        searchBox.setBordered(false);
        searchBox.setTextColor(0xd37c3e);
        searchBox.setHint(Component.translatable("milf.improved_workbench.ui.search"));
        searchBox.setResponder(filter -> updateRecipeOutputs());

        addRenderableWidget(searchBox);
        updateRecipeOutputs();

        menu.setListener(this::updateRecipeOutputs);

    }

    @Override
    public void removed() {
        super.removed();
        menu.setListener(()->{});
    }

    public void updateRecipeOutputs(){

        String filter = searchBox == null ? "" : searchBox.getValue().trim().toLowerCase();
        List<RecipeHolder<BlueprintCraftingRecipe>> craftableRecipes = new ArrayList<>();
        List<RecipeHolder<BlueprintCraftingRecipe>> uncraftableRecipes = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            Slot slot = menu.getSlot(i);
            if(slot.hasItem() && slot.getItem().is(IEItems.Misc.BLUEPRINT.get())) {



                List<RecipeHolder<BlueprintCraftingRecipe>> recipes = BlueprintCraftingRecipe.findRecipes(
                        Minecraft.getInstance().level, IEApiDataComponents.getBlueprintType(slot.getItem())
                );

                for(RecipeHolder<BlueprintCraftingRecipe> recipe : recipes) {

                    if (!filter.isEmpty() && !recipe.value().output.get().getHoverName().getString().toLowerCase().contains(filter)) {
                        continue;
                    }

                    boolean canCraft = hasIngredientsInInventory(recipe.value());

                    if(canCraft) {
                        craftableRecipes.add(recipe);
                    } else {
                        uncraftableRecipes.add(recipe);
                    }
                }


            }
        }

        List<RecipeHolder<BlueprintCraftingRecipe>> allRecipes = new ArrayList<>();
        allRecipes.addAll(craftableRecipes);
        allRecipes.addAll(uncraftableRecipes);

        if(currentRecipes.size() / 10 != allRecipes.size() / 10) {
            currentPage = 0;
        }

        craftableRecipesCount = craftableRecipes.size();
        currentRecipes = allRecipes;
        updateTooltips();
    }

    private boolean hasIngredientsInInventory(BlueprintCraftingRecipe recipe) {
        if (minecraft == null || minecraft.player == null) return false;
        Inventory inventory = minecraft.player.getInventory();

        List<SizedIngredient> recipeInputs = new ArrayList<>();
        for (IngredientWithSize input : recipe.inputs) {
            recipeInputs.add(new SizedIngredient(input.getBaseIngredient(), input.getCount()));
        }

        return RecipeUtil.checkIngredients(inventory, recipeInputs);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if(searchBox != null && searchBox.isFocused()) {
            if(keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchBox.setFocused(false);
                return true;
            }
            return searchBox.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }


    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if(scrollY > 0){
            return tryIncreasePage();

        } else if(scrollY < 0){
            return tryDecreasePage();

        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private boolean tryIncreasePage() {
        if(currentPage + 1 < (currentRecipes.size() / 10) + 1) {
            currentPage++;
            updateTooltips();
            return true;
        }
        return false;
    }

    private boolean tryDecreasePage() {
        if(currentPage - 1 >=0 ) {
            currentPage--;
            updateTooltips();
            return true;
        }
        return false;
    }

    private void updateTooltips(){

        int index = 0;
        int pageOffset = 0;

        HashMap<Integer, ArrayList<Component>> tooltipsMap = new HashMap<>();

        for(BlueprintCraftingRecipe recipe : currentRecipes.stream().map(RecipeHolder::value).toList()){
            if(pageOffset < currentPage*10){
                pageOffset++;
                continue;
            }

            ItemStack output = recipe.output.get();
            ArrayList<Component> tooltip = new ArrayList<>();
            tooltip.add(output.getHoverName());
            for(IngredientWithSize input : recipe.inputs) {



                ItemStack ingredientStack = input.getRandomizedExampleStack(Minecraft.getInstance().player.tickCount).copyWithCount(input.getCount());

                ChatFormatting color = checkIngredientCount(input) ? ChatFormatting.GRAY : ChatFormatting.RED;

                tooltip.add(Component.literal(ingredientStack.getCount()+"x ").append(ingredientStack.getHoverName()).withStyle(color));
            }
            tooltipsMap.put(index, tooltip);
            index++;

            if(index > 9) {
                break;
            }
        }

        indexToTooltipMap = tooltipsMap;
    }

    private  boolean checkIngredientCount(IngredientWithSize ingredient){

        int requiredCount = ingredient.getCount();

        for(ItemStack stack: Minecraft.getInstance().player.getInventory().items){

            if(!stack.isEmpty() && ingredient.testIgnoringSize(stack)){
                requiredCount-=stack.getCount();
                if(requiredCount <= 0){
                    return true;
                }
            }

        }
        return false;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateTooltips();
    }

    private void renderRecipeOutputs(GuiGraphics guiGraphics, int mouseX, int mouseY){

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(leftPos + 8, topPos + 26, 0);
        int index = 0;
        int pageOffset = 0;

        int currentlyHoveredIndex = -1;
        for(BlueprintCraftingRecipe recipe : currentRecipes.stream().map(RecipeHolder::value).toList()){
            if(pageOffset < currentPage*10){
                pageOffset++;
                continue;
            }

            ItemStack output = recipe.output.get();
            int currentItemX = 18*(index % 5);
            int currentItemY = 18*(index/5);

            boolean isMouseOver = isHovering(currentItemX+ 8, currentItemY+ 26, 18, 18, mouseX,  mouseY);

            guiGraphics.renderItem(output, currentItemX, currentItemY);
            if(index + pageOffset >= craftableRecipesCount) {
                if(isMouseOver) {
                    guiGraphics.fill(RenderType.guiGhostRecipeOverlay(),  currentItemX,  currentItemY,   currentItemX + 18, currentItemY + 18, 0xbb412320);
                } else {
                    guiGraphics.fill(RenderType.guiGhostRecipeOverlay(),  currentItemX,  currentItemY,   currentItemX + 18, currentItemY + 18, 0xbb333333);
                }
            } else {
                if(isMouseOver) {
                    guiGraphics.fill(RenderType.guiGhostRecipeOverlay(),  currentItemX,  currentItemY,   currentItemX + 18, currentItemY + 18, 0x99d37c3e);
                }
                guiGraphics.renderItemDecorations(Minecraft.getInstance().font,  output, currentItemX, currentItemY, String.valueOf(output.getCount()));
            }

            if(isMouseOver) {
                currentlyHoveredIndex = index;

            }

            index++;

            if(index > 9) {
                break;
            }
        }
        poseStack.popPose();

        if(currentlyHoveredIndex != -1 && Minecraft.getInstance().player != null && indexToTooltipMap.containsKey(currentlyHoveredIndex)) {
            guiGraphics.renderTooltip(font, indexToTooltipMap.get(currentlyHoveredIndex), Optional.empty(),  mouseX, mouseY);
        }
    }

    private int getCurrentRecipeIndex(double mouseX, double mouseY) {
        for (int i = 0; i < Math.min(currentRecipes.size(), 10); i++) {
            if(isHovering(18*(i % 5)+ 8, 18*(i/5)+ 26, 18, 18, mouseX,  mouseY)) {
                return i + (currentPage * 10);
            }
        }

        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(button == GLFW.GLFW_MOUSE_BUTTON_1) {
            var recipeIndex = getCurrentRecipeIndex(mouseX, mouseY);
            if(recipeIndex != -1 && recipeIndex < craftableRecipesCount) {
                PacketDistributor.sendToServer(new ImprovedWorkbenchCraftPayload(currentRecipes.get(recipeIndex).id(), hasShiftDown()));
            }
            searchBox.setFocused(false);
            if(isHovering(10, 11, 7,12, mouseX, mouseY)) {
                tryDecreasePage();
            }
            if(isHovering(87, 11, 7,12, mouseX, mouseY)) {
                tryIncreasePage();
            }

        }
        if(button == GLFW.GLFW_MOUSE_BUTTON_2) {
            if(searchBox.isMouseOver(mouseX, mouseY)){
                searchBox.setValue("");
                searchBox.setFocused(true);
            }

        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void renderPage(GuiGraphics guiGraphics, float partialTick){

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(leftPos, topPos, 5);

        RenderSystem.enableDepthTest();

        pageWidget.render(73, 12, guiGraphics, partialTick, currentPage+1);
        pageWidget.render(80, 15, guiGraphics, partialTick, currentRecipes.size() / 10+1);

        RenderSystem.disableDepthTest();

        poseStack.popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {

    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        guiGraphics.blit(BACKGROUND, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        renderRecipeOutputs(guiGraphics, mouseX, mouseY);
        renderPage(guiGraphics, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);

    }
}
