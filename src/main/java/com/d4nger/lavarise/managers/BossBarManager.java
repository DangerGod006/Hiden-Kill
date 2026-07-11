package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.util.MessageUtil;
import com.d4nger.lavarise.util.TimeUtil;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BossBarManager {

    private final HIDEN_AND_KILL plugin;
    private final Map<UUID, BossBar> playerBars;
    private BossBar gameBossBar;
    private BossBar.Color barColor;
    private BossBar.Overlay barOverlay;

    public BossBarManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.playerBars = new ConcurrentHashMap<>();
        loadConfig();
    }

    private void loadConfig() {
        String colorStr = plugin.getConfig().getString("bossbar.color", "GREEN");
        String styleStr = plugin.getConfig().getString("bossbar.style", "SOLID");

        try {
            barColor = BossBar.Color.valueOf(colorStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            barColor = BossBar.Color.GREEN;
        }

        try {
            barOverlay = BossBar.Overlay.valueOf(styleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            barOverlay = BossBar.Overlay.PROGRESS;
        }
    }

    public void createGameBar(int totalSeconds) {
        String title = "<b><gradient:#00FFFF:#5DF2FF>ʜɪᴅᴇ ᴛɪᴍᴇ: " + TimeUtil.formatTime(totalSeconds) + "</gradient></b>";
        gameBossBar = BossBar.bossBar(
                MessageUtil.parse(title),
                1.0f,
                barColor,
                barOverlay
        );
    }

    public void addPlayer(Player player) {
        if (gameBossBar != null) {
            player.showBossBar(gameBossBar);
            playerBars.put(player.getUniqueId(), gameBossBar);
        }
    }

    public void removePlayer(Player player) {
        if (gameBossBar != null) {
            player.hideBossBar(gameBossBar);
        }
        playerBars.remove(player.getUniqueId());
    }

    public void update(int remainingSeconds, int totalSeconds) {
        if (gameBossBar == null) {
            return;
        }

        float progress = Math.max(0, Math.min(1, (float) remainingSeconds / totalSeconds));
        String timeStr = TimeUtil.formatTimeDisplay(remainingSeconds);
        String gradient = MessageUtil.getGradientForTime(remainingSeconds);

        String title = "<b>" + gradient + "ʜɪᴅᴇ ᴛɪᴍᴇ: " + timeStr + "</gradient></b>";
        gameBossBar.name(MessageUtil.parse(title));
        gameBossBar.progress(progress);

        // Change color based on time
        if (remainingSeconds <= 10) {
            gameBossBar.color(BossBar.Color.RED);
        } else if (remainingSeconds <= 30) {
            gameBossBar.color(BossBar.Color.YELLOW);
        } else {
            gameBossBar.color(barColor);
        }
    }

    public void removeAll() {
        if (gameBossBar != null) {
            for (UUID uuid : playerBars.keySet()) {
                Player player = plugin.getServer().getPlayer(uuid);
                if (player != null && player.isOnline()) {
                    player.hideBossBar(gameBossBar);
                }
            }
            gameBossBar = null;
        }
        playerBars.clear();
    }
}