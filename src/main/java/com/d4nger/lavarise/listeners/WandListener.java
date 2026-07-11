package com.d4nger.lavarise.listeners;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.managers.RegionManager;
import com.d4nger.lavarise.util.MessageUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class WandListener implements Listener {

    private final HIDEN_AND_KILL plugin;
    private final RegionManager regionManager;

    public WandListener(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.regionManager = plugin.getRegionManager();
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        
        // Only handle right-click with wand
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;
        
        ItemStack item = event.getItem();
        if (item == null) return;
        
        // Check if this is the wand
        if (!regionManager.isWand(item)) return;
        
        // Prevent using the wand
        event.setCancelled(true);
        
        // Get clicked block location or player location
        Location location;
        if (event.getClickedBlock() != null) {
            location = event.getClickedBlock().getLocation().add(0.5, 0.5, 0.5);
        } else {
            location = player.getLocation();
        }
        
        // Set position 1 or 2
        if (regionManager.getPos1() == null) {
            // Set pos1
            regionManager.setPos1(location);
            MessageUtil.sendPrefixed(player, 
                    "<b><gradient:#00FF11:#1CFF22>✓ ᴘᴏs 1 sᴇᴛ ᴀᴛ " + formatLocation(location) + "</gradient></b>");
        } else if (regionManager.getPos2() == null) {
            // Set pos2
            regionManager.setPos2(location);
            MessageUtil.sendPrefixed(player, 
                    "<b><gradient:#00FF11:#1CFF22>✓ ᴘᴏs 2 sᴇᴛ ᴀᴛ " + formatLocation(location) + "</gradient></b>");
            MessageUtil.sendPrefixed(player, 
                    "<b><gradient:#00FF11:#1CFF22>✓ ʀᴇɢɪᴏɴ ɴᴏᴡ sᴇᴛ! ᴜsᴇ /ʜᴋ ʀᴇɢɪᴏɴ sᴛᴀʀᴛ ᴛᴏ ᴇɴᴀʙʟᴇ ᴄʜᴇᴄᴋ</gradient></b>");
        } else {
            // Reset both positions
            regionManager.setPos1(location);
            regionManager.setPos2(null);
            MessageUtil.sendPrefixed(player, 
                    "<b><gradient:#00FF11:#1CFF22>✓ ᴘᴏs 1 ʀᴇsᴇᴛ ᴀᴛ " + formatLocation(location) + "</gradient></b>");
        }
    }

    private String formatLocation(Location loc) {
        if (loc == null || loc.getWorld() == null) return "unknown";
        return String.format("%.1f, %.1f, %.1f ᴛᴏ %s", 
                loc.getX(), loc.getY(), loc.getZ(), 
                loc.getWorld().getName());
    }
}
