package me.sendisz.snchristmas.Utils;

import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ItemFactory {
    private ItemFactory() {
    }

    public static ItemStack build(ConfigurationSection section, Material fallback, Map<String, String> placeholders) {
        if (section == null) return new ItemStack(fallback);
        Material material = parseMaterial(section.getString("material", section.getString("item")), fallback);
        int amount = Math.max(1, Math.min(material.getMaxStackSize(), section.getInt("amount", 1)));
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        String name = section.getString("name", section.getString("title"));
        if (name != null) meta.setDisplayName(ColorUtil.color(replace(name, placeholders)));
        if (section.isList("lore")) {
            List<String> lore = new ArrayList<>();
            for (String line : section.getStringList("lore")) lore.add(ColorUtil.color(replace(line, placeholders)));
            meta.setLore(lore);
        }
        if (section.contains("custom-model-data")) meta.setCustomModelData(section.getInt("custom-model-data"));
        meta.setUnbreakable(section.getBoolean("unbreakable", false));

        for (String flagName : section.getStringList("item-flags")) {
            try {
                meta.addItemFlags(ItemFlag.valueOf(flagName.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException exception) {
                SNChristmas.getPlugin().getLogger().warning("Invalid item flag '" + flagName + "'.");
            }
        }

        ConfigurationSection enchantments = section.getConfigurationSection("enchantments");
        if (enchantments != null) {
            for (String enchantmentName : enchantments.getKeys(false)) {
                Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(enchantmentName.toLowerCase(Locale.ROOT)));
                if (enchantment == null) {
                    SNChristmas.getPlugin().getLogger().warning("Invalid enchantment '" + enchantmentName + "'.");
                    continue;
                }
                meta.addEnchant(enchantment, enchantments.getInt(enchantmentName, 1), true);
            }
        }
        if (section.getBoolean("glow", false)) {
            meta.addEnchant(Enchantment.LUCK, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        if (meta instanceof SkullMeta skullMeta && section.isString("player-head")) {
            skullMeta.setOwner(replace(section.getString("player-head", ""), placeholders));
        }
        item.setItemMeta(meta);
        return item;
    }

    public static Material parseMaterial(String input, Material fallback) {
        if (input == null || input.isBlank()) return fallback;
        Material material = Material.matchMaterial(input);
        if (material == null) {
            SNChristmas.getPlugin().getLogger().warning("Invalid material '" + input + "'; using " + fallback + ".");
            return fallback;
        }
        return material;
    }

    private static String replace(String input, Map<String, String> placeholders) {
        String output = input;
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) output = output.replace(entry.getKey(), entry.getValue());
        }
        return output;
    }
}
