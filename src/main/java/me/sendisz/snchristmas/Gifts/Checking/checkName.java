package me.sendisz.snchristmas.Gifts.Checking;

import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;

public class checkName {

    private final giftList[] Gifts = SNChristmas.getPlugin().getGifts();

    public boolean Exists(String name){
        if (Gifts==null) return false;
        for (giftList gift : Gifts)
            if (gift.getName().equalsIgnoreCase(name))
                return true;
        return false;
    }

}
