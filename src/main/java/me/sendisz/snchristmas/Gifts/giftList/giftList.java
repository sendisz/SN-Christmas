package me.sendisz.snchristmas.Gifts.giftList;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public class giftList {

    private final String name;
    private final ItemStack item;
    private final boolean can_be_claimed;
    private final int cooldown, slot, max_rewards;
    public record Reward(double weight, String command) {}
    private final List<Reward> rewards;

    public giftList(String name, ItemStack item, boolean can_be_claimed, int cooldown, int slot,
                    int max_items, List<Reward> rewards){
        this.name=name;
        this.item=item;
        this.can_be_claimed=can_be_claimed;
        this.cooldown=cooldown;
        this.slot=slot;
        this.max_rewards=max_items;
        this.rewards=rewards;
    }
    public String getName(){return name;}
    public int getCooldown() {return cooldown;}
    public boolean getCan_be_claimed() {return can_be_claimed;}
    public List<Reward> getRewards() {return rewards;}
    public int getMax_rewards() {return max_rewards;}
    public int getSlot() {return slot;}
    public ItemStack getItem() {return item;}
}
