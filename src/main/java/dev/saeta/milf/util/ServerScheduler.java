package dev.saeta.milf.util;

import dev.saeta.milf.MILostFavor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@EventBusSubscriber(modid = MILostFavor.MOD_ID)
public class ServerScheduler {

    private final static Queue<Task> TASKS = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event){
        if(TASKS.isEmpty()) return;

        TASKS.removeIf(Task::tickAndRun);
    }

    public static void scheduleTask(int delayTicks, Runnable runnable){
        scheduleTask(new Task(delayTicks, runnable));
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
