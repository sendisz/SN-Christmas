package me.sendisz.snchristmas.Gifts.giftGUI;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Files.SQL.giftData;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.giftFile;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class giftGUI {

    private final SNChristmas plugin = SNChristmas.getPlugin();
    private final giftList[] Gifts = plugin.getGifts();

    public void Open(Player p){
        if (Gifts==null){
            p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("NO-GIFTS"));
            return;
        }

        int size=new getValues().giftGuiSize();
        Inventory inv = new ChristmasMenu(Kind.GIFTS, size, new getValues().giftGuiTitle()).getInventory();
        for (int i=0; i<size; i++)
            inv.setItem(i, new getValues().giftGuiFiller());
        for (giftList gift : Gifts)
            if (gift.getSlot() >= 0 && gift.getSlot() < size)
                inv.setItem(gift.getSlot(), addInfo(p, gift));

        p.openInventory(inv);
    }

    private ItemStack addInfo(Player p, giftList gift){
        boolean can_be_taken = gift.getCan_be_claimed();
        String name = gift.getName();
        ItemStack item = gift.getItem().clone();
        ItemMeta meta = item.getItemMeta();
        List<String> lore = new ArrayList<>();
        if (meta.getLore()!=null)
            lore = new ArrayList<>(meta.getLore());

        if (can_be_taken) {
            for (String s : new getValues().giftGuiLore())
                lore.add(s.replace("%cooldown%", cooldownLeft(p, name)));
        }
        else lore = new getValues().giftGuiLoreNotAvailable();
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
    public String cooldownLeft(Player p, String name){
        Map<String, Integer> playerGifts = new giftData().loadPlayerGifts(p.getUniqueId());
        if (playerGifts!=null&&playerGifts.containsKey(name)&&playerGifts.get(name)!=null){

            String cd = String.valueOf(playerGifts.get(name)).replace(".0", "");
            int cooldown;
            try{
               cooldown=Integer.parseInt(cd);
            }catch(NumberFormatException e){e.printStackTrace(); return null;}
            int d=0, h=0, m=0;
            while (cooldown>0.0){
                m++;
                if (m==60){
                    h++;
                    m=0;
                    if (h==24){
                        d++;
                        h=0;
                    }
                }
                cooldown--;
            }
            if (d>0) return d+"d, "+h+"h, "+m+"m";
            else return h+"h, "+m+"m";
        }
        return new getValues().giftAvailable();
    }
}
