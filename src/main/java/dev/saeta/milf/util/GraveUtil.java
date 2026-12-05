package dev.saeta.milf.util;

import com.b1n_ry.yigd.components.GraveComponent;
import com.b1n_ry.yigd.data.DeathInfoManager;
import com.b1n_ry.yigd.data.GraveStatus;
import dev.saeta.milf.networking.data.Grave;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class GraveUtil {

    public static GraveComponent getLastGrave(Player player) {
        ResolvableProfile resolvableProfile = new ResolvableProfile(player.getGameProfile());
        ArrayList<GraveComponent> graves = new ArrayList<>(DeathInfoManager.INSTANCE.getBackupData(resolvableProfile));

        graves.removeIf(graveComponent -> graveComponent.getStatus() != GraveStatus.UNCLAIMED);
        if(graves.isEmpty()) return null;

        return graves.getLast();
    }

    public static List<Grave> getGravesFromServer(ServerPlayer player){

        List<GraveComponent> graveComponents = getAllGraves(player);

        List<Grave> graves = new ArrayList<>();

        for(GraveComponent graveComponent : graveComponents){
            graves.add(new Grave(graveComponent.getPos(), graveComponent.getWorldRegistryKey(), graveComponent.getCreationTime().getTime()));
        }

        return graves;

    }

    public static List<GraveComponent> getGravesInRange(Player player, int range) {
        ResolvableProfile resolvableProfile = new ResolvableProfile(player.getGameProfile());
        ArrayList<GraveComponent> graves = new ArrayList<>(DeathInfoManager.INSTANCE.getBackupData(resolvableProfile));



        return graves.stream().filter(graveComponent -> {
            return graveComponent.getStatus() == GraveStatus.UNCLAIMED && graveComponent.getPos().closerThan(player.getOnPos(), range);
        }).toList();
    }

    public static List<GraveComponent> getAllGraves(Player player) {
        ResolvableProfile resolvableProfile = new ResolvableProfile(player.getGameProfile());
        ArrayList<GraveComponent> graves = new ArrayList<>(DeathInfoManager.INSTANCE.getBackupData(resolvableProfile));



        return graves.stream().filter(graveComponent -> {
            return graveComponent.getStatus() == GraveStatus.UNCLAIMED;
        }).toList();
    }

    public static GraveComponent getGraveFromPos(Player player, BlockPos pos) {
        ResolvableProfile resolvableProfile = new ResolvableProfile(player.getGameProfile());
        ArrayList<GraveComponent> graves = new ArrayList<>(DeathInfoManager.INSTANCE.getBackupData(resolvableProfile));

        graves.removeIf(graveComponent -> graveComponent.getStatus() != GraveStatus.UNCLAIMED);
        if(graves.isEmpty()) return null;

        return graves.stream().filter(graveComponent -> graveComponent.getPos().equals(pos)).findFirst().orElse(getLastGrave(player));
    }

    public static boolean isGraveInRange(GraveComponent grave, Player player, int range) {
        return grave.getPos().closerThan(player.getOnPos(),  range);
    }

    public static boolean isGraveInSameDimension(GraveComponent grave, Level level) {
        return grave.getWorldRegistryKey() == level.dimension();
    }

    public static void retrieveGrave(GraveComponent grave, ServerPlayer player, ServerLevel level) {
        grave.applyToPlayer(player, level, player.position(), false);
        grave.setStatus(GraveStatus.CLAIMED);
        grave.removeGraveBlock();
    }

}
