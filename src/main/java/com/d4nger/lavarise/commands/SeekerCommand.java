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
import java.util.List;
import java.util.stream.Collectors;

public class SeekerCommand implements CommandExecutor, TabCompleter {

    private final HIDEN_AND_KILL plugin;

    public SeekerCommand(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("hk.admin")) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p, plugin.getConfig().getString("messages.no-permission",
                        "<b><gradient:#FF0000:#FF0000>ʏᴏᴜ ᴅᴏɴ'ᴛ ʜᴀᴠᴇ ᴘᴇʀᴍɪssɪᴏɴ!</gradient></b>"));
            }
            return true;
        }

        if (args.length < 2 || (!args[0].equalsIgnoreCase("add") && !args[0].equalsIgnoreCase("remove"))) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /seeker <add|remove> <player></gradient>");
            } else {
                sender.sendMessage("Usage: /seeker <add|remove> <player>");
            }
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p,
                        "<gradient:#FF0000:#FF4444>ᴘʟᴀʏᴇʀ ɴᴏᴛ ꜰᴏᴜɴᴅ!</gradient>");
            } else {
                sender.sendMessage("Player not found!");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("add")) {
            plugin.getGameManager().addSeeker(target.getUniqueId());

            String msg = plugin.getConfig().getString("messages.seeker-added",
                            "<b><gradient:#00FFFF:#5DF2FF>{player} ɪs ɴᴏᴡ ᴀ sᴇᴇᴋᴇʀ!</gradient></b>")
                    .replace("{player}", target.getName());

            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p, msg);
            } else {
                sender.sendMessage(msg);
            }

            MessageUtil.sendPrefixed(target,
                    "<b><gradient:#FF0000:#FF4444>ʏᴏᴜ ʜᴀᴠᴇ ʙᴇᴇɴ ᴀssɪɢɴᴇᴅ ᴀs ᴀ sᴇᴇᴋᴇʀ!</gradient></b>");

        } else {
            plugin.getGameManager().removeSeeker(target.getUniqueId());

            String msg = plugin.getConfig().getString("messages.seeker-removed",
                            "<b><gradient:#FF4444:#FF6666>{player} ʜᴀs ʙᴇᴇɴ ʀᴇᴍᴏᴠᴇᴅ ꜰʀᴏᴍ sᴇᴇᴋᴇʀs!</gradient></b>")
                    .replace("{player}", target.getName());

            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p, msg);
            } else {
                sender.sendMessage(msg);
            }

            MessageUtil.sendPrefixed(target,
                    "<b><gradient:#AAAAAA:#CCCCCC>ʏᴏᴜ ʜᴀᴠᴇ ʙᴇᴇɴ ʀᴇᴍᴏᴠᴇᴅ ꜰʀᴏᴍ sᴇᴇᴋᴇʀs!</gradient></b>");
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
            return List.of("add", "remove").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("add")) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("remove")) {
                return plugin.getGameManager().getDesignatedSeekers().stream()
                        .map(uuid -> Bukkit.getOfflinePlayer(uuid).getName())
                        .filter(name -> name != null && name.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        return new ArrayList<>();
    }
}