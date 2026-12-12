package me.sendisz.snchristmas.Management;

import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Gifts.Checking.checkGift;
import me.sendisz.snchristmas.Gifts.giftList.createList;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class GiftEditor implements Listener {
    private final SNChristmas plugin;
    private final Map<UUID, Edit> pending = new HashMap<>();
    private record Edit(String gift, String field, String snapshot, int page) {}

    private static final class Menu implements InventoryHolder {
        final Map<Integer, Runnable> actions = new HashMap<>();
        final Inventory inventory;
        Menu(String title) { inventory = Bukkit.createInventory(this, 54, title); }
        public Inventory getInventory() { return inventory; }
        void button(int slot, ItemStack icon, String label, Runnable action) {
            ItemStack item = icon.clone();
            var meta = item.getItemMeta();
            if (meta != null) { meta.setDisplayName(label); item.setItemMeta(meta); }
            inventory.setItem(slot, item);
            actions.put(slot, action);
        }
    }

    public GiftEditor(SNChristmas plugin) { this.plugin = plugin; }
    private String msg(String key) { return new langFile().getMessage("gift-editor." + key); }

    public void open(Player player, int page) {
        if (!player.hasPermission("sn-christmas.admin")) return;
        pending.remove(player.getUniqueId());
        giftList[] gifts = plugin.getGifts();
        if (gifts == null) {
            player.sendMessage(new langFile().getMessage("NO-GIFTS"));
            return;
        }
        var menu = new Menu(msg("title"));
        int start = page * 45;
        for (int i = start; i < Math.min(start + 45, gifts.length); i++) {
            giftList gift = gifts[i];
            menu.button(i-start, gift.getItem(), gift.getName(), () -> details(player, gift.getName(), 0));
        }
        navigation(menu, page, gifts.length, n -> open(player, n));
        menu.button(49, new ItemStack(Material.BARRIER), msg("back"), () -> new managementGUI().open(player));
        player.openInventory(menu.inventory);
    }

    private void navigation(Menu menu, int page, int total, java.util.function.IntConsumer openPage) {
        if (page > 0) menu.button(45, new ItemStack(Material.ARROW), msg("previous"), () -> openPage.accept(page - 1));
        if ((page + 1) * 45 < total) menu.button(53, new ItemStack(Material.ARROW), msg("next"), () -> openPage.accept(page + 1));
    }

    private Path file(String gift) {
        Path dir = plugin.getDataFolder().toPath().resolve("gifts");
        Path file = dir.resolve(gift + ".yml").normalize();
        if (!dir.equals(file.getParent()) || Files.isSymbolicLink(file)) throw new IllegalArgumentException();
        return file;
    }

    private void details(Player player, String gift, int requestedPage) {
        try {
            String snapshot = Files.readString(file(gift));
            var yaml = new YamlConfiguration();
            yaml.loadFromString(snapshot);
            var keys = createList.rewardKeys(yaml);
            int page = Math.min(requestedPage, Math.max(0, (keys.size()-1)/45));
            var menu = new Menu(msg("details").replace("%gift%", gift));
            for (int i = page * 45; i < Math.min(page * 45 + 45, keys.size()); i++) {
                String key = keys.get(i);
                String path = "item-rewards." + key;
                String value = yaml.getDouble(path + ".chance") + " " + yaml.getString(path + ".command", "");
                menu.button(i % 45, new ItemStack(Material.PAPER), value,
                        () -> prompt(player, new Edit(gift, key, snapshot, page), value));
            }
            navigation(menu, page, keys.size(), n -> details(player, gift, n));
            String minutes = String.valueOf(yaml.getInt("item-functions.cooldown"));
            menu.button(46, new ItemStack(Material.CLOCK), msg("cooldown").replace("%minutes%", minutes),
                    () -> prompt(player, new Edit(gift, "cooldown", snapshot, page), minutes));
            menu.button(47, new ItemStack(Material.ITEM_FRAME), msg("icon"),
                    () -> save(player, new Edit(gift, "icon", snapshot, page), ""));
            menu.button(50, new ItemStack(Material.WRITABLE_BOOK), msg("add"),
                    () -> prompt(player, new Edit(gift, "add", snapshot, page), ""));
            menu.button(49, new ItemStack(Material.BARRIER), msg("back"), () -> open(player, 0));
            player.openInventory(menu.inventory);
        } catch (Exception ex) { failed(player, ex); }
    }

    private void prompt(Player player, Edit edit, String value) {
        player.closeInventory();
        pending.put(player.getUniqueId(), edit);
        var line = new net.md_5.bungee.api.chat.TextComponent(msg(edit.field.equals("cooldown") ? "minutes-prompt" : "reward-prompt"));
        line.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                net.md_5.bungee.api.chat.ClickEvent.Action.SUGGEST_COMMAND, "/christmas giftinput " + value));
        player.spigot().sendMessage(line);
    }

    public void submit(Player player, String input) {
        if (!player.hasPermission("sn-christmas.admin")) return;
        Edit edit = pending.get(player.getUniqueId());
        if (edit == null) { player.sendMessage(msg("no-edit")); return; }
        if (input.equalsIgnoreCase("cancel")) {
            pending.remove(player.getUniqueId());
            details(player, edit.gift, edit.page);
        } else save(player, edit, input.trim());
    }

    private void save(Player player, Edit edit, String input) {
        try {
            Path path = file(edit.gift);
            if (!Files.readString(path).equals(edit.snapshot)) {
                pending.remove(player.getUniqueId());
                player.sendMessage(msg("changed"));
                details(player, edit.gift, edit.page);
                return;
            }
            var yaml = new YamlConfiguration();
            yaml.loadFromString(edit.snapshot);
            if (edit.field.equals("icon")) {
                ItemStack held = player.getInventory().getItemInMainHand().clone();
                if (held.getType().isAir()) { player.sendMessage(msg("hold")); return; }
                held.setAmount(1);
                yaml.set("item", held);
                yaml.set("custom-item.enabled", false);
            } else if (edit.field.equals("cooldown")) {
                int minutes = Integer.parseInt(input);
                if (minutes < 0) throw new IllegalArgumentException();
                yaml.set("item-functions.cooldown", minutes);
            } else {
                String key = edit.field;
                if (key.equals("add")) {
                    int i = 1;
                    while (yaml.contains("item-rewards." + i + "-reward")) i++;
                    key = i + "-reward";
                }
                String pathKey = "item-rewards." + key;
                if (input.equalsIgnoreCase("remove") && !edit.field.equals("add")) {
                    yaml.set(pathKey, null);
                } else {
                    String[] parts = input.split("\\s+", 2);
                    if (parts.length != 2) throw new IllegalArgumentException();
                    double weight = Double.parseDouble(parts[0]);
                    String command = parts[1].replaceFirst("^/", "").trim();
                    if (!Double.isFinite(weight) || weight <= 0 || command.isEmpty()) throw new IllegalArgumentException();
                    yaml.set(pathKey + ".chance", weight);
                    yaml.set(pathKey + ".command", command);
                }
            }
            Path temp = Files.createTempFile(path.getParent(), ".edit-", ".tmp");
            try {
                Files.writeString(temp, yaml.saveToString(), StandardCharsets.UTF_8);
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(temp); }
            plugin.reloadGifts();
            pending.remove(player.getUniqueId());
            player.sendMessage(msg("saved"));
            details(player, edit.gift, edit.page);
        } catch (IllegalArgumentException invalid) {
            player.sendMessage(msg("invalid"));
        } catch (Exception failure) { failed(player, failure); }
    }

    private void failed(Player player, Exception ex) {
        plugin.getLogger().log(java.util.logging.Level.WARNING, "Gift editor file error", ex);
        player.sendMessage(msg("error"));
    }

    @EventHandler public void click(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu menu)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player player)) return;
        Runnable action = menu.actions.get(e.getRawSlot());
        if (action != null) Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && player.hasPermission("sn-christmas.admin")
                    && player.getOpenInventory().getTopInventory().getHolder() == menu) action.run();
        });
    }

    @EventHandler public void drag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Menu) e.setCancelled(true);
    }
    @EventHandler public void quit(PlayerQuitEvent e) { pending.remove(e.getPlayer().getUniqueId()); }
}
