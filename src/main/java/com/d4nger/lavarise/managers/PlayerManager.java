package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.PlayerRole;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {

    private final HIDEN_AND_KILL plugin;
    private final Map<UUID, PlayerRole> playerRoles;
    private final Map<UUID, Integer> playerKills;
    private final Set<UUID> deadPlayers;
    private final Set<UUID> frozenPlayers;
    private final Set<UUID> hiddenNametags;

    public PlayerManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.playerRoles = new ConcurrentHashMap<>();
        this.playerKills = new ConcurrentHashMap<>();
        this.deadPlayers = ConcurrentHashMap.newKeySet();
        this.frozenPlayers = ConcurrentHashMap.newKeySet();
        this.hiddenNametags = ConcurrentHashMap.newKeySet();
    }

    public void setRole(UUID uuid, PlayerRole role) {
        playerRoles.put(uuid, role);
    }

    public PlayerRole getRole(UUID uuid) {
        return playerRoles.getOrDefault(uuid, PlayerRole.NONE);
    }

    public boolean isSeeker(UUID uuid) {
        return getRole(uuid) == PlayerRole.SEEKER;
    }

    public boolean isHider(UUID uuid) {
        return getRole(uuid) == PlayerRole.HIDER;
    }

    public boolean isAlive(UUID uuid) {
        return !deadPlayers.contains(uuid);
    }

    public void markDead(UUID uuid) {
        deadPlayers.add(uuid);
        playerRoles.put(uuid, PlayerRole.SPECTATOR);
    }

    public void addKill(UUID uuid) {
        playerKills.merge(uuid, 1, Integer::sum);
    }

    public int getKills(UUID uuid) {
        return playerKills.getOrDefault(uuid, 0);
    }

    public void freezePlayer(UUID uuid) {
        frozenPlayers.add(uuid);
    }

    public void unfreezePlayer(UUID uuid) {
        frozenPlayers.remove(uuid);
    }

    public boolean isFrozen(UUID uuid) {
        return frozenPlayers.contains(uuid);
    }

    public void hideNametag(UUID uuid) {
        hiddenNametags.add(uuid);
    }

    public void showNametag(UUID uuid) {
        hiddenNametags.remove(uuid);
    }

    public boolean isNametagHidden(UUID uuid) {
        return hiddenNametags.contains(uuid);
    }

    public Set<UUID> getSeekers() {
        Set<UUID> seekers = new HashSet<>();
        for (Map.Entry<UUID, PlayerRole> entry : playerRoles.entrySet()) {
            if (entry.getValue() == PlayerRole.SEEKER) {
                seekers.add(entry.getKey());
            }
        }
        return seekers;
    }

    public Set<UUID> getHiders() {
        Set<UUID> hiders = new HashSet<>();
        for (Map.Entry<UUID, PlayerRole> entry : playerRoles.entrySet()) {
            if (entry.getValue() == PlayerRole.HIDER) {
                hiders.add(entry.getKey());
            }
        }
        return hiders;
    }

    public Set<UUID> getAliveHiders() {
        Set<UUID> alive = new HashSet<>();
        for (UUID uuid : getHiders()) {
            if (isAlive(uuid)) {
                alive.add(uuid);
            }
        }
        return alive;
    }

    public Set<UUID> getDeadHiders() {
        Set<UUID> dead = new HashSet<>();
        for (UUID uuid : deadPlayers) {
            if (!getSeekers().contains(uuid)) {
                dead.add(uuid);
            }
        }
        return dead;
    }

    public Set<UUID> getAliveSeekers() {
        Set<UUID> alive = new HashSet<>();
        for (UUID uuid : getSeekers()) {
            if (isAlive(uuid)) {
                alive.add(uuid);
            }
        }
        return alive;
    }

    public int getTotalPlayers() {
        return playerRoles.size();
    }

    public List<Player> getOnlineSeekers() {
        List<Player> list = new ArrayList<>();
        for (UUID uuid : getSeekers()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                list.add(p);
            }
        }
        return list;
    }

    public List<Player> getOnlineHiders() {
        List<Player> list = new ArrayList<>();
        for (UUID uuid : getHiders()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                list.add(p);
            }
        }
        return list;
    }

    public List<Player> getOnlineAliveHiders() {
        List<Player> list = new ArrayList<>();
        for (UUID uuid : getAliveHiders()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                list.add(p);
            }
        }
        return list;
    }

    public String getPlayerStatus(UUID uuid) {
        if (deadPlayers.contains(uuid)) return "DEAD";
        PlayerRole role = getRole(uuid);
        if (role == PlayerRole.NONE) return "NONE";
        return "ALIVE";
    }

    public void clearAll() {
        playerRoles.clear();
        playerKills.clear();
        deadPlayers.clear();
        frozenPlayers.clear();
        hiddenNametags.clear();
    }

    public Map<UUID, PlayerRole> getAllRoles() {
        return Collections.unmodifiableMap(playerRoles);
    }

    public Map<UUID, Integer> getAllKills() {
        return Collections.unmodifiableMap(playerKills);
    }
}