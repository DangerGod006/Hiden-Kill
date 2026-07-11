package com.d4nger.lavarise;

import com.d4nger.lavarise.commands.HKCommand;
import com.d4nger.lavarise.commands.PlayerNameCommand;
import com.d4nger.lavarise.commands.SeekerCommand;
import com.d4nger.lavarise.listeners.GameListener;
import com.d4nger.lavarise.listeners.PlayerProtectionListener;
import com.d4nger.lavarise.managers.*;
import com.d4nger.lavarise.placeholder.HKPlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class HIDEN_AND_KILL extends JavaPlugin {

    private static HIDEN_AND_KILL instance;

    private GameManager gameManager;
    private PlayerManager playerManager;
    private ScoreboardManager scoreboardManager;
    private BossBarManager bossBarManager;
    private FireworkManager fireworkManager;
    private NametagManager nametagManager;
    private TimerManager timerManager;
    private SoundManager soundManager;
    private TeleportManager teleportManager;
    private RegionManager regionManager;
    private DataManager dataManager;
    private PlayerProtectionListener protectionListener;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        reloadConfig();

        // Initialize managers
        this.soundManager = new SoundManager(this);
        this.playerManager = new PlayerManager(this);
        this.nametagManager = new NametagManager(this);
        this.bossBarManager = new BossBarManager(this);
        this.fireworkManager = new FireworkManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.timerManager = new TimerManager(this);
        this.teleportManager = new TeleportManager(this);
        this.regionManager = new RegionManager(this);
        this.dataManager = new DataManager(this);
        this.gameManager = new GameManager(this);

        // Register commands
        getCommand("hk").setExecutor(new HKCommand(this));
        getCommand("hk").setTabCompleter(new HKCommand(this));
        getCommand("seeker").setExecutor(new SeekerCommand(this));
        getCommand("seeker").setTabCompleter(new SeekerCommand(this));
        getCommand("playername").setExecutor(new PlayerNameCommand(this));
        getCommand("playername").setTabCompleter(new PlayerNameCommand(this));

        // Register listeners
        this.protectionListener = new PlayerProtectionListener(this);
        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        getServer().getPluginManager().registerEvents(protectionListener, this);
        getServer().getPluginManager().registerEvents(new WandListener(this), this);

        // PlaceholderAPI
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new HKPlaceholderExpansion(this).register();
            getLogger().info("PlaceholderAPI expansion registered!");
        }

        // Load saved game data
        plugin.getDataManager().loadGameState(gameManager, playerManager, timerManager);
        
        // Start region checking if region is set
        if (plugin.getRegionManager().isRegionSet()) {
            plugin.getRegionManager().startChecking();
        }

        getLogger().info("══════════════════════════════════");
        getLogger().info("  HIDEN_AND_KILL v2.0 Enabled!");
        getLogger().info("  Author: DANGERxDEv");
        getLogger().info("  Data persistence: Enabled");
        getLogger().info("══════════════════════════════════");
    }

    @Override
    public void onDisable() {
        // Save game data before disabling
        if (gameManager != null && dataManager != null) {
            dataManager.saveGameState(gameManager, playerManager, timerManager);
        }
        
        if (gameManager != null) {
            gameManager.forceReset();
        }
        if (scoreboardManager != null) {
            scoreboardManager.removeAll();
        }
        if (bossBarManager != null) {
            bossBarManager.removeAll();
        }
        if (nametagManager != null) {
            nametagManager.cleanup();
        }
        if (regionManager != null) {
            regionManager.cleanup();
        }

        getLogger().info("HIDEN_AND_KILL v2.0 Disabled!");
        instance = null;
    }

    public static HIDEN_AND_KILL getInstance() {
        return instance;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public BossBarManager getBossBarManager() {
        return bossBarManager;
    }

    public FireworkManager getFireworkManager() {
        return fireworkManager;
    }

    public NametagManager getNametagManager() {
        return nametagManager;
    }

    public TimerManager getTimerManager() {
        return timerManager;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }

    public PlayerProtectionListener getProtectionListener() {
        return protectionListener;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }

    public RegionManager getRegionManager() {
        return regionManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }
}