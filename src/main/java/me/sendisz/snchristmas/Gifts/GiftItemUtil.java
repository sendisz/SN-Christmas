package me.sendisz.snchristmas.Gifts;

import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class GiftItemUtil {
    private GiftItemUtil() {
    }

    public static ItemStack tag(ItemStack source, String giftName, int amount) {
        ItemStack item = source.clone();
        item.setAmount(Math.max(1, Math.min(item.getMaxStackSize(), amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(key(), PersistentDataType.STRING, giftName.toLowerCase());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static String getGiftName(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(key(), PersistentDataType.STRING);
    }

    private static NamespacedKey key() {
        return new NamespacedKey(SNChristmas.getPlugin(), "gift-name");
    }
}
