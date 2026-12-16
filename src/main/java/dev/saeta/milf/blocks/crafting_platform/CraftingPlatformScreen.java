package dev.saeta.milf.blocks.crafting_platform;

import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.client.blocks.crafting_platform.CraftingPlatform;
import dev.saeta.milf.networking.payloads.SetCraftingPlatformItemPayload;
import dev.saeta.milf.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Objects;

public class CraftingPlatformScreen extends AbstractContainerScreen<CraftingPlatformScreenHandler> {
    public static final ResourceLocation TEXTURE = MILostFavor.locate("textures/gui/container/crafting_platform_ui.png");
    private boolean isCarrying;

    private boolean isLeftEMISideVisible = false;
    private boolean isRightEMISideVisible = false;

    private ItemStack currentlyCarried = ItemStack.EMPTY;

    public CraftingPlatformScreen(CraftingPlatformScreenHandler menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        leftPos = (width - 182) /2;
        topPos = (height - 46);

        imageWidth = 182;
        imageHeight = 22;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {

        int x = (width - 182) /2;
        int y = (height - 46);

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {

    }

    @Override
    public void onClose() {
        super.onClose();
        menu.getBlockEntity().setClientSelectedGridPos(null);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if(isLeftEMISideVisible) {
            guiGraphics.fill(0,0 , (int) (width*0.3), height, 0xC0101010);
            RenderUtil.fillHorizontalUIGradient(guiGraphics, (int) (width*0.3), 0 , (int) (width*0.35), height, 0xC0101010, 0x00000000, true);
        }

        if(isRightEMISideVisible) {
            guiGraphics.fill((int) (width*0.70),0 ,  width, height, 0xC0101010);
            RenderUtil.fillHorizontalUIGradient(guiGraphics, (int) (width*0.65), 0 , (int) (width*0.70), height, 0xC0101010, 0x00000000, false);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBg(guiGraphics, partialTick, mouseX, mouseY);
        if(mouseY<height - 46) {
            currentlyCarried = menu.getCarried();
            if(!currentlyCarried.isEmpty()){
                menu.setCarried(ItemStack.EMPTY);
                try{
                    isCarrying = true;
                    super.render(guiGraphics, mouseX, mouseY, partialTick);
                } finally {
                    isCarrying = false;
                    menu.setCarried(currentlyCarried);
                    currentlyCarried =  ItemStack.EMPTY;
                }
                return;

            }
        }



        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        //ItemStack carried = menu.getCarried().isEmpty() ? currentlyCarried : menu.getCarried();

//        if(carried.isEmpty()){
//            return super.mouseClicked(mouseX, mouseY, button);
//        }

        if(button == 1) return super.mouseClicked(mouseX, mouseY, button);

        BlockHitResult blockHitResult  = CraftingPlatform.getCurrentHitResult();
        if(blockHitResult == null || blockHitResult.getType() != net.minecraft.world.phys.BlockHitResult.Type.BLOCK) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if(!(minecraft.level.getBlockEntity(blockHitResult.getBlockPos()) instanceof CraftingPlatformBlockEntity craftingPlatformBlockEntity)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if(!Objects.equals(minecraft.level.getBlockEntity(blockHitResult.getBlockPos()), menu.getBlockEntity())) return super.mouseClicked(mouseX, mouseY, button);

        if(CraftingPlatform.currentlySelectedGridPos != null) {
            PacketDistributor.sendToServer(new SetCraftingPlatformItemPayload(blockHitResult.getBlockPos(), craftingPlatformBlockEntity.gentIndexFromGridPos(CraftingPlatform.currentlySelectedGridPos)));

        } else {
            Vec3i gridPos = CraftingPlatform.getPlaceGridPos(blockHitResult, blockHitResult.getBlockPos());
            PacketDistributor.sendToServer(new SetCraftingPlatformItemPayload(blockHitResult.getBlockPos(), craftingPlatformBlockEntity.gentIndexFromGridPos(gridPos)));
        }

        return super.mouseClicked(mouseX, mouseY, button);

    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return false;
    }

    public ItemStack getCarriedStack() {
        return menu.getCarried();
    }

    public boolean shouldShowRightEmiPanel(){
        if(minecraft == null || !menu.getCarried().isEmpty()|| isCarrying) {
            isRightEMISideVisible = false;
            return false;
        }
        double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();

        if (mouseX > width - width*0.35){
            isRightEMISideVisible = true;
            return true;
        }
        isRightEMISideVisible = false;
        return false;

    }

    public boolean shouldShowLeftEmiPanel(){
        if(minecraft == null || !menu.getCarried().isEmpty() || isCarrying) {
            isLeftEMISideVisible = false;
            return false;
        }
        double mouseX = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        if(mouseX < width*0.35){
            isLeftEMISideVisible = true;
            return true;
        }
        isLeftEMISideVisible = false;
        return false;
    }
}
