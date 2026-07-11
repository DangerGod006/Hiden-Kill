package com.d4nger.lavarise.commands;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import com.d4nger.lavarise.enums.GameState;
import com.d4nger.lavarise.util.MessageUtil;
import com.d4nger.lavarise.util.TimeUtil;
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

public class HKCommand implements CommandExecutor, TabCompleter {

    private final HIDEN_AND_KILL plugin;

    public HKCommand(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("hk.admin")) {
            if (sender instanceof Player p) {
                MessageUtil.sendPrefixed(p, plugin.getConfig().getString("messages.no-permission",
                        "<b><gradient:#FF0000:#FF0000>ʏᴒᴜ ᴅᴏɴ'ᴛ ʜᴀᴠᴇ ᴘᴇʀᴍɪssɪᴏɴ!</gradient></b>"));
            }
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start" -> handleStart(sender);
            case "reset" -> handleReset(sender);
            case "setlobby" -> handleSetLobby(sender);
            case "sethub" -> handleSetHub(sender);
            case "setpos" -> handleSetPos(sender, args);
            case "removepos" -> handleRemovePos(sender, args);
            case "listpos" -> handleListPos(sender);
            case "clearpos" -> handleClearPos(sender);
            case "wand" -> handleWand(sender);
            case "region" -> handleRegion(sender, args);
            case "timer" -> handleTimer(sender, args);
            case "timerover" -> handleTimerOver(sender);
            case "hidenametag" -> handleHideNametag(sender, args);
            case "build" -> handleBuild(sender, args);
            default -> sendHelp(sender);
        }

