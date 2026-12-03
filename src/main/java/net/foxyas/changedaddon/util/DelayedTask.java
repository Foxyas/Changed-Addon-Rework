package net.foxyas.changedaddon.util;


import com.google.errorprone.annotations.CanIgnoreReturnValue;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Iterator;

public class DelayedTask {

    public static final Logger LOGGER = LogManager.getLogger(DelayedTask.class);
    private static final Int2ObjectOpenHashMap<DelayedTask> activeTasks = new Int2ObjectOpenHashMap<>();
    private static int nextId = 0;

    static {
        MinecraftForge.EVENT_BUS.register(DelayedTask.class);
    }

    private final int id;
    private final int delayTicks;
    private final Runnable task;
    private int currentTick = 0;
    private boolean paused = false;
    private boolean cancelled = false;

    public DelayedTask(int delayTicks, Runnable task) {
        this.delayTicks = delayTicks;
        this.task = task;

        this.id = nextId++;
        activeTasks.put(id, this);
    }

    @CanIgnoreReturnValue
    public static DelayedTask schedule(int delayTicks, Runnable task) {
        return new DelayedTask(delayTicks, task);
    }

    @CanIgnoreReturnValue
    public static DelayedTask scheduleNextTick(Runnable task) {
        return new DelayedTask(0, task);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Iterator<DelayedTask> it = activeTasks.values().iterator();
        DelayedTask task;
        while (it.hasNext()) {
            task = it.next();
            if (task.isCancelledOrFinished()) {
                it.remove();
                continue;
            }

            task.tick();
        }
    }

    // Métodos estáticos para acessar as tarefas
    public static DelayedTask getTask(int id) {
        return activeTasks.get(id);
    }

    public static void cancelTask(int id) {
        DelayedTask task = activeTasks.get(id);
        if (task != null) {
            task.cancel();
        }
    }

    public static void pauseTask(int id) {
        DelayedTask task = activeTasks.get(id);
        if (task != null) {
            task.pause();
        }
    }

    public static void resumeTask(int id) {
        DelayedTask task = activeTasks.get(id);
        if (task != null) {
            task.resume();
        }
    }

    public static boolean isTaskPaused(int id) {
        DelayedTask task = activeTasks.get(id);
        return task != null && task.isPaused();
    }

    public void tick() {
        if (paused) return;
        if (isCancelledOrFinished()) {// Ensure the instance is removed correctly
            return;
        }

        currentTick++;
        if (currentTick < delayTicks) return;

        try {
            task.run();
        } catch (Exception e) {
            LOGGER.error("Error during the execution of the DelayedTask with ID: {}\n {}", id, e.getMessage()); //Using a Logger here cuz is more fancy :>
            //e.printStackTrace();
        } finally {
            cancel();// Automatically cancel after execution
        }
    }

    /**
     * This is To Cancel The Action of the DelayedTask, Keep in mind that this will not destroy it from memory instantly
     */
    public void cancel() {
        this.cancelled = true;
    }

    /**
     * This is to pause the execution of the task
     */
    public void pause() {
        this.paused = true;
        ChangedAddonMod.LOGGER.info("DelayedTask with ID: {} was paused by an external code", id);
    }

    /**
     * This is to resume the execution of the task
     */
    public void resume() {
        this.paused = false;
        ChangedAddonMod.LOGGER.info("DelayedTask with ID: {} was resumed by an external code", id);
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isCancelledOrFinished() {
        return cancelled;
    }

    public int getId() {
        return id;
    }
}
