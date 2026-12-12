package me.sendisz.snchristmas.Gifts;

import me.sendisz.snchristmas.Files.SQL.giftData;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.giftFile;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Gifts.Checking.checkGift;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class giveGift {


    public void giveItem(Player p, String name, int amount){
        giftList Gift = new checkGift().WhichGift(name);
        if (Gift == null) return;
        int left = amount;
        while (left > 0) {
            int stackAmount = Math.min(left, Gift.getItem().getMaxStackSize());
            Map<Integer, ItemStack> overflow = p.getInventory().addItem(GiftItemUtil.tag(Gift.getItem(), Gift.getName(), stackAmount));
            for (ItemStack extra : overflow.values()) p.getWorld().dropItemNaturally(p.getLocation(), extra);
            left -= stackAmount;
        }

        String gift_received=new langFile().getMessage("GIFT-RECEIVED").replace("%gift_name%", Gift.getName());
        gift_received=gift_received.replace("%amount%", amount+"");
        p.sendMessage(new getValues().getPrefix()+gift_received);
    }

    public void giveReward(Player p, giftList Gift) {
        var rewards = new ArrayList<>(Gift.getRewards());
        if (rewards.isEmpty() || Gift.getMax_rewards() <= 0) {
            p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFT-NO-REWARDS"));
            return;
        }

        int count = Math.min(Gift.getMax_rewards(), rewards.size());
        for (int i = 0; i < count; i++) {
            double scale = rewards.stream().mapToDouble(giftList.Reward::weight).max().orElseThrow();
            double total = rewards.stream().mapToDouble(r -> r.weight() / scale).sum();
            double draw = java.util.concurrent.ThreadLocalRandom.current().nextDouble(total);
            int index = 0;
            while (index < rewards.size() - 1 && (draw -= rewards.get(index).weight() / scale) >= 0) index++;
            String command = rewards.remove(index).command();
            rewards.removeIf(other -> other.command().equals(command));
            p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFT-REWARD"));
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", p.getName()));
            if (rewards.isEmpty()) break;
        }
        removeOneGift(p, Gift);

    }

    private void removeOneGift(Player player, giftList gift) {
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            ItemStack item = player.getInventory().getItem(slot);
            giftList found = new checkGift().WhichGift(item);
            if (found != null && found.getName().equalsIgnoreCase(gift.getName())) {
                if (item.getAmount() <= 1) player.getInventory().setItem(slot, null);
                else item.setAmount(item.getAmount() - 1);
                return;
            }
        }
    }
}
