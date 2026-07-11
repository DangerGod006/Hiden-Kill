package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.enums.PlayerRole;
import com.d4nger.lavarise.util.MessageUtil;
import com.d4nger.lavarise.util.TimeUtil;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GameManager {

    private final HIDEN_AND_KILL plugin;
    private GameState state;
    private Location lobbyLocation;
    private final Set<UUID> designatedSeekers;
    private long matchStartTime;
    private boolean nametagHideEnabled;
    private BukkitTask startingAnimationTask;

    public GameManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.state = GameState.WAITING;
        this.designatedSeekers = new HashSet<>();
        this.nametagHideEnabled = true;
        loadLobbyLocation();
    }

    private void loadLobbyLocation() {
        if (plugin.getConfig().contains("lobby.world")) {
            String worldName = plugin.getConfig().getString("lobby.world", "world");
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                double x = plugin.getConfig().getDouble("lobby.x", 0);
                double y = plugin.getConfig().getDouble("lobby.y", 100);
                double z = plugin.getConfig().getDouble("lobby.z", 0);
                float yaw = (float) plugin.getConfig().getDouble("lobby.yaw", 0);
                float pitch = (float) plugin.getConfig().getDouble("lobby.pitch", 0);
                lobbyLocation = new Location(world, x, y, z, yaw, pitch);
            }
        }
    }

    public void setLobbyLocation(Location location) {
        this.lobbyLocation = location;
        plugin.getConfig().set("lobby.world", location.getWorld().getName());
        plugin.getConfig().set("lobby.x", location.getX());
        plugin.getConfig().set("lobby.y", location.getY());
        plugin.getConfig().set("lobby.z", location.getZ());
        plugin.getConfig().set("lobby.yaw", location.getYaw());
        plugin.getConfig().set("lobby.pitch", location.getPitch());
        plugin.saveConfig();
    }

    public void addSeeker(UUID uuid) {
        designatedSeekers.add(uuid);
    }

    public void removeSeeker(UUID uuid) {
        designatedSeekers.remove(uuid);
    }

    public boolean isDesignatedSeeker(UUID uuid) {
        return designatedSeekers.contains(uuid);
    }

    public Set<UUID> getDesignatedSeekers() {
        return designatedSeekers;
    }

    public boolean startGame() {
        if (state != GameState.WAITING) {
            return false;
        }
        if (designatedSeekers.isEmpty()) {
            return false;
        }
        if (Bukkit.getOnlinePlayers().size() < 2) {
            return false;
        }

        // Stop any existing animation
        if (startingAnimationTask != null) {
            startingAnimationTask.cancel();
        }

        // Start the game with animation
        startStartingAnimation();
        return true;
    }

    private void startStartingAnimation() {
        state = GameState.HIDING;
        matchStartTime = System.currentTimeMillis();
        PlayerManager pm = plugin.getPlayerManager();
        TimerManager tm = plugin.getTimerManager();

        // Assign roles
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (designatedSeekers.contains(player.getUniqueId())) {
                pm.setRole(player.getUniqueId(), PlayerRole.SEEKER);
            } else {
                pm.setRole(player.getUniqueId(), PlayerRole.HIDER);
            }
        }

        // Teleport hiders to random positions
        TeleportManager tm = plugin.getTeleportManager();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isOp() && !player.hasPermission("hk.admin")) {
                if (designatedSeekers.contains(player.getUniqueId())) {
                    // Seekers stay in lobby
                    if (lobbyLocation != null) {
                        player.teleport(lobbyLocation);
                    }
                } else {
                    // Hiders teleport to random position
                    tm.teleportToRandom(player);
                }
            }
        }

        // Setup seekers
        for (Player seeker : pm.getOnlineSeekers()) {
            setupSeeker(seeker);
        }

        // Setup hiders
        for (Player hider : pm.getOnlineHiders()) {
            setupHider(hider);
        }

        // Broadcast start with animation
        String startMsg = plugin.getConfig().getString("messages.game-start",
                "<b><gradient:#00FF11:#1CFF22>ɢᴀᴍᴇ ʜᴀs sᴛᴀʀᴛᴇᴅ! ʜɪᴅᴇ ɴᴏᴡ!</gradient></b>");
        MessageUtil.broadcast(startMsg);
        plugin.getSoundManager().playGameStart();

        // Hide nametags
        if (nametagHideEnabled) {
            plugin.getNametagManager().setGlobalHide(true);
            plugin.getNametagManager().hideHiderNametags();
        }

        // Create bossbar
        tm.startTimer(
                this::onTimerTick,
                this::onTimerComplete
        );
        plugin.getBossBarManager().createGameBar(tm.getRemainingTime());
        for (Player hider : pm.getOnlineHiders()) {
            plugin.getBossBarManager().addPlayer(hider);
        }

        // Create scoreboards
        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.getScoreboardManager().createScoreboard(player);
        }
        plugin.getScoreboardManager().startUpdating();

        // Start countdown animation
        int countdown = 10;
        startingAnimationTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            countdown--;
            
            if (countdown <= 0) {
                startingAnimationTask.cancel();
                startingAnimationTask = null;
                return;
            }

            // Play sound for each countdown tick
            plugin.getSoundManager().playCountdownTickGlobal();

            // Title and actionbar for all players
            for (Player player : Bukkit.getOnlinePlayers()) {
                String gradient = MessageUtil.getGradientForTime(countdown);
                
                // Title
                MessageUtil.sendTitle(player,
                        "<b>" + gradient + countdown + "</gradient></b>",
                        "<gradient:#AAAAAA:#CCCCCC>ᴛʜᴇ ɢᴀᴍᴇ sᴛᴀʀᴛs ɪɴ...</gradient>",
                        0, 15, 5);

                // Actionbar
                MessageUtil.sendActionBar(player,
                        gradient + "⏳ ᴛɪᴍᴇ ʀᴇᴍᴀɪɴɪɴɢ: " + countdown + "s</gradient>");

                // Spawn particles around players
                spawnStartingParticles(player);
            }

            // Update bossbar
            plugin.getBossBarManager().update(countdown, tm.getTotalTimer());

        }, 20L, 20L);
    }

    private void spawnStartingParticles(Player player) {
        Location loc = player.getLocation().add(0, 1, 0);
        
        // Spawn flame particles in a circle
        for (int i = 0; i < 36; i++) {
            double angle = 2 * Math.PI * i / 36;
            double x = Math.cos(angle) * 1.5;
            double z = Math.sin(angle) * 1.5;
            loc.getWorld().spawnParticle(Particle.FLAME, 
                    loc.clone().add(x, 0, z), 1, 0, 0, 0, 0.1);
        }
        
        // Spawn glow particles
        loc.getWorld().spawnParticle(Particle.GLOW, 
                loc.clone(), 10, 0.5, 0.5, 0.5, 0.1);
    }

    private void setupSeeker(Player seeker) {
        PlayerManager pm = plugin.getPlayerManager();

        // Teleport to lobby
        if (lobbyLocation != null) {
            seeker.teleport(lobbyLocation);
        }

        // Freeze
        pm.freezePlayer(seeker.getUniqueId());

        // Blindness
        seeker.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,
                plugin.getTimerManager().getRemainingTime() * 20 + 40, 255, false, false, false));

        // Clear inventory
        seeker.getInventory().clear();
        seeker.setHealth(20);
        seeker.setFoodLevel(20);
        seeker.setSaturation(20f);
        seeker.setGameMode(GameMode.ADVENTURE);
    }

    private void setupHider(Player hider) {
        // Clear and give fireworks
        hider.getInventory().clear();
        hider.setHealth(20);
        hider.setFoodLevel(20);
        hider.setSaturation(20f);
        hider.setGameMode(GameMode.SURVIVAL);

        // Give fireworks
        plugin.getFireworkManager().giveFireworks(hider);

        // Mark immune to firework damage
        plugin.getFireworkManager().addImmune(hider.getUniqueId());
    }

    private void onTimerTick() {
        TimerManager tm = plugin.getTimerManager();
        PlayerManager pm = plugin.getPlayerManager();
        int remaining = tm.getRemainingTime();

        // Update bossbar
        plugin.getBossBarManager().update(remaining, tm.getTotalTimer());

        // Seeker title countdown
        for (Player seeker : pm.getOnlineSeekers()) {
            String color = MessageUtil.getColorForTime(remaining);
            String gradient = MessageUtil.getGradientForTime(remaining);

            MessageUtil.sendTitle(seeker,
                    "<b>" + gradient + remaining + "</gradient></b>",
                    "<gradient:#AAAAAA:#CCCCCC>sᴇᴄᴏɴᴅs ᴜɴᴛɪʟ ʀᴇʟᴇᴀsᴇ</gradient>",
                    0, 25, 5);

            plugin.getSoundManager().playCountdownTick(seeker);

            // Actionbar
            MessageUtil.sendActionBar(seeker,
                    gradient + "⏳ " + TimeUtil.formatTimeDisplay(remaining) + " ʀᴇᴍᴀɪɴɪɴɢ</gradient>");
        }

        // Hider actionbar
        for (Player hider : pm.getOnlineAliveHiders()) {
            String gradient = MessageUtil.getGradientForTime(remaining);
            MessageUtil.sendActionBar(hider,
                    gradient + "⏳ ʜɪᴅᴇ ᴛɪᴍᴇ: " + TimeUtil.formatTimeDisplay(remaining) + "</gradient>");
        }

        // Last 10 seconds: global countdown sound
        if (remaining <= 10 && remaining > 0) {
            plugin.getSoundManager().playCountdownTickGlobal();
        }
    }

    private void onTimerComplete() {
        state = GameState.SEEKING;
        PlayerManager pm = plugin.getPlayerManager();

        // Release seekers
        for (Player seeker : pm.getOnlineSeekers()) {
            releaseSeeker(seeker);
        }

        // Remove bossbar
        plugin.getBossBarManager().removeAll();

        // Broadcast
        String msg = plugin.getConfig().getString("messages.seeker-released",
                "<b><gradient:#FF0000:#FF4444>sᴇᴇᴋᴇʀs ʜᴀᴠᴇ ʙᴇᴇɴ ʀᴇʟᴇᴀsᴇᴅ! ʀᴜɴ!</gradient></b>");
        MessageUtil.broadcast(msg);
        plugin.getSoundManager().playSeekerReleased();

        // Title for all
        for (Player player : Bukkit.getOnlinePlayers()) {
            MessageUtil.sendTitle(player,
                    "<b><gradient:#FF0000:#FF4444>sᴇᴇᴋᴇʀs ʀᴇʟᴇᴀsᴇᴅ!</gradient></b>",
                    "<gradient:#FF6666:#FFAAAA>ᴛʜᴇ ʜᴜɴᴛ ʙᴇɢɪɴs!</gradient>",
                    5, 40, 10);
            
            // Spawn explosion particles
            player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, 
                    player.getLocation(), 1, 0, 0, 0, 0);
        }
    }

    private void releaseSeeker(Player seeker) {
        PlayerManager pm = plugin.getPlayerManager();

        // Unfreeze
        pm.unfreezePlayer(seeker.getUniqueId());

        // Remove blindness
        seeker.removePotionEffect(PotionEffectType.BLINDNESS);

        // Give instant-kill sword
        ItemStack sword = createKillSword();
        seeker.getInventory().clear();
        seeker.getInventory().addItem(sword);

        // Speed boost
        seeker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false, false));

        seeker.setGameMode(GameMode.ADVENTURE);
    }

    private ItemStack createKillSword() {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();

        meta.displayName(MessageUtil.parse("<b><gradient:#FF0000:#FF4444>☠ sᴇᴇᴋᴇʀ ʙʟᴀᴅᴇ ☠</gradient></b>"));

        meta.lore(java.util.List.of(
                MessageUtil.parse("<gradient:#AAAAAA:#CCCCCC>ᴏɴᴇ ʜɪᴛ. ᴏɴᴇ ᴋɪʟʟ.</gradient>"),
                MessageUtil.parse("<gradient:#FF6666:#FF8888>ɴᴏ ᴍᴇʀᴄʏ.</gradient>")
        ));

        meta.addEnchant(Enchantment.SHARPNESS, 255, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);

        sword.setItemMeta(meta);
        return sword;
    }

    public void handleKill(Player killer, Player victim) {
        if (state != GameState.SEEKING) {
            return;
        }

        PlayerManager pm = plugin.getPlayerManager();

        if (!pm.isSeeker(killer.getUniqueId())) {
            return;
        }
        if (!pm.isHider(victim.getUniqueId())) {
            return;
        }
        if (!pm.isAlive(victim.getUniqueId())) {
            return;
        }

        // Mark dead
        pm.markDead(victim.getUniqueId());
        pm.addKill(killer.getUniqueId());

        // Remove firework immunity
        plugin.getFireworkManager().removeImmune(victim.getUniqueId());

        // Victim spectator mode
        victim.setGameMode(GameMode.SPECTATOR);
        victim.getInventory().clear();

        // Broadcast
        String killMsg = plugin.getConfig().getString("messages.player-eliminated",
                        "<b><gradient:#FF0000:#FF0000>✖</gradient></b> <b><gradient:#FF4444:#FF6666>{player}</gradient></b> <gradient:#AAAAAA:#CCCCCC>ᴡᴀs ᴇʟɪᴍɪɴᴀᴛᴇᴅ</gradient>")
                .replace("{player}", victim.getName());
        MessageUtil.broadcast(killMsg);

        // Sound
        plugin.getSoundManager().playKillSound();

        // Title to victim
        MessageUtil.sendTitle(victim,
                "<b><gradient:#FF0000:#FF4444>ᴇʟɪᴍɪɴᴀᴛᴇᴅ!</gradient></b>",
                "<gradient:#AAAAAA:#CCCCCC>ʏᴏᴜ ᴡᴇʀᴇ ꜰᴏᴜɴᴅ ʙʏ " + killer.getName() + "</gradient>",
                5, 40, 10);

        // Check win condition
        checkWinCondition();
    }

    public void checkWinCondition() {
        PlayerManager pm = plugin.getPlayerManager();
        int aliveHiders = pm.getAliveHiders().size();

        if (aliveHiders <= 0) {
            endGame(false); // Seekers win
        }
    }

    public void endGame(boolean hidersWin) {
        state = GameState.ENDED;

        // Stop starting animation task
        if (startingAnimationTask != null) {
            startingAnimationTask.cancel();
            startingAnimationTask = null;
        }

        if (hidersWin) {
            String msg = plugin.getConfig().getString("messages.hiders-win",
                    "<b><gradient:#00FF11:#1CFF22>ʜɪᴅᴇʀs ᴡɪɴ! sᴏᴍᴇ sᴜʀᴠɪᴠᴇᴅ!</gradient></b>");
            MessageUtil.broadcast(msg);

            for (Player p : Bukkit.getOnlinePlayers()) {
                MessageUtil.sendTitle(p,
                        "<b><gradient:#00FF11:#1CFF22>ʜɪᴅᴇʀs ᴡɪɴ!</gradient></b>",
                        "<gradient:#AAAAAA:#CCCCCC>sᴏᴍᴇ ʜɪᴅᴇʀs sᴜʀᴠɪᴠᴇᴅ!</gradient>",
                        5, 60, 20);
            }
        } else {
            String msg = plugin.getConfig().getString("messages.seekers-win",
                    "<b><gradient:#FF0000:#FF4444>sᴇᴇᴋᴇʀs ᴡɪɴ! ᴀʟʟ ʜɪᴅᴇʀs ᴇʟɪᴍɪɴᴀᴛᴇᴅ!</gradient></b>");
            MessageUtil.broadcast(msg);

            for (Player p : Bukkit.getOnlinePlayers()) {
                MessageUtil.sendTitle(p,
                        "<b><gradient:#FF0000:#FF4444>sᴇᴇᴋᴇʀs ᴡɪɴ!</gradient></b>",
                        "<gradient:#AAAAAA:#CCCCCC>ᴀʟʟ ʜɪᴅᴇʀs ᴇʟɪᴍɪɴᴀᴛᴇᴅ!</gradient>",
                        5, 60, 20);
            }
        }

        plugin.getSoundManager().playTimerEnd();

        // Auto reset after 10 seconds
        Bukkit.getScheduler().runTaskLater(plugin, this::resetGame, 200L);
    }

    public void resetGame() {
        state = GameState.WAITING;

        // Stop timer
        plugin.getTimerManager().reset();

        // Remove bossbars
        plugin.getBossBarManager().removeAll();

        // Remove scoreboards
        plugin.getScoreboardManager().removeAll();

        // Clear nametag hiding
        plugin.getNametagManager().cleanup();

        // Clear firework manager
        plugin.getFireworkManager().clearAll();

        // Reset all players
        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.getPlayerManager().unfreezePlayer(player.getUniqueId());
            player.removePotionEffect(PotionEffectType.BLINDNESS);
            player.removePotionEffect(PotionEffectType.SPEED);
            player.getInventory().clear();
            player.setGameMode(GameMode.SURVIVAL);
            player.setHealth(20);
            player.setFoodLevel(20);
            player.setSaturation(20f);
        }

        // Clear player data
        plugin.getPlayerManager().clearAll();

        // Broadcast
        String msg = plugin.getConfig().getString("messages.game-reset",
                "<b><gradient:#D3FF1C:#E3FF00>ɢᴀᴍᴇ ʜᴀs ʙᴇᴇɴ ʀᴇsᴇᴛ!</gradient></b>");
        MessageUtil.broadcast(msg);
    }

    public void forceReset() {
        if (startingAnimationTask != null) {
            startingAnimationTask.cancel();
            startingAnimationTask = null;
        }
        
        plugin.getTimerManager().stopTimer();
        plugin.getBossBarManager().removeAll();
        plugin.getScoreboardManager().removeAll();
        plugin.getNametagManager().cleanup();
        plugin.getFireworkManager().clearAll();

        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.getPlayerManager().unfreezePlayer(player.getUniqueId());
            player.removePotionEffect(PotionEffectType.BLINDNESS);
            player.removePotionEffect(PotionEffectType.SPEED);
        }

        plugin.getPlayerManager().clearAll();
        designatedSeekers.clear();
        state = GameState.WAITING;
        
        // Clear saved data
        plugin.getDataManager().clearData();
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public GameState getState() {
        return state;
    }

    public int getRemainingTime() {
        return plugin.getTimerManager().getRemainingTime();
    }

    public long getMatchStartTime() {
        return matchStartTime;
    }

    public String getMatchElapsed() {
        if (matchStartTime == 0) {
            return "00:00";
        }
        long elapsed = (System.currentTimeMillis() - matchStartTime) / 1000;
        return TimeUtil.formatTimeDisplay((int) elapsed);
    }

    public boolean isNametagHideEnabled() {
        return nametagHideEnabled;
    }

    public void setNametagHideEnabled(boolean enabled) {
        this.nametagHideEnabled = enabled;
    }

    public Location getLobbyLocation() {
        return lobbyLocation;
    }
}
