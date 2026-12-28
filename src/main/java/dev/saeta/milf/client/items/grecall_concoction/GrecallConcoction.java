package dev.saeta.milf.client.items.grecall_concoction;

import dev.saeta.handbaglib.util.RenderUtil;
import dev.saeta.milf.MILostFavor;
import dev.saeta.handbaglib.client.rendering.GenericNumberTextWidget;
import dev.saeta.milf.networking.data.Grave;
import dev.saeta.milf.networking.payloads.GravesUpdateRequestPayload;
import dev.saeta.milf.registries.MILFItemTags;
import dev.saeta.milf.registries.MILFItems;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class GrecallConcoction {

    private final static ResourceLocation GUI_TEXTURE = MILostFavor.locate("textures/gui/grecall_concoction_gui.png");
    private final static ResourceLocation GUI_ACTIVE_TEXTURE = MILostFavor.locate("textures/gui/grecall_concoction_gui_active.png");
    private final static ResourceLocation GUI_TEXTURE_DIM = MILostFavor.locate("textures/gui/grecall_concoction_gui_dim.png");
    private final static ResourceLocation GUI_ACTIVE_TEXTURE_DIM = MILostFavor.locate("textures/gui/grecall_concoction_gui_active_dim.png");

    public final static ResourceLocation ID = MILostFavor.locate("grecall_concoction");
    private final static AtomicReference<List<Grave>> gravesToRender = new AtomicReference<>(List.of());
    private static List<Grave> allGraves = new ArrayList<>();
    private static Grave targetGrave = null;
    private final static GenericNumberTextWidget graveTimerWidget = new GenericNumberTextWidget(0xFFbdb98d).centered().stripDecimalPart();

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.getMainHandItem().is(MILFItemTags.GRECALL_CONCOCTIONS)) return;

        updateGravesToRender();

        if (player.tickCount % 60 == 0) {
            requestGravesFromServer();
        }

    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        requestGravesFromServer();
    }

    public static void updateGravesToRender() {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        List<Grave> graves;
        if (player.getMainHandItem().is(MILFItems.GRECALL_CONCOCTION_T1)) {


            graves = allGraves.stream()
                    .filter(grave -> grave.dimension() == player.level().dimension() && grave.pos().closerThan(player.getOnPos(), 1000))
                    .sorted(Comparator.comparingDouble((Grave grave) -> grave.pos().distToCenterSqr(player.position())).reversed())
                    .toList();


            graves.reversed().stream()
                    .filter(grave -> RenderUtil.isInTheCenterOfScreen(RenderUtil.projectPosToScreen(grave.pos().getCenter()), 20))
                    .findFirst().ifPresentOrElse(grave -> targetGrave = grave, () -> targetGrave = null);
        } else {
            graves = allGraves.stream()
                    .sorted(Comparator.comparingDouble((Grave grave) -> grave.pos().distToCenterSqr(player.position())).reversed())
                    .toList();

            graves.reversed().stream()
                    .filter(grave -> RenderUtil.isInTheCenterOfScreen(RenderUtil.projectPosToScreen(grave.pos().getCenter()), 20))
                    .findFirst().ifPresentOrElse(grave -> targetGrave = grave, () -> targetGrave = null);
        }


        gravesToRender.set(graves);
    }

    public static void updateGraves(List<Grave> graves) {
        allGraves = graves;
        updateGravesToRender();
    }

    private static void requestGravesFromServer() {
        PacketDistributor.sendToServer(new GravesUpdateRequestPayload());
    }

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.getMainHandItem().is(MILFItemTags.GRECALL_CONCOCTIONS)) return;

        List<Grave> graveComponents = gravesToRender.get();
        if (graveComponents.isEmpty()) return;

        var pose = guiGraphics.pose();

        for (Grave grave : graveComponents) {
            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(grave.pos()));

            if (screenPos != null) {
                pose.pushPose();

                pose.translate(screenPos.x(), screenPos.y(), 0);

                if (!Objects.equals(targetGrave, grave)) {
                    if (grave.dimension() == player.level().dimension()) {
                        guiGraphics.blit(GUI_TEXTURE, -19, -17, 38, 34, 0, 0, 38, 34, 38, 34);

                    } else {
                        guiGraphics.blit(GUI_TEXTURE_DIM, -19, -17, 38, 34, 0, 0, 38, 34, 38, 34);

                    }
                }

                pose.popPose();
            }

        }

        if (targetGrave != null) {
            Vec3 screenPos = RenderUtil.projectPosToScreen(Vec3.atCenterOf(targetGrave.pos()));

            if (screenPos != null && Minecraft.getInstance().level != null) {
                pose.pushPose();

                pose.translate(screenPos.x(), screenPos.y(), 0);

                if (targetGrave.dimension() == player.level().dimension()) {
                    guiGraphics.blit(GUI_ACTIVE_TEXTURE, -19, -17, 38, 34, 0, 0, 38, 34, 38, 34);

                } else {
                    guiGraphics.blit(GUI_ACTIVE_TEXTURE_DIM, -19, -17, 38, 34, 0, 0, 38, 34, 38, 34);

                }

                pose.translate(0, 0, 10);

                graveTimerWidget.render(
                        0, 5, guiGraphics,
                        deltaTracker.getGameTimeDeltaPartialTick(true),
                        (Minecraft.getInstance().level.getGameTime() - targetGrave.creationTime()) / 20f
                );

                pose.popPose();
            }
        }


    }

    public static BlockPos getTargetGravePos() {
        return targetGrave == null ? null : targetGrave.pos();
    }

}
