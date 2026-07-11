package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class TeleportManager {

    private final HIDEN_AND_KILL plugin;
    private final List<Location> spawnPositions;
    private final Random random;

    public TeleportManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.spawnPositions = new CopyOnWriteArrayList<>();
        this.random = new Random();
        loadPositions();
    }

    private void loadPositions() {
        spawnPositions.clear();
        if (plugin.getConfig().contains("spawn-positions")) {
            for (String key : plugin.getConfig().getConfigurationSection("spawn-positions").getKeys(false)) {
                String path = "spawn-positions." + key;
                String worldName = plugin.getConfig().getString(path + ".world");
                double x = plugin.getConfig().getDouble(path + ".x");
                double y = plugin.getConfig().getDouble(path + ".y");
                double z = plugin.getConfig().getDouble(path + ".z");
                float yaw = (float) plugin.getConfig().getDouble(path + ".yaw", 0);
                float pitch = (float) plugin.getConfig().getDouble(path + ".pitch", 0);
                
                Location loc = new Location(
                        plugin.getServer().getWorld(worldName),
                        x, y, z, yaw, pitch
                );
                spawnPositions.add(loc);
            }
        }
    }

    public void savePositions() {
        plugin.getConfig().set("spawn-positions", null);
        for (int i = 0; i < spawnPositions.size(); i++) {
            Location loc = spawnPositions.get(i);
            String path = "spawn-positions." + i;
            plugin.getConfig().set(path + ".world", loc.getWorld().getName());
            plugin.getConfig().set(path + ".x", loc.getX());
            plugin.getConfig().set(path + ".y", loc.getY());
            plugin.getConfig().set(path + ".z", loc.getZ());
            plugin.getConfig().set(path + ".yaw", loc.getYaw());
            plugin.getConfig().set(path + ".pitch", loc.getPitch());
        }
        plugin.saveConfig();
    }

    public boolean addPosition(Location location) {
        spawnPositions.add(location);
        savePositions();
        return true;
    }

    public boolean addPositions(int amount) {
        Player player = plugin.getServer().getPlayer(plugin.getServer().getOnlinePlayers().iterator().next().getUniqueId());
        if (player == null) return false;
        
        for (int i = 0; i < amount; i++) {
            spawnPositions.add(player.getLocation());
        }
        savePositions();
        return true;
    }

    public boolean removePosition(int index) {
        if (index < 0 || index >= spawnPositions.size()) {
            return false;
        }
        spawnPositions.remove(index);
        savePositions();
        return true;
    }

    public Location getRandomPosition() {
        if (spawnPositions.isEmpty()) {
            return null;
        }
        return spawnPositions.get(random.nextInt(spawnPositions.size()));
    }

    public List<Location> getAllPositions() {
        return new ArrayList<>(spawnPositions);
    }

    public int getPositionCount() {
        return spawnPositions.size();
    }

    public void clearAllPositions() {
        spawnPositions.clear();
        plugin.getConfig().set("spawn-positions", null);
        plugin.saveConfig();
    }

    public void teleportToRandom(Player player) {
        Location loc = getRandomPosition();
        if (loc != null) {
            player.teleport(loc);
        }
    }

    public void teleportAllToRandom(List<Player> players) {
        for (Player player : players) {
            teleportToRandom(player);
        }
    }
}
