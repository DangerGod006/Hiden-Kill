package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RegionManager {

    private final HIDEN_AND_KILL plugin;
    private Location hubLocation;
    private Location pos1;
    private Location pos2;
    private boolean regionSet;
    private BukkitTask checkTask;
    private final Map<UUID, ItemStack> wandItems;

    public RegionManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.wandItems = new ConcurrentHashMap<>();
        this.regionSet = false;
        loadConfig();
    }

    private void loadConfig() {
        if (plugin.getConfig().contains("hub.x")) {
            String worldName = plugin.getConfig().getString("hub.world", "world");
            double x = plugin.getConfig().getDouble("hub.x");
            double y = plugin.getConfig().getDouble("hub.y");
            double z = plugin.getConfig().getDouble("hub.z");
            float yaw = (float) plugin.getConfig().getDouble("hub.yaw", 0);
            float pitch = (float) plugin.getConfig().getDouble("hub.pitch", 0);
            hubLocation = new Location(Bukkit.getWorld(worldName), x, y, z, yaw, pitch);
        }

        if (plugin.getConfig().contains("region.pos1.x")) {
            String worldName = plugin.getConfig().getString("region.pos1.world", "world");
            double x = plugin.getConfig().getDouble("region.pos1.x");
            double y = plugin.getConfig().getDouble("region.pos1.y");
            double z = plugin.getConfig().getDouble("region.pos1.z");
            pos1 = new Location(Bukkit.getWorld(worldName), x, y, z);
        }

        if (plugin.getConfig().contains("region.pos2.x")) {
            String worldName = plugin.getConfig().getString("region.pos2.world", "world");
            double x = plugin.getConfig().getDouble("region.pos2.x");
            double y = plugin.getConfig().getDouble("region.pos2.y");
            double z = plugin.getConfig().getDouble("region.pos2.z");
            pos2 = new Location(Bukkit.getWorld(worldName), x, y, z);
        }

        if (pos1 != null && pos2 != null) {
            regionSet = true;
        }
    }

    public void saveConfig() {
        if (hubLocation != null) {
            plugin.getConfig().set("hub.world", hubLocation.getWorld().getName());
            plugin.getConfig().set("hub.x", hubLocation.getX());
            plugin.getConfig().set("hub.y", hubLocation.getY());
            plugin.getConfig().set("hub.z", hubLocation.getZ());
            plugin.getConfig().set("hub.yaw", hubLocation.getYaw());
            plugin.getConfig().set("hub.pitch", hubLocation.getPitch());
        }

        if (pos1 != null) {
            plugin.getConfig().set("region.pos1.world", pos1.getWorld().getName());
            plugin.getConfig().set("region.pos1.x", pos1.getX());
            plugin.getConfig().set("region.pos1.y", pos1.getY());
            plugin.getConfig().set("region.pos1.z", pos1.getZ());
        }

        if (pos2 != null) {
            plugin.getConfig().set("region.pos2.world", pos2.getWorld().getName());
            plugin.getConfig().set("region.pos2.x", pos2.getX());
            plugin.getConfig().set("region.pos2.y", pos2.getY());
            plugin.getConfig().set("region.pos2.z", pos2.getZ());
        }

        plugin.saveConfig();
    }

    public ItemStack getWand() {
        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = wand.getItemMeta();
        meta.displayName(net.kyori.adventure.text.Component.text(
                "<b><gradient:#1CFFDA:#00FFD6>HIDEN_AND_KILL Wand</gradient></b>",
                net.kyori.adventure.text.TextComponent::fromLegacyText
        ).asComponent());
        meta.lore(Arrays.asList(
                net.kyori.adventure.text.Component.text(
                        "<gradient:#AAAAAA:#CCCCCC>ʟᴇꜰᴛ ᴄʟɪᴄᴋ ᴛᴏ sᴇᴛ ᴘᴏsɪᴛɪᴏɴ 1",
                        net.kyori.adventure.text.TextComponent::fromLegacyText
                ).asComponent(),
                net.kyori.adventure.text.Component.text(
                        "<gradient:#AAAAAA:#CCCCCC>ʀɪɢʜᴛ ᴄʟɪᴄᴋ ᴛᴏ sᴇᴛ ᴘᴏsɪᴛɪᴏɴ 2",
                        net.kyori.adventure.text.TextComponent::fromLegacyText
                ).asComponent()
        ));
        wand.setItemMeta(meta);
        return wand;
    }

    public void giveWand(Player player) {
        ItemStack wand = getWand();
        wandItems.put(player.getUniqueId(), wand);
        player.getInventory().addItem(wand);
    }

    public boolean isWand(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) return false;
        return meta.displayName() != null && 
               (meta.displayName().toString().contains("Wand") || 
                meta.displayName().toString().contains("wand"));
    }

    public void setHubLocation(Location location) {
        this.hubLocation = location;
        saveConfig();
    }

    public void setPos1(Location location) {
        this.pos1 = location;
        regionSet = pos2 != null;
        saveConfig();
    }

    public void setPos2(Location location) {
        this.pos2 = location;
        regionSet = pos1 != null;
        saveConfig();
    }

    public Location getHubLocation() {
        return hubLocation;
    }

    public Location getPos1() {
        return pos1;
    }

    public Location getPos2() {
        return pos2;
    }

    public boolean isRegionSet() {
        return regionSet && pos1 != null && pos2 != null;
    }

    public boolean isInRegion(Location location) {
        if (!regionSet || pos1 == null || pos2 == null) return false;
        
        double minX = Math.min(pos1.getX(), pos2.getX());
        double maxX = Math.max(pos1.getX(), pos2.getX());
        double minY = Math.min(pos1.getY(), pos2.getY());
        double maxY = Math.max(pos1.getY(), pos2.getY());
        double minZ = Math.min(pos1.getZ(), pos2.getZ());
        double maxZ = Math.max(pos1.getZ(), pos2.getZ());
        
        return location.getX() >= minX && location.getX() <= maxX &&
               location.getY() >= minY && location.getY() <= maxY &&
               location.getZ() >= minZ && location.getZ() <= maxZ;
    }

    public void startChecking() {
        stopChecking();
        checkTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (plugin.getGameManager().getState() != com.d4nger.lavarise.enums.GameState.WAITING) {
                return;
            }
            
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isOp() || player.hasPermission("hk.admin")) continue;
                
                if (!isInRegion(player.getLocation())) {
                    if (hubLocation != null) {
                        player.teleport(hubLocation);
                    }
                }
            }
        }, 0L, 20L);
    }

    public void stopChecking() {
        if (checkTask != null) {
            checkTask.cancel();
            checkTask = null;
        }
    }

    public void cleanup() {
        stopChecking();
        wandItems.clear();
    }

    public String getRegionInfo() {
        if (!regionSet || pos1 == null || pos2 == null) {
            return "<gradient:#FF0000:#FF4444>ʀᴇɢɪᴏɴ ɴᴏᴛ sᴇᴛ! ᴜsᴇ /ʜᴋ ᴡᴀɴᴅ ᴛᴏ sᴇᴛ ᴘᴏsɪᴛɪᴏɴs</gradient>";
        }
        
        String world = pos1.getWorld() != null ? pos1.getWorld().getName() : "unknown";
        String coords = String.format("%.1f, %.1f, %.1f", pos1.getX(), pos1.getY(), pos1.getZ());
        String coords2 = String.format("%.1f, %.1f, %.1f", pos2.getX(), pos2.getY(), pos2.getZ());
        
        return "<gradient:#00FF11:#1CFF22>ʀᴇɢɪᴏɴ sᴇᴛ:</gradient>\n" +
               "<gradient:#AAAAAA:#CCCCCC>ᴘᴏs 1:</gradient> <gradient:#00FFFF:#5DF2FF>" + world + " at " + coords + "</gradient>\n" +
               "<gradient:#AAAAAA:#CCCCCC>ᴘᴏs 2:</gradient> <gradient:#00FFFF:#5DF2FF>" + world + " at " + coords2 + "</gradient>";
    }
}
