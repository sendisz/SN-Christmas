package me.sendisz.snchristmas.Gifts.Checking;

import me.sendisz.snchristmas.Files.giftFile;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.Gifts.GiftItemUtil;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.inventory.ItemStack;

public class checkGift {

    private final giftList[] giftList = SNChristmas.getPlugin().getGifts();

    public giftList WhichGift(int slot){
        if (giftList==null) return null;
        for (giftList list : giftList)
            if (list.getSlot() == slot)
                return list;
        return null;
    }
    public giftList WhichGift(String name){
        if (giftList==null) return null;
        for (giftList list : giftList)
            if (list.getName().equalsIgnoreCase(name))
                return list;
        return null;
    }
    public giftList WhichGift(ItemStack item){
        if (giftList==null) return null;
        String taggedName = GiftItemUtil.getGiftName(item);
        if (taggedName != null) return WhichGift(taggedName);
        if (item == null || !item.hasItemMeta()) return null;
        for (giftList list : giftList)
            if (list.getItem().isSimilar(item))
                return list;
        return null;
    }

}
