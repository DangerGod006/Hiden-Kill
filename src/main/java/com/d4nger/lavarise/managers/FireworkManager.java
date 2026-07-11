package com.d4nger.lavarise.managers;

import com.d4nger.lavarise.HIDEN_AND_KILL;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FireworkManager {

    private final HIDEN_AND_KILL plugin;
    private final Random random;
    private final Set<UUID> fireworkImmune;
    private int stackSize;
    private int typesCount;

    private static final Color[] COLORS = {
            Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW,
            Color.PURPLE, Color.ORANGE, Color.AQUA, Color.FUCHSIA,
            Color.LIME, Color.WHITE, Color.TEAL, Color.MAROON,
            Color.NAVY, Color.OLIVE, Color.SILVER
    };

    private static final FireworkEffect.Type[] EFFECT_TYPES = {
            FireworkEffect.Type.BURST,
            FireworkEffect.Type.STAR,
            FireworkEffect.Type.CREEPER,
            FireworkEffect.Type.BALL,
            FireworkEffect.Type.BALL_LARGE
    };

    public FireworkManager(HIDEN_AND_KILL plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.fireworkImmune = ConcurrentHashMap.newKeySet();
        loadConfig();
    }

    private void loadConfig() {
        stackSize = plugin.getConfig().getInt("firework.stack-size", 64);
        typesCount = plugin.getConfig().getInt("firework.types-count", 5);
    }

    public void giveFireworks(Player player) {
        fireworkImmune.add(player.getUniqueId());

        List<ItemStack> fireworks = createFireworkSet();
        for (ItemStack fw : fireworks) {
            player.getInventory().addItem(fw);
        }
    }

    private List<ItemStack> createFireworkSet() {
        List<ItemStack> fireworks = new ArrayList<>();

        for (int i = 0; i < typesCount; i++) {
            ItemStack firework = new ItemStack(Material.FIREWORK_ROCKET, stackSize);
            FireworkMeta meta = (FireworkMeta) firework.getItemMeta();

            // Random colors
            Color primary = COLORS[random.nextInt(COLORS.length)];
            Color secondary = COLORS[random.nextInt(COLORS.length)];
            Color fade = COLORS[random.nextInt(COLORS.length)];

            // Random effect type
            FireworkEffect.Type type = EFFECT_TYPES[i % EFFECT_TYPES.length];

            FireworkEffect effect = FireworkEffect.builder()
                    .with(type)
                    .withColor(primary, secondary)
                    .withFade(fade)
                    .trail(random.nextBoolean())
                    .flicker(random.nextBoolean())
                    .build();

            meta.addEffect(effect);
            meta.setPower(random.nextInt(2) + 1);

            // Custom display name
            String[] names = {
                    "§c§lᴇxᴘʟᴏsɪᴠᴇ ʙᴜʀsᴛ",
                    "§b§lsᴛᴀʀ sʜᴏᴡᴇʀ",
                    "§a§lᴄʀᴇᴇᴘᴇʀ ʙᴏᴏᴍ",
                    "§e§lᴛʀᴀɪʟ ʙʟᴀᴢᴇ",
                    "§d§lʀᴀɪɴʙᴏᴡ ʙᴀʟʟ"
            };
            meta.setDisplayName(names[i % names.length]);

            firework.setItemMeta(meta);
            fireworks.add(firework);
        }

        return fireworks;
    }

    public boolean isFireworkImmune(UUID uuid) {
        return fireworkImmune.contains(uuid);
    }

    public void addImmune(UUID uuid) {
        fireworkImmune.add(uuid);
    }

    public void removeImmune(UUID uuid) {
        fireworkImmune.remove(uuid);
    }

    public void clearAll() {
        fireworkImmune.clear();
    }
}