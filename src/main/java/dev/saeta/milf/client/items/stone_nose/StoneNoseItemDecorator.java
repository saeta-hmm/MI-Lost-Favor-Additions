package dev.saeta.milf.client.items.stone_nose;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.Deposit;
import dev.saeta.milf.registries.MILFDataComponents;
import dev.saeta.milf.registries.MILFRegistryKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

public class StoneNoseItemDecorator implements IItemDecorator {

    private final static ResourceLocation TEXTURE = MILostFavor.locate("textures/gui/decorators/stone_nose_decorator.png");
    private final static float DECORATOR_SCALE = 0.5f;

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        ResourceLocation depositId = stack.get(MILFDataComponents.DEPOSIT_ID);
        if (depositId == null) {
            return false;
        }

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return false;
        }

        Deposit deposit = level.registryAccess().registry(MILFRegistryKeys.DEPOSITS).map(registry -> registry.get(depositId)).orElse(null);

        if (deposit == null) {
            return false;
        }

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();

        poseStack.translate(-1.5 + xOffset, 1.5 + yOffset, 200);

        guiGraphics.blit(TEXTURE, 0, 0, 0, 0, 16, 16, 16, 16);

        poseStack.translate(1, -1 + (16 - 16 * DECORATOR_SCALE), -100);
        poseStack.scale(DECORATOR_SCALE, DECORATOR_SCALE, 1);

        guiGraphics.renderFakeItem(deposit.oreItem().getDefaultInstance(), 0, 0);


        poseStack.popPose();
        return false;
    }
}
