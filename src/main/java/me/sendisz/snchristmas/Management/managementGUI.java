package me.sendisz.snchristmas.Management;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Files.SQL.blockData;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ColorUtil;
import me.sendisz.snchristmas.Utils.ItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;

public class managementGUI {
    private final NamespacedKey actionKey = new NamespacedKey(SNChristmas.getPlugin(), "management-action");

    public void open(Player player) {
        int size = normalizeSize(SNChristmas.getPlugin().getConfig().getInt("management-gui.size", 45));
        String title = ColorUtil.color(SNChristmas.getPlugin().getConfig().getString("management-gui.title", "Christmas Management"));
        Inventory inventory = new ChristmasMenu(Kind.MANAGEMENT, size, title).getInventory();
        ConfigurationSection filler = SNChristmas.getPlugin().getConfig().getConfigurationSection("management-gui.fill-item");
        if (filler != null) {
            ItemStack fillItem = ItemFactory.build(filler, Material.GRAY_STAINED_GLASS_PANE, Map.of());
            for (int slot = 0; slot < size; slot++) inventory.setItem(slot, fillItem);
        }

        giftList[] gifts = SNChristmas.getPlugin().getGifts();
        Map<String, String> placeholders = Map.of(
                "%calendar_status%", status(SNChristmas.getPlugin().getConfig().getBoolean("calendar-enabled")),
                "%gifts_status%", status(SNChristmas.getPlugin().getConfig().getBoolean("gifts-enabled")),
                "%lights_status%", status(SNChristmas.getPlugin().getConfig().getBoolean("christmas-lights")),
                "%gift_count%", String.valueOf(gifts == null ? 0 : gifts.length),
                "%light_count%", String.valueOf(new blockData().loadBlocks().size()));
        ConfigurationSection buttons = SNChristmas.getPlugin().getConfig().getConfigurationSection("management-gui.buttons");
        if (buttons != null) {
            for (String action : buttons.getKeys(false)) {
                ConfigurationSection button = buttons.getConfigurationSection(action);
                if (button == null) continue;
                int slot = button.getInt("slot", -1);
                if (slot < 0 || slot >= size) continue;
                inventory.setItem(slot, tag(ItemFactory.build(button, Material.PAPER, placeholders), action));
            }
        }
        player.openInventory(inventory);
    }

    public boolean isTitle(String title) {
        return title.equals(ColorUtil.color(SNChristmas.getPlugin().getConfig().getString("management-gui.title", "Christmas Management")));
    }

    public String action(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(actionKey, PersistentDataType.STRING);
    }

    private ItemStack tag(ItemStack item, String action) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, action);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String status(boolean enabled) {
        return enabled
                ? SNChristmas.getPlugin().getConfig().getString("management-gui.status.enabled", "&aEnabled")
                : SNChristmas.getPlugin().getConfig().getString("management-gui.status.disabled", "&cDisabled");
    }

    private int normalizeSize(int requested) {
        int normalized = Math.max(9, Math.min(54, requested));
        return ((normalized + 8) / 9) * 9;
    }
}
