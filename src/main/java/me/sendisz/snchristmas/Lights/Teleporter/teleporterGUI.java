package me.sendisz.snchristmas.Lights.Teleporter;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Files.SQL.blockData;
import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ColorUtil;
import me.sendisz.snchristmas.Utils.ItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class teleporterGUI {
    private static final Map<UUID, Integer> OPEN_PAGES = new HashMap<>();
    private final NamespacedKey actionKey = new NamespacedKey(SNChristmas.getPlugin(), "teleporter-action");
    private final NamespacedKey indexKey = new NamespacedKey(SNChristmas.getPlugin(), "teleporter-index");

    public void Open(Player player, int requestedPage){
        List<Location> locations = new blockData().loadBlocks();
        int size = normalizeSize(SNChristmas.getPlugin().getConfig().getInt("teleporter-gui.size", 54));
        int pageSize = size - 9;
        int pages = Math.max(1, (int) Math.ceil(locations.size() / (double) pageSize));
        int page = Math.max(1, Math.min(pages, requestedPage));
        OPEN_PAGES.put(player.getUniqueId(), page);
        String title = ColorUtil.color(SNChristmas.getPlugin().getConfig().getString("teleporter-gui.title", "Teleporter %page%/%pages%")
                .replace("%page%", String.valueOf(page)).replace("%pages%", String.valueOf(pages)));
        Inventory inventory = new ChristmasMenu(Kind.LIGHTS, size, title).getInventory();

        int start = (page - 1) * pageSize;
        for (int displaySlot = 0; displaySlot < pageSize && start + displaySlot < locations.size(); displaySlot++) {
            int locationIndex = start + displaySlot;
            Location location = locations.get(locationIndex);
            Map<String, String> placeholders = Map.of(
                    "%number%", String.valueOf(locationIndex + 1),
                    "%world%", location.getWorld() == null ? "unknown" : location.getWorld().getName(),
                    "%x%", String.valueOf(location.getBlockX()), "%y%", String.valueOf(location.getBlockY()), "%z%", String.valueOf(location.getBlockZ()));
            ItemStack item = ItemFactory.build(SNChristmas.getPlugin().getConfig().getConfigurationSection("teleporter-gui.items.location"), Material.RED_STAINED_GLASS_PANE, placeholders);
            inventory.setItem(displaySlot, tag(item, "location", locationIndex));
        }
        if (page > 1) inventory.setItem(size - 9, tag(ItemFactory.build(SNChristmas.getPlugin().getConfig().getConfigurationSection("teleporter-gui.items.previous"), Material.ARROW, Map.of()), "previous", null));
        if (page < pages) inventory.setItem(size - 1, tag(ItemFactory.build(SNChristmas.getPlugin().getConfig().getConfigurationSection("teleporter-gui.items.next"), Material.ARROW, Map.of()), "next", null));
        player.openInventory(inventory);
    }

    public boolean isOpen(Player player) {
        return OPEN_PAGES.containsKey(player.getUniqueId());
    }

    public boolean isTitle(String title) {
        String template = SNChristmas.getPlugin().getConfig().getString("teleporter-gui.title", "Teleporter %page%/%pages%");
        String prefix = template.contains("%page%") ? template.substring(0, template.indexOf("%page%")) : template;
        return title.startsWith(ColorUtil.color(prefix));
    }

    public void close(Player player) {
        OPEN_PAGES.remove(player.getUniqueId());
    }

    public int getPage(Player player) {
        return OPEN_PAGES.getOrDefault(player.getUniqueId(), 1);
    }

    public String getAction(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(actionKey, PersistentDataType.STRING);
    }

    public Integer getLocationIndex(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(indexKey, PersistentDataType.INTEGER);
    }

    private ItemStack tag(ItemStack item, String action, Integer index) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, action);
            if (index != null) meta.getPersistentDataContainer().set(indexKey, PersistentDataType.INTEGER, index);
            item.setItemMeta(meta);
        }
        return item;
    }

    private int normalizeSize(int requested) {
        int normalized = Math.max(18, Math.min(54, requested));
        return ((normalized + 8) / 9) * 9;
    }
}
