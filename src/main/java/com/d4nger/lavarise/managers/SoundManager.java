package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class SoundManager {

    private final HIDEN_AND_KILL plugin;

    private Sound countdownTick;
    private Sound gameStart;
    private Sound killSound;
    private Sound timerEnd;
    private Sound seekerReleased;

    public SoundManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        loadSounds();
    }

    public void loadSounds() {
        countdownTick = parseSound(plugin.getConfig().getString("sounds.countdown-tick", "BLOCK_NOTE_BLOCK_PLING"));
        gameStart = parseSound(plugin.getConfig().getString("sounds.game-start", "ENTITY_ENDER_DRAGON_GROWL"));
        killSound = parseSound(plugin.getConfig().getString("sounds.kill", "ENTITY_WITHER_SPAWN"));
        timerEnd = parseSound(plugin.getConfig().getString("sounds.timer-end", "ENTITY_WITHER_DEATH"));
        seekerReleased = parseSound(plugin.getConfig().getString("sounds.seeker-released", "ENTITY_ENDER_DRAGON_GROWL"));
    }

    private Sound parseSound(String name) {
        try {
            return Sound.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid sound: " + name + ", using default.");
            return Sound.BLOCK_NOTE_BLOCK_PLING;
        }
    }

    public void playCountdownTick(Player player) {
        player.playSound(player.getLocation(), countdownTick, 1.0f, 1.0f);
    }

    public void playGameStart() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), gameStart, 1.0f, 1.0f);
        }
    }

    public void playKillSound() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), killSound, 1.0f, 1.0f);
        }
    }

    public void playTimerEnd() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), timerEnd, 1.0f, 1.0f);
        }
    }

    public void playSeekerReleased() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), seekerReleased, 1.0f, 1.2f);
        }
    }

    public void playCountdownTickGlobal() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), countdownTick, 0.8f, 1.5f);
        }
    }
}