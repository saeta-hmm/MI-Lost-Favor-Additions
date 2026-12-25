package dev.saeta.milf.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;

public class CommonUtil {

    public static<T extends ParticleOptions> void particleFrame(T particleOptions, Vec3 startPos, Vec3 size, ServerLevel level){
        particleFrame(particleOptions, startPos, size, level, 0.1f);
    }

    public static <T extends ParticleOptions> void particleFrame(T particleOptions, Vec3 startPos, Vec3 size, ServerLevel level, float step){
        double xMin=0, yMin=0, zMin=0;
        double xMax = size.x;
        double yMax = size.y;
        double zMax = size.z;

        if(size.x < 0){
            double temp = xMin;
            xMin = xMax;
            xMax = temp;
            startPos.add(1,0,0);
        }
        if(size.z < 0){
            double temp = zMin;
            zMin = zMax;
            zMax = temp;
            startPos.add(0,0,1);
        }
        if(size.y < 0){
            double temp = yMin;
            yMin = yMax;
            yMax = temp;
        }

        for (double i = xMin; i <= xMax; i += step){
            level.sendParticles(particleOptions, startPos.x + i, startPos.y, startPos.z, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + size.x - i, startPos.y + size.y, startPos.z, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + size.x - i, startPos.y, startPos.z + size.z, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + i, startPos.y + size.y, startPos.z + size.z, 1, 0, 0, 0, 0);

        }
        for (double i = yMin; i <= yMax; i += step){
            level.sendParticles(particleOptions, startPos.x, startPos.y + i, startPos.z, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + size.x, startPos.y + size.y - i, startPos.z, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + size.x, startPos.y + i, startPos.z + size.z, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x, startPos.y + size.y - i, startPos.z + size.z, 1, 0, 0, 0, 0);

        }
        for (double i = zMin; i <= zMax; i += step){
            level.sendParticles(particleOptions, startPos.x, startPos.y, startPos.z + i, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + size.x, startPos.y + size.y, startPos.z + i, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x + size.x, startPos.y, startPos.z + size.z - i, 1, 0, 0, 0, 0);
            level.sendParticles(particleOptions, startPos.x, startPos.y + size.y, startPos.z + size.z - i, 1, 0, 0, 0, 0);

        }
    }

    public static void removeSizedIngredients(Player player, List<SizedIngredient> toRemove){
        if(player.isCreative()) return;

        for(SizedIngredient ingredient : toRemove){
            player.getInventory().clearOrCountMatchingItems(
                    ingredient.ingredient(),
                    ingredient.count(),
                    player.inventoryMenu.getCraftSlots()
            );
        }
    }

    public static BlockPos[] getConnectedBlocks(Level level, BlockPos pos, int maxBlocks){
        HashSet<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        BlockState blockState = level.getBlockState(pos);
        queue.add(pos);
        visited.add(pos);

        while(!queue.isEmpty() && visited.size() < maxBlocks){

            BlockPos currentPos = queue.poll();

            for(Direction direction : Direction.values()){
                BlockPos neighborPos = currentPos.relative(direction);
                if(!visited.contains(neighborPos)){
                    BlockState neighborBlockState = level.getBlockState(neighborPos);

                    if(neighborBlockState.is(blockState.getBlock())){
                        visited.add(neighborPos);
                        queue.add(neighborPos);
                    }
                }
            }
        }
        return visited.toArray(new BlockPos[0]);
    }


}
