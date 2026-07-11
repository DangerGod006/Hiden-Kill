package com.d4nger.lavarise.listeners;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.enums.PlayerRole;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameListener implements Listener {

    private final HIDEN_AND_KILL plugin;

    public GameListener(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        GameState state = plugin.getGameManager().getState();
        if (state == GameState.WAITING) {
            return;
        }

        // During hiding phase, no damage at all
        if (state == GameState.HIDING) {
            event.setCancelled(true);
            return;
        }

        // Seeking phase
        if (state == GameState.SEEKING) {
            // If attacker is a player
            if (event.getDamager() instanceof Player attacker) {
                // Hider attacking hider = cancel
                if (plugin.getPlayerManager().isHider(attacker.getUniqueId()) &&
                        plugin.getPlayerManager().isHider(victim.getUniqueId())) {
                    event.setCancelled(true);
                    return;
                }

                // Seeker attacking hider = allow (will be handled in death)
                if (plugin.getPlayerManager().isSeeker(attacker.getUniqueId()) &&
                        plugin.getPlayerManager().isHider(victim.getUniqueId())) {
                    // Set damage to lethal
                    event.setDamage(9999);
                    return;
                }

                // Seeker attacking seeker = cancel
                if (plugin.getPlayerManager().isSeeker(attacker.getUniqueId()) &&
                        plugin.getPlayerManager().isSeeker(victim.getUniqueId())) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        GameState state = plugin.getGameManager().getState();
        if (state == GameState.WAITING || state == GameState.ENDED) {
            return;
        }

        // Firework damage protection for hiders
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION ||
                event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            if (plugin.getFireworkManager().isFireworkImmune(player.getUniqueId())) {
                event.setCancelled(true);
                return;
            }
        }

        // During hiding, cancel all damage
        if (state == GameState.HIDING) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        GameState state = plugin.getGameManager().getState();

        if (state != GameState.SEEKING) {
            return;
        }

        Player killer = victim.getKiller();
        if (killer == null) {
            return;
        }

        // Cancel death (use our system instead)
        event.setCancelled(true);
        event.deathMessage(null);

        // Handle kill
        plugin.getGameManager().handleKill(killer, victim);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (plugin.getPlayerManager().isFrozen(player.getUniqueId())) {
            // Allow head movement but not position movement
            if (event.getFrom().getBlockX() != event.getTo().getBlockX() ||
                    event.getFrom().getBlockY() != event.getTo().getBlockY() ||
                    event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFoodChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        event.setCancelled(true);
        player.setFoodLevel(20);
        player.setSaturation(20f);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        GameState state = plugin.getGameManager().getState();

        // Handle nametag visibility
        plugin.getNametagManager().handlePlayerJoin(player);

        if (state == GameState.HIDING || state == GameState.SEEKING) {
            // Late joiner becomes spectator
            plugin.getPlayerManager().setRole(player.getUniqueId(), PlayerRole.SPECTATOR);
            player.setGameMode(org.bukkit.GameMode.SPECTATOR);

            // Give scoreboard
            plugin.getScoreboardManager().createScoreboard(player);
        } else {
            // Give scoreboard in waiting state too
            plugin.getScoreboardManager().createScoreboard(player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        GameState state = plugin.getGameManager().getState();

        if (state == GameState.SEEKING) {
            if (plugin.getPlayerManager().isHider(player.getUniqueId()) &&
                    plugin.getPlayerManager().isAlive(player.getUniqueId())) {
                plugin.getPlayerManager().markDead(player.getUniqueId());
                plugin.getGameManager().checkWinCondition();
            }
        }

        // Cleanup
        plugin.getScoreboardManager().removeScoreboard(player);
        plugin.getBossBarManager().removePlayer(player);
        plugin.getPlayerManager().unfreezePlayer(player.getUniqueId());
    }
}