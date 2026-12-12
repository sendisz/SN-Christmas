package me.sendisz.snchristmas.Management;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Calendar.GUI.openCalendar;
import me.sendisz.snchristmas.Gifts.giftGUI.giftGUI;
import me.sendisz.snchristmas.Lights.lightChanging;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class managementListener implements Listener {
    private final managementGUI gui = new managementGUI();

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !ChristmasMenu.matches(event.getView().getTopInventory(), Kind.MANAGEMENT)) return;
        event.setCancelled(true);
        if (!player.hasPermission("sn-christmas.admin") || event.getRawSlot() < 0 || event.getRawSlot() >= event.getView().getTopInventory().getSize()) return;
        String action = gui.action(event.getCurrentItem());
        if (action == null) return;
        var holder = event.getView().getTopInventory().getHolder();
        org.bukkit.Bukkit.getScheduler().runTask(SNChristmas.getPlugin(), () -> {
            if (player.isOnline() && player.hasPermission("sn-christmas.admin") && player.getOpenInventory().getTopInventory().getHolder() == holder)
                perform(player, action);
        });
    }

    private void perform(Player player, String action) {
        switch (action.toLowerCase()) {
            case "edit-gifts" -> SNChristmas.getPlugin().getGiftEditor().open(player, 0);
            case "calendar" -> new openCalendar().Open(player);
            case "gifts" -> new giftGUI().Open(player);
            case "editor" -> player.performCommand("sn-christmas editor");
            case "reload" -> player.performCommand("sn-christmas reload");
            case "toggle-calendar" -> toggle("calendar-enabled", player);
            case "toggle-gifts" -> toggle("gifts-enabled", player);
            case "toggle-lights" -> {
                toggle("christmas-lights", player);
                new lightChanging().startChanging();
            }
            case "close" -> player.closeInventory();
        }
    }

    private void toggle(String path, Player player) {
        SNChristmas plugin = SNChristmas.getPlugin();
        plugin.getConfig().set(path, !plugin.getConfig().getBoolean(path));
        plugin.saveConfig();
        gui.open(player);
    }
}
