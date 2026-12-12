package me.sendisz.snchristmas.Lights.Teleporter;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Files.SQL.blockData;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.langFile;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.List;

public class teleporterListener implements Listener {
    private final teleporterGUI gui = new teleporterGUI();

    @EventHandler
    public void onClick(InventoryClickEvent event){
        if (!(event.getWhoClicked() instanceof Player player) || !ChristmasMenu.matches(event.getView().getTopInventory(), Kind.LIGHTS)) return;
        event.setCancelled(true);
        if (!player.hasPermission("sn-christmas.admin") || event.getRawSlot() < 0 || event.getRawSlot() >= event.getView().getTopInventory().getSize()) return;
        String action = gui.getAction(event.getCurrentItem());
        if (action == null) return;
        if (action.equals("next")) gui.Open(player, gui.getPage(player) + 1);
        else if (action.equals("previous")) gui.Open(player, gui.getPage(player) - 1);
        else if (action.equals("location")) {
            Integer index = gui.getLocationIndex(event.getCurrentItem());
            List<Location> locations = new blockData().loadBlocks();
            if (index != null && index >= 0 && index < locations.size() && locations.get(index).getWorld() != null) {
                player.teleport(locations.get(index).clone().add(0.5, 1, 0.5));
                player.sendMessage(new getValues().getPrefix() + new langFile().getMessage("TELEPORTATION"));
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player && gui.isTitle(event.getView().getTitle())) {
            org.bukkit.Bukkit.getScheduler().runTask(me.sendisz.snchristmas.SNChristmas.getPlugin(), () -> {
                if (!gui.isTitle(player.getOpenInventory().getTitle())) gui.close(player);
            });
        }
    }
}