        return true;
    }

    private void handleStart(CommandSender sender) {
        if (plugin.getGameManager().getState() != GameState.WAITING) {
            sendMessage(sender, plugin.getConfig().getString("messages.already-running",
                    "<b><gradient:#FF0000:#FF4444>ɢᴀᴍᴇ ɪs ᴀʟʀᴇᴀᴅʏ ʀᴜɴɴɪɴɢ!</gradient></b>"));
            return;
        }

        if (plugin.getTeleportManager().getPositionCount() == 0) {
            sendMessage(sender, "<b><gradient:#FF0000:#FF4444>ɴᴏ sᴘᴀᴡɴ ᴘᴏsɪᴛɪᴏɴs sᴇᴛ! ᴜsᴇ /ʜᴋ sᴇᴛᴘᴏs <ᴀᴍᴏᴜɴᴛ>!</gradient></b>");
            return;
        }

        boolean started = plugin.getGameManager().startGame();
        if (!started) {
            sendMessage(sender, plugin.getConfig().getString("messages.not-enough-players",
                    "<b><gradient:#FF0000:#FF4444>ɴᴏᴛ ᴇɴᴏᴜɢʜ ᴘʟᴀʏᴇʀs ᴏʀ ɴᴏ sᴇᴇᴋᴇʀs sᴇᴛ!</gradient></b>"));
        }
    }

    private void handleReset(CommandSender sender) {
        plugin.getGameManager().resetGame();
    }

    private void handleSetLobby(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        plugin.getGameManager().setLobbyLocation(player.getLocation());
        MessageUtil.sendPrefixed(player, plugin.getConfig().getString("messages.lobby-set",
                "<b><gradient:#00FFFF:#5DF2FF>sᴇᴇᴋᴇʀ ʟᴏʙʙʏ ʟᴏᴄᴀᴛɪᴏɴ sᴇᴛ!</gradient></b>"));
    }

    private void handleSetHub(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        plugin.getRegionManager().setHubLocation(player.getLocation());
        sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ Hᴜʙ ʟᴏᴄᴀᴛɪᴏɴ sᴇᴛ!</gradient></b>");
    }

    private void handleSetPos(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        if (args.length < 2) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /ʜᴋ sᴇᴛᴘᴏs <ᴀᴍᴏᴜɴᴛ> (ᴇ.ɢ., 10, 20, 50)</gradient>");
            return;
        }

        try {
            int amount = Integer.parseInt(args[1]);
            if (amount <= 0) {
                sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴘʟᴇᴀsᴇ ᴇɴᴛᴇʀ ᴀ ᴘᴏsɪᴛɪᴠᴇ ɴᴜᴍʙᴇʀ!</gradient>");
                return;
            }

            plugin.getTeleportManager().addPositions(amount);
            sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ ᴀᴅᴅᴇᴅ " + amount + " sᴘᴀᴡɴ ᴘᴏsɪᴛɪᴏɴs!</gradient></b>");
        } catch (NumberFormatException e) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ɪɴᴠᴀʟɪᴅ ɴᴜᴍʙᴇʀ! ᴜsᴇ: /ʜᴋ sᴇᴛᴘᴏs 10</gradient>");
        }
    }

    private void handleRemovePos(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /ʜᴋ ʀᴇᴍᴏᴠᴇᴘᴏs <ɪɴᴅᴇˣ> (ᴇ.ɢ., 0, 1, 2)</gradient>");
            return;
        }

        try {
            int index = Integer.parseInt(args[1]);
            if (index < 0 || index >= plugin.getTeleportManager().getPositionCount()) {
                sendMessage(sender, "<gradient:#FF0000:#FF4444>ɪɴᴠᴀʟɪᴅ ɪɴᴅᴇˣ! ᴜsᴇ /ʜᴋ ʟɪsᴛᴘᴏs ᴛᴏ sᴇᴇ ᴀᴠᴀɪʟᴀʙʟᴇ ᴘᴏsɪᴛɪᴏɴs</gradient>");
                return;
            }

            plugin.getTeleportManager().removePosition(index);
            sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ ʀᴇᴍᴏᴠᴇᴅ sᴘᴀᴡɴ ᴘᴏsɪᴛɪᴏɴ #" + index + "!</gradient></b>");
        } catch (NumberFormatException e) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ɪɴᴠᴀʟɪᴅ ɪɴᴅᴇˣ! ᴜsᴇ: /ʜᴋ ʀᴇᴍᴏᴠᴇᴘᴏs 0</gradient>");
        }
    }

    private void handleListPos(CommandSender sender) {
        List<org.bukkit.Location> positions = plugin.getTeleportManager().getAllPositions();
        if (positions.isEmpty()) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ɴᴏ sᴘᴀᴡɴ ᴘᴏsɪᴛɪᴏɴs sᴇᴛ!</gradient>");
            return;
        }

        sendMessage(sender, "<b><gradient:#1CFFDA:#00FFD6>━━━ Sᴘᴀᴡɴ Pᴏsɪᴛɪᴏɴs (" + positions.size() + ") ━━━</gradient></b>");
        for (int i = 0; i < positions.size(); i++) {
            org.bukkit.Location loc = positions.get(i);
            String world = loc.getWorld() != null ? loc.getWorld().getName() : "unknown";
            String coords = String.format("%.1f, %.1f, %.1f", loc.getX(), loc.getY(), loc.getZ());
            sendMessage(sender, "<gradient:#00FFFF:#5DF2FF>#" + i + "</gradient> <dark_gray>»</dark_gray> <gradient:#AAAAAA:#CCCCCC>" + world + " at " + coords);
        }
    }

    private void handleClearPos(CommandSender sender) {
        plugin.getTeleportManager().clearAllPositions();
        sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ ᴄʟᴇᴀʀᴇᴅ ᴀʟʟ sᴘᴀᴡɴ ᴘᴏsɪᴛɪᴏɴs!</gradient></b>");
    }

    private void handleWand(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players!");
            return;
        }

        plugin.getRegionManager().giveWand(player);
        sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ Wᴀɴᴅ ɢɪᴠᴇɴ! ʀɪɢʜᴛ ᴄʟɪᴄᴋ ᴛᴏ sᴇᴛ ᴘᴏs 1, ʟᴇꜰᴛ ᴄʟɪᴄᴋ ᴛᴏ sᴇᴛ ᴘᴏs 2</gradient></b>");
    }

    private void handleRegion(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, plugin.getRegionManager().getRegionInfo());
            return;
        }

        switch (args[1].toLowerCase()) {
            case "info":
                sendMessage(sender, plugin.getRegionManager().getRegionInfo());
                break;
            case "start":
                plugin.getRegionManager().startChecking();
                sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ ʀᴇɢɪᴏɴ ᴄʜᴇᴄᴋ sᴛᴀʀᴛᴇᴅ! ᴘʟᴀʏᴇʀs ᴄᴀɴ'ᴛ ʟᴇᴀᴠᴇ ᴛʜᴇ ʀᴇɢɪᴏɴ</gradient></b>");
                break;
            case "stop":
                plugin.getRegionManager().stopChecking();
                sendMessage(sender, "<b><gradient:#00FF11:#1CFF22>✓ ʀᴇɢɪᴏɴ ᴄʜᴇᴄᴋ sᴛᴏᴘᴘᴇᴅ!</gradient></b>");
                break;
            default:
                sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /ʜᴋ ʀᴇɢɪᴏɴ <ɪɴꜰᴏ|sᴛᴀʀᴛ|sᴛᴏᴘ></gradient>");
        }
    }

    private void handleTimer(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /ʜᴋ ᴛɪᴍᴇʀ <ᴛɪᴍᴇ> (ᴇ.ɢ., 30s, 5ᴍ, 1ʜ)</gradient>");
            return;
        }

        int seconds = TimeUtil.parseTime(args[1]);
        if (seconds <= 0) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ɪɴᴠᴀʟɪᴅ ᴛɪᴍᴇ ꜰᴏʀᴍᴀᴛ! ᴜsᴇ: 30s, 5ᴍ, 1ʜ</gradient>");
            return;
        }

        plugin.getTimerManager().setTimer(seconds);
        String msg = plugin.getConfig().getString("messages.timer-set",
                        "<b><gradient:#D3FF1C:#E3FF00>ᴛɪᴍᴇʀ sᴇᴛ ᴛᴏ {time}!</gradient></b>")
                .replace("{time}", TimeUtil.formatTime(seconds));
        sendMessage(sender, msg);
    }

    private void handleTimerOver(CommandSender sender) {
        if (plugin.getGameManager().getState() != GameState.HIDING) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ɢᴀᴍᴇ ɪs ɴᴏᴛ ɪɴ ʜɪᴅɪɴɢ ᴘʜᴀsᴇ!</gradient>");
            return;
        }

        plugin.getTimerManager().forceTimer(10);
        sendMessage(sender, "<b><gradient:#D3FF1C:#E3FF00>ᴛɪᴍᴇʀ ꜰᴏʀᴄᴇᴅ ᴛᴏ 10 sᴇᴄᴒɴᴅs!</gradient></b>");
    }

    private void handleHideNametag(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /ʜᴋ ʜɪᴅᴇɴᴀᴍᴇᴛᴀɢ <ᴏɴ|ᴏꜰꜰ></gradient>");
            return;
        }

        boolean hide = args[1].equalsIgnoreCase("on");
        plugin.getGameManager().setNametagHideEnabled(hide);

        if (plugin.getGameManager().getState() != GameState.WAITING) {
            if (hide) {
                plugin.getNametagManager().setGlobalHide(true);
            } else {
                plugin.getNametagManager().setGlobalHide(false);
            }
        }

        String stateStr = hide ?
                "<gradient:#00FF11:#1CFF22>ᴏɴ</gradient>" :
                "<gradient:#FF0000:#FF4444>ᴏꜰꜰ</gradient>";

        String msg = plugin.getConfig().getString("messages.nametag-toggled",
                        "<b><gradient:#D3FF1C:#E3FF00>ɴᴀᴍᴇᴛᴀɢ ʜɪᴅɪɴɢ: {state}</gradient></b>")
                .replace("{state}", stateStr);
        sendMessage(sender, msg);
    }

    private void handleBuild(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴜsᴀɢᴇ: /ʜᴋ ʙᴜɪʟᴅ <ᴘʟᴀʏᴇʀ></gradient>");
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sendMessage(sender, "<gradient:#FF0000:#FF4444>ᴘʟᴀʏᴇʀ ɴᴏᴛ ꜰᴏᴜɴᴅ!</gradient>");
            return;
        }

        boolean enabled = plugin.getProtectionListener().toggleBuild(target.getUniqueId());

        String stateStr = enabled
                ? "<gradient:#00FF11:#1CFF22>ᴏɴ</gradient>"
                : "<gradient:#FF0000:#FF4444>ᴏꜰꜰ</gradient>";

        sendMessage(sender, "<b><gradient:#D3FF1C:#E3FF00>" + target.getName() + " ʙᴜɪʟᴅ ᴍᴏᴅᴇ: " + stateStr + "</gradient></b>");
        MessageUtil.sendPrefixed(target, "<b><gradient:#D3FF1C:#E3FF00>ʙᴜɪʟᴅ ᴍᴏᴅᴇ: " + stateStr + "</gradient></b>");
    }

    private void sendHelp(CommandSender sender) {
        String[] help = {
                "",
                "<b><gradient:#1CFFDA:#00FFD6>━━━ HIDEN_AND_KILL ᴄᴒᴍᴍᴀɴᴅs ━━━</gradient></b>",
                "",
                "<gradient:#00FFFF:#5DF2FF>/hk start</gradient> <dark_gray>» <gray>sᴛᴀʀᴛ ᴛʜᴇ ɢᴀᴍᴇ (ᴡɪᴛʜ ᴛᴇʟᴇᴘᴏʀᴛ)</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk reset</gradient> <dark_gray>» <gray>ʀᴇsᴇᴛ ᴇᴠᴇʀʏᴛʜɪɴɢ",
                "<gradient:#00FFFF:#5DF2FF>/hk setlobby</gradient> <dark_gray>» <gray>sᴇᴛ sᴇᴇᴋᴇʀ ʟᴏʙʙʏ",
                "<gradient:#00FFFF:#5DF2FF>/hk sethub</gradient> <dark_gray>» <gray>sᴇᴛ ʜᴜʙ ʟᴏᴄᴀᴛɪᴏɴ (ᴘʟᴀʏᴇʀs sᴛᴀʏ ʜᴇʀᴇ)</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk wand</gradient> <dark_gray>» <gray>ɢᴇᴛ ᴡᴀɴᴅ ᴛᴏ sᴇᴛ ʀᴇɢɪᴏɴ</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk region <info|start|stop></gradient> <dark_gray>» <gray>ᴍᴀɴᴀɢᴇ ʀᴇɢɪᴏɴ ᴄʜᴇᴄᴋ</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk setpos <amount></gradient> <dark_gray>» <gray>sᴇᴛ sᴘᴀᴡɴ ᴘᴒsɪᴛɪᴏɴs</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk removepos <index></gradient> <dark_gray>» <gray>ʀᴇᴍᴏᴠᴇ sᴘᴀᴡɴ ᴘᴒsɪᴛɪᴏɴ</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk listpos</gradient> <dark_gray>» <gray>ʟɪsᴛ ᴀʟʟ sᴘᴀᴡɴ ᴘᴒsɪᴛɪᴏɴs</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk clearpos</gradient> <dark_gray>» <gray>ᴄʟᴇᴀʀ ᴀʟʟ sᴘᴀᴡɴ ᴘᴒsɪᴛɪᴏɴs</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk timer <time></gradient> <dark_gray>» <gray>sᴇᴛ ʜɪᴅᴇ ᴛɪᴍᴇ</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk timerover</gradient> <dark_gray>» <gray>ꜰᴏʀᴄᴇ 10s ᴛɪᴍᴇʀ</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk hidenametag <on|off></gradient> <dark_gray>» <gray>ᴛᴒɢɢʟᴇ ɴᴀᴍᴇᴛᴀɢ ʜɪᴅɪɴɢ</gray>",
                "<gradient:#00FFFF:#5DF2FF>/hk build <player></gradient> <dark_gray>» <gray>ᴛᴒɢɢʟᴇ ʙᴜɪʟᴅ ᴍᴒᴅᴇ</gray>",
                "",
                "<b><gradient:#1CFFDA:#00FFD6>━━━━━━━━━━━━━━━━━━━━━━━━━━━</gradient></b>"
        };

        for (String line : help) {
            if (sender instanceof Player p) {
                p.sendMessage(MessageUtil.parse(line));
            } else {
                sender.sendMessage(line);
            }
        }
    }

    private void sendMessage(CommandSender sender, String message) {
        if (sender instanceof Player p) {
            MessageUtil.sendPrefixed(p, message);
        } else {
            sender.sendMessage(message);
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("hk.admin")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            List<String> subs = Arrays.asList("start", "reset", "setlobby", "sethub", "setpos", "removepos", "listpos", "clearpos", "wand", "region", "timer", "timerover", "hidenametag", "build");
            return subs.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("build")) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("hidenametag")) {
                return Arrays.asList("on", "off").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("setpos") || args[0].equalsIgnoreCase("removepos")) {
                return Arrays.asList("1", "5", "10", "20", "50");
            }
            if (args[0].equalsIgnoreCase("region")) {
                return Arrays.asList("info", "start", "stop").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("timer")) {
                return Arrays.asList("30s", "1m", "5m", "10m", "1h");
            }
        }

        return new ArrayList<>();
    }
}
