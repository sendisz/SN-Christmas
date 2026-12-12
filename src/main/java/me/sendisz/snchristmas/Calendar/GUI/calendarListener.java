package me.sendisz.snchristmas.Calendar.GUI;

import me.sendisz.snchristmas.Utils.ChristmasMenu;
import me.sendisz.snchristmas.Utils.ChristmasMenu.Kind;

import me.sendisz.snchristmas.Calendar.Values.Calendar;
import me.sendisz.snchristmas.Calendar.CalendarTime;
import me.sendisz.snchristmas.Files.SQL.dataBase;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.configuration.Configuration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.time.LocalDate;

public class calendarListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent e){

        if (e.getWhoClicked() instanceof Player p){
            if (ChristmasMenu.matches(e.getView().getTopInventory(), Kind.CALENDAR)) {
                e.setCancelled(true);
                var settings = new getValues();
                if (!settings.getCalendarStatus() || (settings.calendarWithPermission() && !p.hasPermission("sn-christmas.calendar"))) return;
                ItemStack item = e.getCurrentItem();
                if (item != null && !item.isSimilar(new getValues().getFiller())){
                    if (e.getRawSlot() >= 0 && e.getRawSlot() < e.getView().getTopInventory().getSize()){
                        Calendar C = SNChristmas.getPlugin().getCalendar();
                        int day = new checkItem().Check(e.getSlot());
                        if (day>0&&CalendarTime.canClaim(day)){
                            var config = SNChristmas.getPlugin().getConfig();
                            int streak;
                            try {
                                streak = new dataBase().claim(p.getUniqueId(), day, CalendarTime.today(), config.getBoolean("streak-rewards.enabled"));
                            } catch (java.sql.SQLException failure) {
                                SNChristmas.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "Could not save calendar claim", failure);
                                p.sendMessage(new langFile().getMessage("CLAIM-ERROR"));
                                return;
                            }
                            if (streak >= 0) {
                                me.sendisz.snchristmas.Calendar.Values.dayValues calendarDay = C.findDay(day);
                                if (calendarDay == null) return;
                                for (String reward : calendarDay.getRewards()) {
                                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), reward.replace("%player%", p.getName()).replace("%day%", String.valueOf(day)));
                                }
                                p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("CALENDAR-REWARD").replace("%day%", day + ""));
                                if (streak > 0) {
                                    var bonus = config.getStringList("streak-rewards.milestones." + streak);
                                    for (String cmd : bonus) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", p.getName())
                                            .replace("%day%", Integer.toString(day)).replace("%streak%", Integer.toString(streak)));
                                    if (!bonus.isEmpty()) p.sendMessage(new langFile().getMessage("STREAK-BONUS").replace("%streak%", Integer.toString(streak)));
                                }
                                p.closeInventory();
                            }else p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFT-ALREADY-CLAIMED").replace("%day%", day + ""));
                        }else p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("CANT-TAKE-REWARD").replace("%day%", day + ""));
                    }
                }
            }
        }

    }

}
