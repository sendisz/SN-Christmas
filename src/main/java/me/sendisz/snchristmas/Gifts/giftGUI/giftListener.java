package me.sendisz.snchristmas.Gifts.giftGUI;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Files.SQL.giftData;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Gifts.Checking.checkGift;
import me.sendisz.snchristmas.Gifts.giftCooldown;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.Gifts.giveGift;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class giftListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent e){
        if (e.getWhoClicked() instanceof Player p){
            if (ChristmasMenu.matches(e.getView().getTopInventory(), Kind.GIFTS)) {
                e.setCancelled(true);
                if (!new getValues().giftFunction()) return;
                if (e.getRawSlot() >= 0 && e.getRawSlot() < e.getView().getTopInventory().getSize() && e.getCurrentItem()!=null){
                    if (new checkGift().WhichGift(e.getSlot())!=null){
                        giftList Gift = new checkGift().WhichGift(e.getSlot());
                        if (!Gift.getCan_be_claimed()){
                            p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("CANNOT-TAKE-GIFT"));
                            return;
                        }
                        int cooldown = new giftCooldown().Cooldown(p, Gift.getName());
                        if (cooldown>0){
                            String time=new giftGUI().cooldownLeft(p, Gift.getName());
                            p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-COOLDOWN").replace("%time%", time));
                            return;
                        }
                        new giveGift().giveItem(p, Gift.getName(), 1);
                        new giftData().addOrUpdateGift(p.getUniqueId(), Gift.getName(), Gift.getCooldown());
                        p.closeInventory();
                        return;
                    }
                }
                new giftGUI().Open(p);
            }
        }
    }
    @EventHandler
    public void onInteract(PlayerInteractEvent e){
        Player p = e.getPlayer();
        if (!new getValues().giftFunction()) return;
        if (e.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_AIR && e.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) return;
        if (e.getItem() != null){
            if (new checkGift().WhichGift(e.getItem()) != null &&new checkGift().WhichGift(e.getItem()).getItem()!=null){
                e.setCancelled(true);
                new giveGift().giveReward(p, new checkGift().WhichGift(e.getItem()));
            }
        }
    }

}
