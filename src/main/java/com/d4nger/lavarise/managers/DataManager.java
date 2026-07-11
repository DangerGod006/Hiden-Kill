package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.enums.PlayerRole;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {

    private final HIDEN_AND_KILL plugin;
    private final File dataFile;
    private YamlConfiguration dataConfig;

    public DataManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "game-data.yml");
        loadData();
    }

    private void loadData() {
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create data file: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void saveData() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save data file: " + e.getMessage());
        }
    }

    public void saveGameState(GameManager gameManager, PlayerManager playerManager, TimerManager timerManager) {
        // Save game state
        dataConfig.set("game.state", gameManager.getState().name());
        dataConfig.set("game.matchStartTime", gameManager.getMatchStartTime());
        
        // Save timer
        dataConfig.set("timer.remaining", timerManager.getRemainingTime());
        dataConfig.set("timer.total", timerManager.getTotalTimer());
        dataConfig.set("timer.running", timerManager.isRunning());
        
        // Save designated seekers
        List<String> seekerList = new ArrayList<>();
        for (UUID uuid : gameManager.getDesignatedSeekers()) {
            seekerList.add(uuid.toString());
        }
        dataConfig.set("game.designatedSeekers", seekerList);
        
        // Save player data
        for (UUID uuid : playerManager.getAllRoles().keySet()) {
            String path = "players." + uuid.toString();
            PlayerRole role = playerManager.getRole(uuid);
            dataConfig.set(path + ".role", role.name());
            dataConfig.set(path + ".alive", playerManager.isAlive(uuid));
            dataConfig.set(path + ".kills", playerManager.getKills(uuid));
            dataConfig.set(path + ".frozen", playerManager.isFrozen(uuid));
        }
        
        saveData();
    }

    public void loadGameState(GameManager gameManager, PlayerManager playerManager, TimerManager timerManager) {
        if (!dataConfig.contains("game.state")) {
            return; // No saved data
        }
        
        // Load game state
        try {
            GameState state = GameState.valueOf(dataConfig.getString("game.state", "WAITING"));
            // Don't set state directly, let it be handled by the game
            plugin.getLogger().info("Loading saved game state: " + state.name());
            
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid game state in data file: " + e.getMessage());
        }
        
        // Load timer
        int remaining = dataConfig.getInt("timer.remaining", 0);
        int total = dataConfig.getInt("timer.total", 300);
        boolean running = dataConfig.getBoolean("timer.running", false);
        
        if (running && remaining > 0) {
            timerManager.setTimer(total);
            timerManager.setRemainingTime(remaining);
            timerManager.setRunning(false); // Will be started by game manager
            plugin.getLogger().info("Loaded timer: " + remaining + "s remaining of " + total + "s");
        }
        
        // Load designated seekers
        List<String> seekerList = dataConfig.getStringList("game.designatedSeekers");
        for (String uuidStr : seekerList) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                gameManager.addSeeker(uuid);
                plugin.getLogger().info("Loaded designated seeker: " + uuid);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in designated seekers: " + uuidStr);
            }
        }
        
        // Load player data
        if (dataConfig.contains("players")) {
            for (String uuidStr : dataConfig.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    String path = "players." + uuidStr;
                    
                    PlayerRole role = PlayerRole.valueOf(dataConfig.getString(path + ".role", "NONE"));
                    boolean alive = dataConfig.getBoolean(path + ".alive", true);
                    int kills = dataConfig.getInt(path + ".kills", 0);
                    boolean frozen = dataConfig.getBoolean(path + ".frozen", false);
                    
                    playerManager.setRole(uuid, role);
                    if (!alive) {
                        playerManager.markDead(uuid);
                    }
                    for (int i = 0; i < kills; i++) {
                        playerManager.addKill(uuid);
                    }
                    if (frozen) {
                        playerManager.freezePlayer(uuid);
                    }
                    plugin.getLogger().info("Loaded player data for: " + uuid + " (role: " + role + ", kills: " + kills + ", alive: " + alive + ")");
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid player data for UUID: " + uuidStr);
                }
            }
        }
        
        plugin.getLogger().info("Game data loaded successfully!");
    }

    public void clearData() {
        dataConfig.set("game", null);
        dataConfig.set("timer", null);
        dataConfig.set("players", null);
        saveData();
    }
}
