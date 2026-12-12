package me.sendisz.snchristmas.Lights;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

public class manageInventory {

    private static final HashMap<String, ItemStack[]> save_inv = new HashMap<>();
    private static final HashMap<String, ItemStack[]> save_armor = new HashMap<>();

    public void saveInv(Player p) {

        save_inv.put(p.getName(), p.getInventory().getContents());
        save_armor.put(p.getName(), p.getInventory().getArmorContents());
        p.getInventory().clear();

    }

    public void returnInv(Player p){

        p.closeInventory();
        p.getInventory().clear();
        if (save_inv.get(p.getName())!=null) p.getInventory().setContents(save_inv.get(p.getName()));
        if (save_armor.get(p.getName())!=null) p.getInventory().setArmorContents(save_armor.get(p.getName()));

        save_armor.remove(p.getName());
        save_inv.remove(p.getName());

    }

}
