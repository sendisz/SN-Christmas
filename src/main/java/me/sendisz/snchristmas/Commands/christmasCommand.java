package me.sendisz.snchristmas.Commands;

import me.sendisz.snchristmas.Calendar.GUI.openCalendar;
import me.sendisz.snchristmas.Calendar.Values.setCalendar;
import me.sendisz.snchristmas.Calendar.registerCommands;
import me.sendisz.snchristmas.Files.SQL.blockData;
import me.sendisz.snchristmas.Files.SQL.dataBase;
import me.sendisz.snchristmas.Files.SQL.giftData;
import me.sendisz.snchristmas.Files.calendarFile;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.giftFile;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Gifts.Checking.checkName;
import me.sendisz.snchristmas.Gifts.giftGUI.giftGUI;
import me.sendisz.snchristmas.Gifts.giveGift;
import me.sendisz.snchristmas.Lights.createEditor;
import me.sendisz.snchristmas.Lights.lightChanging;
import me.sendisz.snchristmas.Lights.manageInventory;
import me.sendisz.snchristmas.Management.managementGUI;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class christmasCommand implements CommandExecutor {
    private SNChristmas plugin = SNChristmas.getPlugin();
    public static List<UUID> editor_list = new ArrayList<>();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length>0&&args[0].equalsIgnoreCase("help")){
            helpMenu(sender);
            return true;
        }
        if (args.length>0){
            if (sender instanceof Player p) {
                if (args[0].equalsIgnoreCase("calendar")) {
                    if (new getValues().getCalendarStatus()) {
                        if (new getValues().calendarWithPermission()&&p.hasPermission("sn-christmas.calendar"))
                            new openCalendar().Open(p);
                        else if (new getValues().calendarWithPermission()&&!p.hasPermission("sn-christmas.calendar"))
                            p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("NO-PERMISSION"));
                        else if (!new getValues().calendarWithPermission())
                            new openCalendar().Open(p);
                        else
                            p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("NO-PERMISSION"));
                        return true;
                    } else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("CALENDAR-IS-OFF"));
                }else if (args[0].equalsIgnoreCase("gifts")){
                    if (new getValues().giftFunction()){
                        new giftGUI().Open(p);
                    }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFTS-DISABLED"));
                    return true;
                }else if (!p.hasPermission("sn-christmas.admin")) {
                    helpMenu(sender);
                    return true;
                }
            }
        }
        if (sender.hasPermission("sn-christmas.admin")){
            if (args.length>0){
                if (args[0].equalsIgnoreCase("admin")){
                    adminMenu(sender);
                    return true;
                }else if (args[0].equalsIgnoreCase("reload")){
                    new langFile().reloadLangFile();
                    plugin.reloadConfig();
                    plugin.reloadUpdater();
                    new lightChanging().startChanging();

                    new calendarFile().reloadCalendarFile();
                    SNChristmas.getPlugin().setCalendar(new setCalendar().setValues());

                    new registerCommands().registerCalendarCommand(new getValues().getAdditionalCmds(), "calendar");
                    new registerCommands().registerCalendarCommand(new getValues().getGiftsCommands(), "gifts");

                    SNChristmas.getPlugin().reloadGifts();
                    sender.sendMessage(new getValues().getPrefix()+new langFile().getMessage("RELOAD-FILES"));
                    return true;
                }else if (args[0].equalsIgnoreCase("status")) {
                    sendStatus(sender);
                    return true;
                }else if (args[0].equalsIgnoreCase("resetcalendar")) {
                    resetCalendar(sender, args);
                    return true;
                }else if (args[0].equalsIgnoreCase("resetgifts")) {
                    resetGifts(sender, args);
                    return true;
                }
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(new getValues().getPrefix()+new langFile().getMessage("SENDER-NOT-A-PLAYER"));
                    return true;
                }
                else if (args[0].equalsIgnoreCase("giftinput")) {
                    plugin.getGiftEditor().submit(p, String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)));
                    return true;
                } else if (args[0].equalsIgnoreCase("manage")){
                    new managementGUI().open(p);
                    return true;
                }else if (args[0].equalsIgnoreCase("editor")){
                    if (!editor_list.contains(p.getUniqueId())) {
                        editor_list.add(p.getUniqueId());
                        new manageInventory().saveInv(p);
                        p.getInventory().setItem(Math.max(0, Math.min(8, plugin.getConfig().getInt("editor-item.slot", 3))), new createEditor().getItem());
                        p.getInventory().setItem(Math.max(0, Math.min(8, plugin.getConfig().getInt("teleporter.slot", 5))), new createEditor().getTeleporter());
                        p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("EDITOR-MODE").replace("%status%", new langFile().getMessage("STATUS-ENABLED")));
                        return true;
                    }
                    editor_list.remove(p.getUniqueId());
                    new manageInventory().returnInv(p);
                    p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("EDITOR-MODE").replace("%status%", new langFile().getMessage("STATUS-DISABLED")));
                    return true;
                }else if (args[0].equalsIgnoreCase("removelights")){
                    new blockData().clearAllBlocks();
                    p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("REMOVED-ALL-LIGHTS"));
                    return true;
                }else if (args[0].equalsIgnoreCase("creategift")&&args.length>=2){
                    if (!args[1].matches("[a-zA-Z0-9_-]+")) {
                        p.sendMessage(new langFile().getMessage("INVALID-GIFT-NAME"));
                        return true;
                    }
                    if (new checkName().Exists(args[1])){
                        p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-EXISTS"));
                        return true;
                    }
                    if (p.getInventory().getItemInMainHand().getType().equals(Material.AIR)){
                        p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("HOLD-ITEM"));
                        return true;
                    }
                    new giftFile().CreateFile(p, args[1]);
                    return true;
                }else if (args[0].equalsIgnoreCase("removegift")&&args.length>=2){
                    if (new checkName().Exists(args[1])){
                        p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-DELETED").replace("%gift_name%", args[1].toUpperCase()));
                        new giftFile().RemoveGift(args[1]);
                    }else
                        p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-DOESNT-EXIST"));
                    return true;
                }else if (args[0].equalsIgnoreCase("give")){
                    if (args.length>=4){
                        if (Bukkit.getPlayer(args[1])!=null){
                            Player arg1=Bukkit.getPlayer(args[1]);
                            assert arg1 != null;
                            if (new checkName().Exists(args[2])){
                                if (isStringInt(args[3])>0){
                                    new giveGift().giveItem(arg1, args[2], isStringInt(args[3]));
                                    String given_gift=new langFile().getMessage("GIFT-GIVEN").replace("%gift_name%", args[2]);
                                    given_gift=given_gift.replace("%amount%", isStringInt(args[3])+"");
                                    given_gift=given_gift.replace("%player%", arg1.getName());
                                    p.sendMessage(new getValues().getPrefix()+given_gift);
                                    return true;
                                }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("WRONG-NUMBER"));
                            }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-DOESNT-EXIST"));
                        }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("PLAYER-IS-OFFLINE").replace("%player%", args[1]));
                    }else adminMenu(p);
                }else if (args[0].equalsIgnoreCase("giveall")){
                    if (args.length>=3){
                        if (new checkName().Exists(args[1])){
                            if (isStringInt(args[2])>0){
                                for (Player player : Bukkit.getOnlinePlayers())
                                    new giveGift().giveItem(player, args[1], isStringInt(args[2]));
                                String given_gift=new langFile().getMessage("GIFT-GIVEN-TO-ALL").replace("%gift_name%", args[1]);
                                given_gift=given_gift.replace("%amount%", isStringInt(args[2])+"");
                                p.sendMessage(new getValues().getPrefix()+given_gift);
                                return true;
                            }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("WRONG-NUMBER"));
                        }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-DOESNT-EXIST"));
                    }else adminMenu(p);
                }
                else adminMenu(p);
            }else adminMenu(sender);
            return true;
        }
        return true;
    }
    private void helpMenu(CommandSender sender){
        for (String m : new langFile().getMessageList("help-menu"))
            sender.sendMessage(m);
    }
    private void adminMenu(CommandSender sender){
        for (String m : new langFile().getMessageList("admin-menu"))
            sender.sendMessage(m);
    }
    private int isStringInt(String s){
        try{
            return Integer.parseInt(s);
        }catch(NumberFormatException e){
            return 0;
        }
    }

    private void sendStatus(CommandSender sender) {
        int gifts = plugin.getGifts() == null ? 0 : plugin.getGifts().length;
        int lights = new blockData().loadBlocks().size();
        for (String line : new langFile().getMessageList("status-menu")) {
            sender.sendMessage(line
                    .replace("%calendar_status%", status(new getValues().getCalendarStatus()))
                    .replace("%gifts_status%", status(new getValues().giftFunction()))
                    .replace("%lights_status%", status(new getValues().christmasLights()))
                    .replace("%gift_count%", String.valueOf(gifts))
                    .replace("%light_count%", String.valueOf(lights)));
        }
    }

    private String status(boolean enabled) {
        return new langFile().getMessage(enabled ? "STATUS-ENABLED" : "STATUS-DISABLED");
    }

    private void resetCalendar(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new getValues().getPrefix() + new langFile().getMessage("RESET-CALENDAR-USAGE"));
            return;
        }
        Integer day = null;
        if (args.length >= 3 && !args[2].equalsIgnoreCase("all")) {
            day = isStringInt(args[2]);
            if (day < 1 || day > plugin.getConfig().getInt("calendar-settings.days", 25)) {
                sender.sendMessage(new getValues().getPrefix() + new langFile().getMessage("INVALID-DAY"));
                return;
            }
        }
        if (args[1].equalsIgnoreCase("all") || args[1].equals("*")) new dataBase().resetAll(day);
        else {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            new dataBase().reset(target.getUniqueId(), day);
        }
        sender.sendMessage(new getValues().getPrefix() + new langFile().getMessage("CALENDAR-RESET")
                .replace("%target%", args[1]).replace("%day%", day == null ? new langFile().getMessage("ALL") : String.valueOf(day)));
    }

    private void resetGifts(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new getValues().getPrefix() + new langFile().getMessage("RESET-GIFTS-USAGE"));
            return;
        }
        String gift = args.length >= 3 && !args[2].equalsIgnoreCase("all") ? args[2] : null;
        if (gift != null && !new checkName().Exists(gift)) {
            sender.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFT-DOESNT-EXIST"));
            return;
        }
        if (args[1].equalsIgnoreCase("all") || args[1].equals("*")) new giftData().resetAll(gift);
        else new giftData().reset(Bukkit.getOfflinePlayer(args[1]).getUniqueId(), gift);
        sender.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFTS-RESET")
                .replace("%target%", args[1]).replace("%gift%", gift == null ? new langFile().getMessage("ALL") : gift));
    }
}
