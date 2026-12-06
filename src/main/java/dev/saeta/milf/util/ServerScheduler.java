package dev.saeta.milf.util;

import dev.saeta.milf.MILostFavor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BooleanSupplier;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class ServerScheduler {

    private final static Queue<Task> TASKS = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event){
        if(TASKS.isEmpty()) return;

        List<Task> tasks = new ArrayList<>();
        Task task;
        while((task = TASKS.poll()) != null){
            tasks.add(task);
        }

        for (Task t: tasks){
            if(!t.tickAndRun()){
                TASKS.add(t);
            }
        }
    }

    public static void scheduleTask(int delayTicks, Runnable runnable){
        scheduleTask(new Task(delayTicks, runnable));
    }

    public static void scheduleTaskBundle(int delayTicks, Runnable[] runnables){
        int currentDelay =  delayTicks;
        for(Runnable runnable : runnables){
            scheduleTask(currentDelay, runnable);
            currentDelay+=delayTicks;
        }
    }

    public static void scheduleTaskBundleWithExitPredicate(int delayTicks, BooleanSupplier... runnables){
        if(runnables.length == 0) return;
        scheduleNextInBundle(delayTicks, runnables, 0);
    }

    private static void scheduleNextInBundle(int delayTicks, BooleanSupplier[] runnables, int index){
        if(index >= runnables.length) return;

        scheduleTask(new Task(delayTicks, () -> {
            if(runnables[index].getAsBoolean()){
                scheduleNextInBundle(delayTicks, runnables, index + 1);
            }
        }));
    }

    private static void scheduleTask(Task task){
        TASKS.add(task);
    }

    private static class Task{

        int delayTicks;
        final Runnable runnable;

        public Task(int delayTicks, Runnable runnable){
            this.delayTicks = delayTicks;
            this.runnable = runnable;
        }

        public boolean tickAndRun(){
            if(delayTicks > 0){
                delayTicks--;
                return false;
            } else {
                runnable.run();
                return true;
            }
        }

    }
}
