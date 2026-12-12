package me.sendisz.snchristmas.Calendar.Values;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class dayValues {

    private final int day;
    private final int slot;
    private final List<String> rewards;

    //not-available
    private final ItemStack na_item;

    //available
    private final ItemStack a_item;

    //already taken
    private final ItemStack at_item;

    //Set main values
    public dayValues(int day, int slot, List<String> rewards, ItemStack na_item, ItemStack a_item, ItemStack at_item){
        this.day=day;
        this.slot=slot;
        this.rewards=rewards;
        this.na_item=na_item;
        this.a_item=a_item;
        this.at_item=at_item;
    }

    public int getSlot(){return slot;}
    public int getDay(){return day;}
    public List<String> getRewards(){return rewards;}
    public ItemStack getItem(String type){
        return switch (type) {
            case "not-available" -> na_item;
            case "available" -> a_item;
            case "already-taken" -> at_item;
            default -> null;
        };
    }
}
