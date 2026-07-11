package com.d4nger.lavarise.commands;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PlayerNameCommand implements CommandExecutor, TabCompleter {

    private final HIDEN_AND_KILL plugin;

    public PlayerNameCommand(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("hk.admin")) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<b><gradient:#FF0000:#FF0000>ʏᴏᴜ ᴅᴏɴ'ᴛ ʜᴀᴠᴇ ᴘᴇʀᴍɪssɪᴏɴ!</gradient></b>");
            }
            return true;
        }

        if (args.length == 0) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /playername <hidden|global|default> [on|off]</gradient>");
            }
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "hidden":
                return handleHiddenCommand(sender, args);
            case "global":
                return handleGlobalCommand(sender, args);
            case "default":
                return handleDefaultCommand(sender, args);
            default:
                if (sender instanceof Player p) {
                    MessageUtil.sendPrefixed(p,
                            "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /playername <hidden|global|default> [on|off]</gradient>");
                }
                return true;
        }
    }

    private boolean handleHiddenCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /playername hidden <on|off|toggle></gradient>");
            }
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command must be run as a player!");
            return true;
        }

        String action = args[1].toLowerCase();

        if (action.equals("toggle")) {
            boolean nowHidden = plugin.getNametagManager().togglePlayerNametag(player);
            String state = nowHidden ? "ʜɪᴅᴅᴇɴ" : "ᴠɪsɪʙʟᴇ";
            String color = nowHidden ? "#00FF11" : "#D3FF1C";
            MessageUtil.sendPrefixed(player,
                    "<b><gradient:" + color + ":" + color + ">ʏᴏᴜʀ ɴᴀᴍᴇᴛᴀɢ ɪs ɴᴏᴡ " + state + "!</gradient></b>");
            return true;
        }

        boolean hide = action.equals("on");

        if (hide) {
            plugin.getNametagManager().hidePlayerNametag(player);
            MessageUtil.sendPrefixed(player,
                    "<b><gradient:#00FF11:#1CFF22>ʏᴒᴜʀ ɴᴀᴍᴇᴛᴀɢ ɪs ɴᴏᴡ ʜɪᴅᴅᴇɴ!</gradient></b>");
        } else {
            plugin.getNametagManager().showPlayerNametag(player);
            MessageUtil.sendPrefixed(player,
                    "<b><gradient:#D3FF1C:#E3FF00>ʏᴒᴜʀ ɴᴀᴍᴇᴛᴀɢ ɪs ɴᴏᴡ ᴠɪsɪʙʟᴇ!</gradient></b>");
        }

        return true;
    }

    private boolean handleGlobalCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /playername global <on|off|toggle></gradient>");
            }
            return true;
        }

        String action = args[1].toLowerCase();
        boolean nowHidden;

        if (action.equals("toggle")) {
            nowHidden = !plugin.getNametagManager().isGlobalHide();
            plugin.getNametagManager().setGlobalHide(nowHidden);
        } else {
            nowHidden = action.equals("on");
            plugin.getNametagManager().setGlobalHide(nowHidden);
        }

        String state = nowHidden ? "ʜɪᴅᴅᴇɴ" : "ᴠɪsɪʙʟᴇ";
        String color = nowHidden ? "#00FF11" : "#D3FF1C";
        
        String message = plugin.getConfig().getString("messages.nametag-toggled",
                "<b><gradient:#D3FF1C:#E3FF00>ɴᴀᴍᴇᴛᴀɢ ʜɪᴅɪɴɢ: {state}</gradient></b>")
                .replace("{state}", state);
        
        if (sender instanceof Player p) {
            MessageUtil.sendPrefixed(p, message);
        } else {
            MessageUtil.broadcastRaw(message);
        }

        return true;
    }

    private boolean handleDefaultCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /playername default <on|off|toggle></gradient>");
            }
            return true;
        }

        String action = args[1].toLowerCase();
        boolean nowEnabled;

        if (action.equals("toggle")) {
            nowEnabled = !plugin.getNametagManager().isDefaultHideEnabled();
            plugin.getNametagManager().setDefaultHideEnabled(nowEnabled);
        } else {
            nowEnabled = action.equals("on");
            plugin.getNametagManager().setDefaultHideEnabled(nowEnabled);
        }

        String state = nowEnabled ? "ᴇɴᴀʙʟᴇᴅ" : "ᴅɪsᴀʙʟᴇᴅ";
        String color = nowEnabled ? "#00FF11" : "#FF4444";
        
        if (sender instanceof Player p) {
            MessageUtil.sendPrefixed(p,
                    "<b><gradient:" + color + ":" + color + ">ᴅᴇꜰᴀᴜʟᴛ ɴᴀᴍᴇᴛᴀɢ ʜɪᴅᴇ ɪs ɴᴏᴡ " + state + "!</gradient></b>");
        } else {
            String message = "<b><gradient:" + color + ":" + color + ">ᴅᴇꜰᴀᴜʟᴛ ɴᴀᴍᴇᴛᴀɢ ʜɪᴅᴇ ɪs ɴᴏᴡ " + state + "!</gradient></b>";
            MessageUtil.broadcastRaw(message);
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("hk.admin")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            return Arrays.asList("hidden", "global", "default").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            return Arrays.asList("on", "off", "toggle").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}
