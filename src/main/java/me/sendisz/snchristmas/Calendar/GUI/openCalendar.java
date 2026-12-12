package me.sendisz.snchristmas.Calendar.GUI;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Calendar.Values.Calendar;
import me.sendisz.snchristmas.Calendar.Values.dayValues;
import me.sendisz.snchristmas.Calendar.CalendarTime;
import me.sendisz.snchristmas.Files.SQL.dataBase;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.configuration.Configuration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public class openCalendar {

    private Configuration config = SNChristmas.getPlugin().getConfig();
    private SNChristmas plugin = SNChristmas.getPlugin();
    private Calendar C = plugin.getCalendar();


    public void Open(Player p){

        Inventory inv = new ChristmasMenu(Kind.CALENDAR, new getValues().calendarSlots(), new getValues().calendarTitle()).getInventory();
        for (int i=0; i<new getValues().calendarSlots(); i++)
            inv.setItem(i, new getValues().getFiller());

        int day, slot;
        List<Integer> day_list = new dataBase().loadOpenedDays(p.getUniqueId());
        for (int i=0; i<C.getN(); i++){
            day=C.getDay(i).getDay();
            slot=C.getDay(i).getSlot();
            if (day_list.contains(day)) inv.setItem(slot, C.getDay(i).getItem("already-taken"));
            else if (CalendarTime.canClaim(day)) inv.setItem(slot, C.getDay(i).getItem("available"));
            else inv.setItem(slot, C.getDay(i).getItem("not-available"));
        }
        p.openInventory(inv);
    }


}
