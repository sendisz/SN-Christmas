package me.sendisz.snchristmas.Calendar;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;

public class registerCommands {

    public void registerCalendarCommand(List<String> subCommands, String command) {
        if (subCommands == null || subCommands.isEmpty()) return;
        for (String commandName : subCommands) {
            try {
                Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
                commandMapField.setAccessible(true);
                CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

                BukkitCommand customCommand = new BukkitCommand(commandName) {
                    @Override
                    public boolean execute(CommandSender sender, String label, String[] args) {
                        if (sender instanceof Player p)
                            p.performCommand("sn-christmas "+command.toLowerCase());
                        return true;
                    }
                };
                commandMap.register(commandName, customCommand);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
