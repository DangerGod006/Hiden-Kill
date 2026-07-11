package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NametagManager {

    private static final String TEAM_NAME = "hk_hidden";
    private static final String HIDE_TEAM_NAME = "hk_nametag_hide";
    private final HIDEN_AND_KILL plugin;

    private boolean globalHide = false;
    private boolean defaultHideEnabled = true;
    private final Set<UUID> individualHidden = ConcurrentHashMap.newKeySet();

    public NametagManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.defaultHideEnabled = plugin.getConfig().getBoolean("nametag.default-hide", true);
    }

    /**
     * Main logic to determine if a player's nametag should be invisible.
     */
    public boolean shouldHide(Player player) {
        // Always hide if global hide is enabled
        if (globalHide) {
            return true;
        }
        
        // Check individual hide
        if (individualHidden.contains(player.getUniqueId())) {
            return true;
        }

        // Check default hide setting
        if (defaultHideEnabled) {
            return true;
        }

        // Safety check for PlayerManager
        if (plugin.getPlayerManager() != null) {
            return plugin.getPlayerManager().isHider(player.getUniqueId());
        }
        return false;
    }

    /**
     * Toggles global visibility and refreshes everyone.
     */
    public void setGlobalHide(boolean hide) {
        this.globalHide = hide;
        updateAllPlayers();
    }

    /**
     * Toggles default hide setting
     */
    public void setDefaultHideEnabled(boolean enabled) {
        this.defaultHideEnabled = enabled;
        plugin.getConfig().set("nametag.default-hide", enabled);
        plugin.saveConfig();
        updateAllPlayers();
    }

    /**
     * Hides a specific player's nametag manually.
     */
    public void hidePlayerNametag(Player player) {
        individualHidden.add(player.getUniqueId());
        updatePlayerStatusForAll(player);
    }

    /**
     * Shows a specific player's nametag manually.
     */
    public void showPlayerNametag(Player player) {
        individualHidden.remove(player.getUniqueId());
        updatePlayerStatusForAll(player);
    }

    /**
     * Toggle player nametag visibility
     */
    public boolean togglePlayerNametag(Player player) {
        if (individualHidden.contains(player.getUniqueId())) {
            showPlayerNametag(player);
            return false;
        } else {
            hidePlayerNametag(player);
            return true;
        }
    }

    /**
     * Updates one specific player's visibility on EVERYONE'S scoreboard.
     */
    public void updatePlayerStatusForAll(Player target) {
        String entry = target.getName();
        boolean hide = shouldHide(target);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Scoreboard board = viewer.getScoreboard();
            Team team = getOrCreateTeam(board);

            if (hide) {
                if (!team.hasEntry(entry)) {
                    team.addEntry(entry);
                }
            } else {
                if (team.hasEntry(entry)) {
                    team.removeEntry(entry);
                }
            }
        }
    }

    /**
     * Refresh the entire server. Call this when a game starts or ends.
     */
    public void updateAllPlayers() {
        for (Player target : Bukkit.getOnlinePlayers()) {
            updatePlayerStatusForAll(target);
        }
    }

    /**
     * IMPORTANT: Call this in your PlayerJoinEvent!
     * This ensures the new player sees existing hidden players,
     * and their own nametag is hidden if necessary.
     */
    public void handlePlayerJoin(Player player) {
        // 1. Setup the team on the NEW player's scoreboard
        applyTeamSettings(player.getScoreboard());

        // 2. Hide this player from others if needed
        updatePlayerStatusForAll(player);

        // 3. Refresh everyone to account for this new player
        updateAllPlayers();
    }

    private Team getOrCreateTeam(Scoreboard board) {
        Team team = board.getTeam(TEAM_NAME);
        if (team == null) {
            team = board.registerNewTeam(TEAM_NAME);
            applyTeamSettings(team);
        }
        return team;
    }

    private void applyTeamSettings(Scoreboard board) {
        Team team = board.getTeam(TEAM_NAME);
        if (team == null) {
            team = board.registerNewTeam(TEAM_NAME);
        }
        applyTeamSettings(team);
    }

    private void applyTeamSettings(Team team) {
        // This is the magic line that hides the gamertag
        team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        team.setCanSeeFriendlyInvisibles(false);
    }

    public void applyHideTeamToBoard(Scoreboard board) {
        Team team = board.getTeam(HIDE_TEAM_NAME);
        if (team == null) {
            team = board.registerNewTeam(HIDE_TEAM_NAME);
        }
        team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
    }

    public void hideHiderNametags() {
        if (plugin.getPlayerManager() == null) return;
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (plugin.getPlayerManager().isHider(player.getUniqueId())) {
                hidePlayerNametag(player);
            }
        }
    }

    public void showAllNametags() {
        individualHidden.clear();
        globalHide = false;
        updateAllPlayers();
    }

    public void cleanup() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            Team team = p.getScoreboard().getTeam(TEAM_NAME);
            if (team != null) {
                team.unregister();
            }
            Team hideTeam = p.getScoreboard().getTeam(HIDE_TEAM_NAME);
            if (hideTeam != null) {
                hideTeam.unregister();
            }
        }
        individualHidden.clear();
        globalHide = false;
    }

    public boolean isGlobalHide() { return globalHide; }
    public boolean isDefaultHideEnabled() { return defaultHideEnabled; }

    public void setGlobalHide(boolean globalHide) {
        this.globalHide = globalHide;
    }

    public Set<UUID> getIndividualHidden() {
        return java.util.Collections.unmodifiableSet(individualHidden);
    }
}
