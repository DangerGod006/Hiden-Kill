package com.d4nger.lavarise.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class MessageUtil {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    public static final String PREFIX = "<b><gradient:#FF0000:#FF1F00>ʜɪᴅᴇ ᴀɴᴅ sᴇᴇᴋ</gradient></b>";

    public static Component parse(String message) {
        return MINI.deserialize(message);
    }

    public static Component prefixed(String message) {
        return parse(PREFIX + " <dark_gray>» <reset>" + message);
    }

    public static void sendPrefixed(Player player, String message) {
        player.sendMessage(prefixed(message));
    }

    public static void broadcast(String message) {
        Component comp = prefixed(message);
        Bukkit.getServer().sendMessage(comp);
    }

    public static void broadcastRaw(String message) {
        Component comp = parse(message);
        Bukkit.getServer().sendMessage(comp);
    }

    public static void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.showTitle(net.kyori.adventure.title.Title.title(
                parse(title),
                parse(subtitle),
                net.kyori.adventure.title.Title.Times.times(
                        java.time.Duration.ofMillis(fadeIn * 50L),
                        java.time.Duration.ofMillis(stay * 50L),
                        java.time.Duration.ofMillis(fadeOut * 50L)
                )
        ));
    }

    public static void sendActionBar(Player player, String message) {
        player.sendActionBar(parse(message));
    }

    public static String getColorForTime(int seconds) {
        if (seconds <= 5) {
            return "#FF0000";
        }
        if (seconds <= 15) {
            return "#FF4400";
        }
        if (seconds <= 30) {
            return "#FFAA00";
        }
        if (seconds <= 60) {
            return "#FFFF00";
        }
        return "#00FF11";
    }

    public static String getGradientForTime(int seconds) {
        if (seconds <= 5) {
            return "<gradient:#FF0000:#FF4444>";
        }
        if (seconds <= 15) {
            return "<gradient:#FF4400:#FF6600>";
        }
        if (seconds <= 30) {
            return "<gradient:#FFAA00:#FFCC00>";
        }
        if (seconds <= 60) {
            return "<gradient:#D3FF1C:#E3FF00>";
        }
        return "<gradient:#00FF11:#1CFF22>";
    }
}