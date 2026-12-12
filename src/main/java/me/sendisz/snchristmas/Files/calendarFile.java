package me.sendisz.snchristmas.Files;

import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ColorUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class calendarFile {

    private final FileConfiguration calendarConfig = SNChristmas.getPlugin().getCalendarConfig();
    private final SNChristmas plugin = SNChristmas.getPlugin();

    public void saveDefaultCalendarFile(){
        File langFile = new File(plugin.getDataFolder(), "calendar.yml");
        if (!langFile.exists())
            plugin.saveResource("calendar.yml", false);
    }
    public FileConfiguration loadCalendarFile(){
        saveDefaultCalendarFile();
        File langFile = new File(plugin.getDataFolder(), "calendar.yml");
        return YamlConfiguration.loadConfiguration(langFile);
    }

    public String getReward(String path){return calendarConfig.getString(path, "");}
    public int getSlot(String path){return calendarConfig.getInt(path);}
    public String getTitle(String path, int i){
        String s = ColorUtil.color(calendarConfig.getString(path, "value not set: "+path));
        s=s.replace("%day%", i+"");
        return s;
    }
    public ItemStack getItemStack(String path){
        String s = calendarConfig.getString(path).toUpperCase();
        return new ItemStack(Material.valueOf(s));
    }
    public boolean getGlow(String path){return calendarConfig.getBoolean(path);}
    public List<String> getLore(String path, int i){
        List<String> lore = calendarConfig.getStringList(path);
        List<String> new_lore = new ArrayList<>();
        for(String s : lore){
            new_lore.add(ColorUtil.color(s.replace("%day%", ""+i)));
        }
        return new_lore;
    }

    public void reloadCalendarFile(){
        File calendarFile = new File(plugin.getDataFolder(), "calendar.yml");
        SNChristmas.getPlugin().setCalendarConfig(YamlConfiguration.loadConfiguration(calendarFile));
    }
}
