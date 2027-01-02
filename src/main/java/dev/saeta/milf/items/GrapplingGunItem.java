package dev.saeta.milf.items;

import com.evandev.connectiblechains.entity.ChainKnotEntity;
import com.evandev.connectiblechains.entity.Chainable;
import com.evandev.connectiblechains.tag.ModTagRegistry;
import dev.saeta.handbaglib.util.Materials;
import dev.saeta.milf.registries.MILFBlocks;
import dev.saeta.milf.registries.MILFItems;
import dev.saeta.milf.registries.MILFSounds;
import dev.saeta.milf.util.NotificationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class GrapplingGunItem extends Item {
    public GrapplingGunItem(Properties properties) {
        super(properties);
    }


    public static void handleZiplinePlacement(
            ServerPlayer player,
            ServerLevel level,
            BlockPos fromPos,
            BlockPos toPos
    ) {

        var withdrawal = Materials.withdrawStacks(player, List.of(MILFItems.ZIPPED_ZIPLINE.get().getDefaultInstance().copyWithCount(1)));

        if (!withdrawal.isComplete()) {
            NotificationUtil.sendMissingItems(player, withdrawal.missing(), "milf.notification.requires_to_use");
            return;
        }


        if (level.getBlockState(fromPos).isAir()) {
            setPole(level, fromPos, 3);
        }

        if (level.getBlockState(toPos).isAir()) {
            setPole(level, toPos, 3);
        }

        var knot1 = ChainKnotEntity.getOrCreate(level, fromPos, MILFItems.NATURAL_TWINE.get(), Direction.UP);
        var knot2 = ChainKnotEntity.getOrCreate(level, toPos, MILFItems.NATURAL_TWINE.get(), Direction.UP);

        knot1.attachChain(new Chainable.ChainData(knot2, MILFItems.NATURAL_TWINE.get()), null, true);

        level.playSound(
                null,
                fromPos,
                MILFSounds.MI_UPGRADER,
                SoundSource.BLOCKS
        );
    }

    private static void setPole(ServerLevel level, BlockPos pos, int height) {
        for (int i = 0; i < height; i++) {
            BlockPos placePos = pos.below(i);
            if (!level.getBlockState(placePos).isAir()) continue;
            level.setBlockAndUpdate(placePos, MILFBlocks.ZIPLINE_POLE.get().defaultBlockState());
        }
    }

    public static BlockPos getNearbyFencePos(Level level, BlockPos pos) {
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) {
                for (int k = -3; k <= 3; k++) {
                    var posToCheck = pos.east(i).south(j).below(k);
                    var stateToCheck = level.getBlockState(posToCheck);
                    if (stateToCheck.is(ModTagRegistry.CHAIN_CONNECTIBLE)) return posToCheck;
                }
            }
        }

        return null;
    }

}
