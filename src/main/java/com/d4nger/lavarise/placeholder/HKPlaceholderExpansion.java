package com.d4nger.lavarise.placeholder;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.enums.PlayerRole;
import com.d4nger.lavarise.managers.GameManager;
import com.d4nger.lavarise.managers.PlayerManager;
import com.d4nger.lavarise.util.TimeUtil;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HKPlaceholderExpansion extends PlaceholderExpansion {

    private final HIDEN_AND_KILL plugin;

    public HKPlaceholderExpansion(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "hk";
    }

    @Override
    public @NotNull String getAuthor() {
        return "D4NGER";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        GameManager gm = plugin.getGameManager();
        PlayerManager pm = plugin.getPlayerManager();

        // Game placeholders
        switch (params.toLowerCase()) {
            case "game_status" -> {
                return getStateDisplay(gm.getState());
            }
            case "time_left" -> {
                return TimeUtil.formatTimeDisplay(gm.getRemainingTime());
            }
            case "total_players" -> {
                return String.valueOf(pm.getTotalPlayers());
            }
            case "alive_hiders" -> {
                return String.valueOf(pm.getAliveHiders().size());
            }
            case "dead_hiders" -> {
                return String.valueOf(pm.getDeadHiders().size());
            }
            case "hiders_total" -> {
                return String.valueOf(pm.getHiders().size());
            }
            case "alive_seekers" -> {
                return String.valueOf(pm.getAliveSeekers().size());
            }
            case "seekers_total" -> {
                return String.valueOf(pm.getSeekers().size());
            }
            case "match_time" -> {
                return gm.getMatchElapsed();
            }
            case "match_state" -> {
                return gm.getState().name();
            }
            case "remaining_time" -> {
                return TimeUtil.formatTime(gm.getRemainingTime());
            }
        }

        // Player-specific placeholders
        if (offlinePlayer != null) {
            switch (params.toLowerCase()) {
                case "player_role" -> {
                    PlayerRole role = pm.getRole(offlinePlayer.getUniqueId());
                    return getRoleDisplay(role);
                }
                case "player_kills" -> {
                    return String.valueOf(pm.getKills(offlinePlayer.getUniqueId()));
                }
                case "player_status" -> {
                    return pm.getPlayerStatus(offlinePlayer.getUniqueId());
                }
                case "player_team" -> {
                    PlayerRole role = pm.getRole(offlinePlayer.getUniqueId());
                    return role == PlayerRole.SEEKER ? "SEEKERS" :
                            role == PlayerRole.HIDER ? "HIDERS" : "NONE";
                }
                case "player_alive" -> {
                    return pm.isAlive(offlinePlayer.getUniqueId()) ? "true" : "false";
                }
                case "player_frozen" -> {
                    return pm.isFrozen(offlinePlayer.getUniqueId()) ? "true" : "false";
                }
                case "player_nametag_hidden" -> {
                    return pm.isNametagHidden(offlinePlayer.getUniqueId()) ? "true" : "false";
                }
            }
        }

        // Additional utility placeholders
        switch (params.toLowerCase()) {
            case "game_active" -> {
                return (gm.getState() == GameState.HIDING || gm.getState() == GameState.SEEKING) ? "true" : "false";
            }
            case "hide_phase" -> {
                return gm.getState() == GameState.HIDING ? "true" : "false";
            }
            case "seek_phase" -> {
                return gm.getState() == GameState.SEEKING ? "true" : "false";
            }
            case "timer_formatted" -> {
                return TimeUtil.formatTime(gm.getRemainingTime());
            }
            case "timer_seconds" -> {
                return String.valueOf(gm.getRemainingTime());
            }
            case "timer_minutes" -> {
                return String.valueOf(gm.getRemainingTime() / 60);
            }
        }

        return null;
    }

    private String getStateDisplay(GameState state) {
        return switch (state) {
            case WAITING -> "Waiting";
            case HIDING -> "Hiding";
            case SEEKING -> "Seeking";
            case ENDED -> "Ended";
        };
    }

    private String getRoleDisplay(PlayerRole role) {
        return switch (role) {
            case SEEKER -> "Seeker";
            case HIDER -> "Hider";
            case SPECTATOR -> "Spectator";
            case NONE -> "None";
        };
    }
}