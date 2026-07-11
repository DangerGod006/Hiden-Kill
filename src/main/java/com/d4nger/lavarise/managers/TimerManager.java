package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

public class TimerManager {

    private final HIDEN_AND_KILL plugin;
    private int defaultTimer;
    private int currentTimer;
    private int totalTimer;
    private BukkitTask timerTask;
    private boolean running;

    public TimerManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.defaultTimer = plugin.getConfig().getInt("default-timer", 300);
        this.currentTimer = defaultTimer;
        this.totalTimer = defaultTimer;
        this.running = false;
    }

    public void setTimer(int seconds) {
        this.defaultTimer = seconds;
        this.currentTimer = seconds;
        this.totalTimer = seconds;
    }

    public void forceTimer(int seconds) {
        this.currentTimer = seconds;
    }

    public void startTimer(Runnable onTick, Runnable onComplete) {
        if (running) {
            return;
        }
        running = true;
        totalTimer = currentTimer;

        timerTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (currentTimer <= 0) {
                stopTimer();
                onComplete.run();
                return;
            }

            onTick.run();
            currentTimer--;
        }, 0L, 20L); // Every second
    }

    public void stopTimer() {
        running = false;
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
    }

    public int getRemainingTime() {
        return currentTimer;
    }

    public int getTotalTimer() {
        return totalTimer;
    }

    public boolean isRunning() {
        return running;
    }

    public int getDefaultTimer() {
        return defaultTimer;
    }

    public void reset() {
        stopTimer();
        currentTimer = defaultTimer;
        totalTimer = defaultTimer;
        running = false;
    }

    public void setRemainingTime(int seconds) {
        this.currentTimer = seconds;
    }

    public void setTotalTimer(int seconds) {
        this.totalTimer = seconds;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }
}