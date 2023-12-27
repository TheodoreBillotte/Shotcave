package fr.theobosse.shotcave.object.entity.module.tools;

import fr.theobosse.shotcave.Shotcave;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.SortedSet;
import java.util.TreeSet;

public class CooldownTask extends BukkitRunnable {

    private static final SortedSet<Task> TASKS = new TreeSet<>((o1, o2) -> {
        if (o1.getDelay() == o2.getDelay()) {
            return 0;
        }
        return o1.getDelay() > o2.getDelay() ? 1 : -1;
    });
    private static int currentTime = 0;

    public CooldownTask(Runnable runnable, long delay) {
        TASKS.add(new Task(runnable, delay + currentTime));

        if (TASKS.size() == 1) {
            this.runTaskTimerAsynchronously(Shotcave.instance, 0, 1);
        }
    }

    @Override
    public void run() {
        currentTime++;
        while (!TASKS.isEmpty() && TASKS.first().getDelay() == currentTime) {
            TASKS.first().getRunnable().run();
            TASKS.remove(TASKS.first());
        }

        if (TASKS.isEmpty()) {
            this.cancel();
            currentTime = 0;
        }
    }

    private static class Task {
        private final Runnable runnable;
        private final long delay;

        public Task(Runnable runnable, long delay) {
            this.runnable = runnable;
            this.delay = delay;
        }

        public Runnable getRunnable() {
            return this.runnable;
        }

        public long getDelay() {
            return this.delay;
        }
    }
}
