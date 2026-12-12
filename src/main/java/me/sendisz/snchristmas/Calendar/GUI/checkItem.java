package me.sendisz.snchristmas.Calendar.GUI;

import me.sendisz.snchristmas.Calendar.Values.Calendar;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.inventory.ItemStack;

public class checkItem {

    private final Calendar C = SNChristmas.getPlugin().getCalendar();

    public int Check(int slot){
        for (int i=0; i<C.getN(); i++){
            if (C.getDay(i).getSlot()==slot)
                return C.getDay(i).getDay();
        }
        return 0;
    }

}
