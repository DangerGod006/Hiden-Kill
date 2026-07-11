package com.d4nger.lavarise.listeners;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.util.MessageUtil;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerProtectionListener implements Listener {

    private final HIDEN_AND_KILL plugin;
    private final Set<UUID> buildEnabled = ConcurrentHashMap.newKeySet();

    public PlayerProtectionListener(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
    }

    public boolean toggleBuild(UUID uuid) {
        if (buildEnabled.contains(uuid)) {
            buildEnabled.remove(uuid);
            return false;
        } else {
            buildEnabled.add(uuid);
            return true;
        }
    }

    public boolean hasBuild(UUID uuid) {
        return buildEnabled.contains(uuid);
    }

    /**
     * Check if a player is allowed to build (OP or has build enabled)
     */
    private boolean canBuild(Player player) {
        // Operators can always build
        if (player.isOp()) return true;
        // Players with hk.admin permission can also build
        if (player.hasPermission("hk.admin")) return true;
        return buildEnabled.contains(player.getUniqueId());
    }

    /**
     * Check if protections should be active
     */
    private boolean shouldProtect() {
        GameState state = plugin.getGameManager().getState();
        // Protect in all states except when game is not running
        return state != GameState.ENDED;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!shouldProtect()) return;
        if (canBuild(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!shouldProtect()) return;
        if (canBuild(event.getPlayer())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!shouldProtect()) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (canBuild(event.getPlayer())) return;
        
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR) {
            if (event.getItem() != null && event.getItem().getType().isBlock()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        
        GameState state = plugin.getGameManager().getState();
        
        // Always cancel fall damage in lobby and during game
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            if (state == GameState.WAITING || state == GameState.HIDING || state == GameState.SEEKING) {
                event.setCancelled(true);
                return;
            }
        }

        // Cancel saturation/food damage
        if (event.getCause() == EntityDamageEvent.DamageCause.STARVATION) {
            event.setCancelled(true);
            return;
        }

        // Cancel void damage in lobby
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            if (state == GameState.WAITING) {
                event.setCancelled(true);
                return;
            }
        }

        // Cancel fire damage
        if (event.getCause() == EntityDamageEvent.DamageCause.FIRE ||
            event.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK ||
            event.getCause() == EntityDamageEvent.DamageCause.LAVA) {
            if (state == GameState.WAITING || state == GameState.HIDING) {
                event.setCancelled(true);
                return;
            }
        }

        // Cancel drowning
        if (event.getCause() == EntityDamageEvent.DamageCause.DROWNING) {
            if (state == GameState.WAITING || state == GameState.HIDING) {
                event.setCancelled(true);
                return;
            }
        }

        // Cancel suffocation
        if (event.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION) {
            if (state == GameState.WAITING || state == GameState.HIDING) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        
        GameState state = plugin.getGameManager().getState();
        
        // Cancel PvP in waiting and hiding phase
        if (state == GameState.WAITING || state == GameState.HIDING) {
            if (event.getDamager() instanceof Player) {
                event.setCancelled(true);
                return;
            }
        }

        // Firework damage protection for hiders
        if (event.getDamager() instanceof Firework || 
            (event.getDamager() != null && event.getDamager().getType() == EntityType.FIREWORK_ROCKET)) {
            if (plugin.getFireworkManager().isFireworkImmune(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        
        GameState state = plugin.getGameManager().getState();
        
        // Always keep food full in lobby and during hiding phase
        if (state == GameState.WAITING || state == GameState.HIDING) {
            event.setCancelled(true);
            player.setFoodLevel(20);
            player.setSaturation(20f);
            return;
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        GameState state = plugin.getGameManager().getState();
        
        // Prevent dropping items in lobby
        if (state == GameState.WAITING || state == GameState.HIDING) {
            if (!event.getPlayer().isOp()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        GameState state = plugin.getGameManager().getState();
        
        // Prevent picking up items in lobby
        if (state == GameState.WAITING || state == GameState.HIDING) {
            if (!event.getPlayer().isOp()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        GameState state = plugin.getGameManager().getState();
        
        // Prevent swapping items in lobby
        if (state == GameState.WAITING || state == GameState.HIDING) {
            if (!canBuild(event.getPlayer())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        GameState state = plugin.getGameManager().getState();
        
        // Prevent interacting with entities in lobby (except for vehicles maybe)
        if (state == GameState.WAITING || state == GameState.HIDING) {
            if (!canBuild(event.getPlayer())) {
                // Allow interacting with players
                if (!(event.getRightClicked() instanceof Player)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerCommandSend(PlayerCommandSendEvent event) {
        Player player = event.getPlayer();
        GameState state = plugin.getGameManager().getState();
        String command = event.getCommand().toLowerCase();
        
        // Always block these commands for non-OPs
        List<String> alwaysBlocked = Arrays.asList("pl", "plugins", "version", "ver", "about", "help", "?");
        for (String blocked : alwaysBlocked) {
            if (command.equalsIgnoreCase(blocked) || command.equalsIgnoreCase("/" + blocked)) {
                if (!player.isOp() && !player.hasPermission("hk.admin")) {
                    event.setCancelled(true);
                    MessageUtil.sendPrefixed(player,
                            "<b><gradient:#FF0000:#FF4444>ᴛʜɪs ᴄᴏᴍᴍᴀɴᴅ ɪs ᴅɪsᴀʙʟᴇᴅ!</gradient></b>");
                    return;
                }
            }
        }
        
        // Block certain commands during game
        if (state == GameState.HIDING || state == GameState.SEEKING) {
            // Block commands that could break the game
            if (command.startsWith("/gamemode") || 
                command.startsWith("/give") || 
                command.startsWith("/effect") ||
                command.startsWith("/tp") ||
                command.startsWith("/teleport") ||
                command.startsWith("/summon") ||
                command.startsWith("/kill") ||
                command.startsWith("/kick")) {
                if (!player.isOp() && !player.hasPermission("hk.admin")) {
                    event.setCancelled(true);
                    MessageUtil.sendPrefixed(player,
                            "<b><gradient:#FF0000:#FF4444>ᴛʜɪs ᴄᴏᴍᴍᴀɴᴅ ɪs ᴅɪsᴀʙʟᴇᴅ ᴅᴜʀɪɴɢ ᴛʜᴇ ɢᴀᴍᴇ!</gradient></b>");
                }
            }
        }
    }
}
