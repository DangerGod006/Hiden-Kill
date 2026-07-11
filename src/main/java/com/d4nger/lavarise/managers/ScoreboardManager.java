package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.enums.PlayerRole;
import com.d4nger.lavarise.util.MessageUtil;
import com.d4nger.lavarise.util.TimeUtil;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardManager {

    private final HIDEN_AND_KILL plugin;
    private final Map<UUID, Scoreboard> playerBoards;
    private boolean enabled;
    private BukkitTask updateTask;
    private String titleFormat;
    private int updateInterval;

    public ScoreboardManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.playerBoards = new ConcurrentHashMap<>();
        loadConfig();
    }

    private void loadConfig() {
        enabled = plugin.getConfig().getBoolean("scoreboard.enabled", true);
        titleFormat = plugin.getConfig().getString("scoreboard.title",
                "<b><gradient:#1CFFDA:#00FFD6>ʜɪᴅᴇ ᴀɴᴅ sᴇᴇᴋ</gradient></b>");
        updateInterval = plugin.getConfig().getInt("scoreboard.update-interval", 2);
    }

    public void startUpdating() {
        if (!enabled) {
            return;
        }
        stopUpdating();
        updateTask = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAll, 0L, updateInterval);
    }

    public void stopUpdating() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
    }

    public void createScoreboard(Player player) {
        if (!enabled) {
            return;
        }

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("hk_board", Criteria.DUMMY, MessageUtil.parse(titleFormat));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        obj.numberFormat(NumberFormat.blank());

        plugin.getNametagManager().applyHideTeamToBoard(board);

        updateBoard(player, board, obj);
        player.setScoreboard(board);
        playerBoards.put(player.getUniqueId(), board);
    }

    private void updateBoard(Player player, Scoreboard board, Objective obj) {
        for (String entry : board.getEntries()) {
            board.resetScores(entry);
        }

        for (Team team : board.getTeams()) {
            if (team.getName().startsWith("ln_")) {
                team.unregister();
            }
        }

        GameManager gm = plugin.getGameManager();
        PlayerManager pm = plugin.getPlayerManager();
        TimerManager tm = plugin.getTimerManager();
        GameState state = gm.getState();
        PlayerRole playerRole = pm.getRole(player.getUniqueId());

        List<String> lines = new ArrayList<>();

        // Empty line
        lines.add("\u00a7r");

        // Player name with gradient
        lines.add("\u00a7r<gradient:#FFD700:#FFA64D:#FF8C42>☀</gradient> <gradient:#FFFFFF:#FFE0B2>" + player.getName() + "</gradient>");

        // Separator with gradient
        lines.add("\u00a7r<gradient:#FF6B35:#FFA64D:#FFD700:#FFA64D:#FF6B35>━━━━━━━━━━━━━━━━━━━━━━━━</gradient>");

        // Game info
        if (state == GameState.WAITING) {
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>🌋 ʟᴀᴠᴀ ʟᴇᴠᴇʟ</gradient>  <gradient:#FF3300:#DD1100>" + Bukkit.getOnlinePlayers().size() + "</gradient>");
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>⏱ ᴛɪᴍᴇ ʟᴇꜰᴛ</gradient>   <gradient:#FFEE44:#FFDD00>" + TimeUtil.formatTimeDisplay(tm.getRemainingTime()) + "</gradient>");
        } else if (state == GameState.HIDING) {
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>🌋 ʟᴀᴠᴀ ʟᴇᴠᴇʟ</gradient>  <gradient:#FF3300:#DD1100>" + pm.getOnlineHiders().size() + "</gradient>");
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>⏱ ᴛɪᴍᴇ ʟᴇꜰᴛ</gradient>   <gradient:#FFEE44:#FFDD00>" + TimeUtil.formatTimeDisplay(tm.getRemainingTime()) + "</gradient>");
        } else if (state == GameState.SEEKING) {
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>🌋 ʟᴀᴠᴀ ʟᴇᴠᴇʟ</gradient>  <gradient:#FF3300:#DD1100>" + pm.getAliveHiders().size() + "</gradient>");
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>⚡ ʟᴀᴠᴀ ꜱᴘᴇᴇᴅ</gradient> <gradient:#FF9922:#DD7700>1.5x</gradient>");
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>📦 ɴᴇxᴛ ʟᴒᴏᴛ</gradient>  <gradient:#66CCFF:#4499DD>" + TimeUtil.formatTimeDisplay(tm.getRemainingTime()) + "</gradient>");
        }

        // Survivors
        if (state == GameState.SEEKING) {
            lines.add("\u00a7r  <gradient:#FFCC80:#FFB74D>❤ ꜱᴜʀᴠɪᴠᴏʀꜱ</gradient>  <gradient:#66FF77:#44DD55>" + pm.getAliveHiders().size() + "</gradient>");
        }

        // Empty line
        lines.add("\u00a7r");

        // Separator
        lines.add("\u00a7r<gradient:#FF6B35:#FFA64D:#FFD700:#FFA64D:#FF6B35>━━━━━━━━━━━━━━━━━━━━━━━━</gradient>");

        // Top players leaderboard
        List<Map.Entry<UUID, Integer>> topKills = getTopKills(pm, 3);
        for (int i = 0; i < topKills.size(); i++) {
            Map.Entry<UUID, Integer> entry = topKills.get(i);
            Player topPlayer = Bukkit.getPlayer(entry.getKey());
            if (topPlayer != null) {
                String medal;
                String medalColor;
                String nameColor;
                String killsColor;
                
                switch (i) {
                    case 0:
                        medal = "<b><gradient:#FFD700:#FFC200>🥇</gradient></b>";
                        nameColor = "#FFF8E1:#FFE0B2";
                        killsColor = "#FFD700:#CC9900";
                        break;
                    case 1:
                        medal = "<b><gradient:#BDBDBD:#9E9E9E>🥈</gradient></b>";
                        nameColor = "#FFF8E1:#FFE0B2";
                        killsColor = "#BDBDBD:#888888";
                        break;
                    case 2:
                        medal = "<b><gradient:#CD7F32:#A0622A>🥉</gradient></b>";
                        nameColor = "#FFF8E1:#FFE0B2";
                        killsColor = "#CD7F32:#885518";
                        break;
                    default:
                        medal = "<b><gradient:#FFFFFF:#CCCCCC>" + (i + 1) + ".</gradient></b>";
                        nameColor = "#FFFFFF:#CCCCCC";
                        killsColor = "#FFFFFF:#CCCCCC";
                }
                
                lines.add("\u00a7r  " + medal + " <gradient:" + nameColor + ">" + topPlayer.getName() + "</gradient> <gradient:" + killsColor + ">» " + entry.getValue() + "☠</gradient>");
            }
        }

        // Empty line
        lines.add("\u00a7r");

        // Footer
        lines.add("\u00a7r  <gradient:#FF6B35:#FFA64D:#FFD700:#FFF176>🗡 ʀɪꜱᴇ ᴏʀ ʙᴜʀɴ 🗡</gradient>");

        String[] invisEntries = generateInvisibleEntries(lines.size());

        int score = lines.size();
        for (int i = 0; i < lines.size(); i++) {
            String teamName = "ln_" + i;
            Team team = board.registerNewTeam(teamName);
            team.setPrefix(lines.get(i));
            team.setSuffix("");
            team.addEntry(invisEntries[i]);

            Score s = obj.getScore(invisEntries[i]);
            s.setScore(score);
            score--;
        }
    }

    private List<Map.Entry<UUID, Integer>> getTopKills(PlayerManager pm, int limit) {
        List<Map.Entry<UUID, Integer>> kills = new ArrayList<>(pm.getAllKills().entrySet());
        kills.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        return kills.stream().limit(limit).toList();
    }

    private String getRoleDisplay(PlayerRole role, UUID uuid, PlayerManager pm) {
        if (role == PlayerRole.SEEKER) {
            return "\u00a7c👑 ʟᴇᴠᴇʟ \u00a78" + pm.getAliveSeekers().size();
        } else if (role == PlayerRole.HIDER) {
            return "\u00a7a🌿 ʟᴇᴠᴇʟ \u00a78" + pm.getAliveHiders().size();
        } else if (role == PlayerRole.SPECTATOR) {
            return "\u00a77👻 Sᴘᴇᴄᴛᴀᴛᴏʀ";
        } else {
            return "\u00a77⏳ Wᴀɪᴛɪɴɢ";
        }
    }

    private String[] generateInvisibleEntries(int count) {
        String[] colors = {
                "\u00a70", "\u00a71", "\u00a72", "\u00a73", "\u00a74", "\u00a75", "\u00a76", "\u00a77",
                "\u00a78", "\u00a79", "\u00a7a", "\u00a7b", "\u00a7c", "\u00a7d", "\u00a7e", "\u00a7f"
        };
        String[] entries = new String[count];
        for (int i = 0; i < count; i++) {
            if (i < 16) {
                entries[i] = colors[i] + "\u00a7r";
            } else {
                StringBuilder sb = new StringBuilder(colors[i % 16]);
                for (int j = 0; j <= i / 16; j++) {
                    sb.append("\u00a7r");
                }
                entries[i] = sb.toString();
            }
        }
        return entries;
    }

    public void updateAll() {
        for (Map.Entry<UUID, Scoreboard> entry : playerBoards.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null && player.isOnline()) {
                Scoreboard board = entry.getValue();
                Objective obj = board.getObjective("hk_board");
                if (obj != null) {
                    updateBoard(player, board, obj);
                }
            } else {
                playerBoards.remove(entry.getKey());
            }
        }
    }

    public void removeScoreboard(Player player) {
        playerBoards.remove(player.getUniqueId());
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public void removeAll() {
        stopUpdating();
        for (UUID uuid : playerBoards.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            }
        }
        playerBoards.clear();
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
