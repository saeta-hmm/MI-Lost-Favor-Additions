package dev.saeta.milf.util;

import com.endertech.minecraft.mods.adlods.target.TargetGenResult;
import com.endertech.minecraft.mods.adlods.world.WorldTargets;
import dev.saeta.milf.MILostFavor;
import dev.saeta.milf.data.Deposit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.lang.reflect.Array;
import java.util.*;

public class DepositUtil {

    public static HashMap<Deposit, ArrayList<BlockPos>> getAllDepositsInRange(Deposit[] deposits, BlockPos startPos, ServerLevel level, int range) {

        HashMap<Deposit,  ArrayList<BlockPos>> depositToPosArrayMap = new HashMap<>();
        Map<String,  Deposit> nameToDepositMap = new HashMap<>();


        for(Deposit deposit : deposits) {
            for(String depositName : deposit.getDepositNames()) {
                nameToDepositMap.put(depositName, deposit);
            }
            depositToPosArrayMap.put(deposit, new ArrayList<>());
        }

        WorldTargets worldTargets = WorldTargets.get(level);

        Map<BlockPos, TargetGenResult> genResultMap = worldTargets.generated();

        genResultMap.entrySet().stream().filter(entry ->
                        nameToDepositMap.containsKey(entry.getValue().name) && entry.getKey().closerThan(startPos, range))
                .forEach(entry -> {
                    depositToPosArrayMap.get(nameToDepositMap.get(entry.getValue().name)).add(entry.getKey());
                });


        return depositToPosArrayMap;


    }

}
