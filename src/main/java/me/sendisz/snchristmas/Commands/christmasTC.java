package me.sendisz.snchristmas.Commands;

import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class christmasTC implements TabCompleter {

    private final SNChristmas plugin =SNChristmas.getPlugin();

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completers = new ArrayList<>();
        giftList[] gifts = plugin.getGifts();
        if (args.length==1){
            completers.add("help");
            completers.add("calendar");
            completers.add("gifts");
            if (sender.hasPermission("sn-christmas.admin")){
                completers.add("admin");
                completers.add("manage");
                completers.add("status");
                completers.add("reload");
                completers.add("creategift");
                completers.add("removegift");
                completers.add("editor");
                completers.add("removelights");
                completers.add("give");
                completers.add("giveall");
                completers.add("resetcalendar");
                completers.add("resetgifts");
            }
        }else if (args.length>=2){
            if (sender.hasPermission("sn-christmas.admin")){
                if ((args.length==2&&args[0].equalsIgnoreCase("removegift"))||
                        (args.length==2&&args[0].equalsIgnoreCase("giveall"))||
                        (args.length==3&&args[0].equalsIgnoreCase("give"))) {
                    if (gifts != null && gifts.length > 0) {
                        for (giftList gift : gifts)
                            completers.add(gift.getName());
                        return completers;
                    }
                }else if (args.length==2&&(args[0].equalsIgnoreCase("resetcalendar")||args[0].equalsIgnoreCase("resetgifts"))){
                    completers.add("all");
                    for(Player p : Bukkit.getOnlinePlayers()) completers.add(p.getName());
                    return completers;
                }else if (args.length==3&&args[0].equalsIgnoreCase("resetcalendar")){
                    completers.add("all");
                    for (int day=1; day<=plugin.getConfig().getInt("calendar-settings.days", 25); day++) completers.add(String.valueOf(day));
                    return completers;
                }else if (args.length==3&&args[0].equalsIgnoreCase("resetgifts")){
                    completers.add("all");
                    if (gifts != null) for (giftList gift : gifts) completers.add(gift.getName());
                    return completers;
                }else if (args.length==2&&args[0].equalsIgnoreCase("give")){
                    for(Player p : Bukkit.getOnlinePlayers())
                        completers.add(p.getName());
                    return completers;
                }else if ((args.length==3&&args[0].equalsIgnoreCase("giveall"))||
                        (args.length==4&&args[0].equalsIgnoreCase("give"))){
                    completers.add("amount");
                    return completers;
                }
            }
        }
        else completers.add("");

        return completers;
    }
}
