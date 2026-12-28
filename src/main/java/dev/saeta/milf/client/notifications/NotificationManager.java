package dev.saeta.milf.client.notifications;

import dev.saeta.milf.MILostFavor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.NonNull;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

@EventBusSubscriber(modid = MILostFavor.MOD_ID, value = Dist.CLIENT)
public class NotificationManager {

    public final static ResourceLocation ID = MILostFavor.locate("notifications");


    private final static NotificationsQueue notifications = new NotificationsQueue(20);

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {

        if (!notifications.isEmpty()) {

            notifications.renderAll(guiGraphics, deltaTracker);

        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        if (!notifications.isEmpty()) {

            notifications.tickAndClean();

        }
    }

    public static void push(Notification notification) {
        notification.onPush(notifications.add(notification));

    }

    private static class NotificationsQueue implements Iterable<Notification> {

        private final Notification[] notifications;
        private int count;

        private final int size;

        public NotificationsQueue(int size) {
            notifications = new Notification[size];
            this.size = size;
        }

        public void renderAll(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
            int remaining = count;
            for (int i = 0; i < size && remaining > 0; i++) {
                Notification notification = notifications[i];
                if (notification != null) {
                    notification.render(guiGraphics, deltaTracker);
                    remaining--;
                }
            }
        }

        public void tickAndClean() {
            int remaining = count;
            for (int i = 0; i < size && remaining > 0; i++) {
                Notification notification = notifications[i];
                if (notification != null) {
                    notification.tick();
                    remaining--;
                    if (notification.tryRemove()) {
                        notifications[i] = null;
                        count--;
                    }
                }
            }
        }

        public int add(Notification notification) {
            if (notification == null) {
                return -1;
            }
            for (int i = 0; i < notifications.length; i++) {
                if (notifications[i] == null) {
                    notifications[i] = notification;
                    count++;
                    return i;
                }
            }
            return -1;
        }

        public void removeIndex(int index) {
            if (index < 0 || index >= size) {
                throw new IndexOutOfBoundsException();
            }
            if (notifications[index] != null) {
                notifications[index] = null;
                count--;
            }

        }

        public void remove(Notification notification) {
            for (int i = 0; i < notifications.length; i++) {
                if (notifications[i] == notification) {
                    notifications[i] = null;
                    count--;
                    return;
                }
            }
        }

        public void removeIf(Predicate<Notification> predicate) {
            for (int i = 0; i < notifications.length; i++) {
                if (notifications[i] != null && predicate.test(notifications[i])) {
                    notifications[i] = null;
                    count--;

                }
            }
        }

        public int size() {
            return size;
        }

        public boolean isEmpty() {
            return count == 0;
        }

        @Override
        public @NonNull Iterator<Notification> iterator() {
            return new NotificationsIterator();
        }

        private class NotificationsIterator implements Iterator<Notification> {
            private int currentIndex = 0;


            @Override
            public boolean hasNext() {
                while (currentIndex < notifications.length && notifications[currentIndex] == null) {
                    currentIndex++;
                }
                return currentIndex < notifications.length;
            }

            @Override
            public Notification next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return notifications[currentIndex++];
            }
        }
    }

}
