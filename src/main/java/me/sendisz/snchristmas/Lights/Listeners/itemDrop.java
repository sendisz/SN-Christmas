package me.sendisz.snchristmas.Lights.Listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import me.sendisz.snchristmas.Lights.manageInventory;

import static me.sendisz.snchristmas.Commands.christmasCommand.editor_list;

public class itemDrop implements Listener {

    @EventHandler
    public void onDrop(PlayerDropItemEvent e){
        if (editor_list.contains(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }


    @EventHandler
    public void onClick(InventoryClickEvent e){
        if (e.getWhoClicked() instanceof Player p){
            if (editor_list.contains(p.getUniqueId()))
                e.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (editor_list.remove(player.getUniqueId())) new manageInventory().returnInv(player);
    }

    @EventHandler
    public void onDrag(org.bukkit.event.inventory.InventoryDragEvent event) {
        if (editor_list.contains(event.getWhoClicked().getUniqueId())
                || event.getView().getTopInventory().getHolder() instanceof me.sendisz.snchristmas.Utils.ChristmasMenu)
            event.setCancelled(true);
    }

}
