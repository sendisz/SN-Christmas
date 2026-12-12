package me.sendisz.snchristmas.Lights;

import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;

public class createEditor {
    private final NamespacedKey toolKey = new NamespacedKey(SNChristmas.getPlugin(), "editor-tool");

    public ItemStack getItem(){
        return tag(ItemFactory.build(SNChristmas.getPlugin().getConfig().getConfigurationSection("editor-item"), Material.STICK, Map.of()), "lights");
    }

    public ItemStack getTeleporter(){
        return tag(ItemFactory.build(SNChristmas.getPlugin().getConfig().getConfigurationSection("teleporter"), Material.CLOCK, Map.of()), "teleporter");
    }

    public boolean isTool(ItemStack item, String type) {
        if (item == null || !item.hasItemMeta()) return false;
        return type.equals(item.getItemMeta().getPersistentDataContainer().get(toolKey, PersistentDataType.STRING));
    }

    private ItemStack tag(ItemStack item, String type) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(toolKey, PersistentDataType.STRING, type);
            item.setItemMeta(meta);
        }
        return item;
    }
}
