package me.sendisz.snchristmas.Files;

import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ColorUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class langFile {

    private FileConfiguration langConfig = SNChristmas.getPlugin().getLangConfig();
    private SNChristmas plugin = SNChristmas.getPlugin();

    public void saveDefaultLangFile(){
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists())
            plugin.saveResource("lang.yml", false);
    }
    public FileConfiguration loadLangFile(){
        saveDefaultLangFile();
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        YamlConfiguration loaded = YamlConfiguration.loadConfiguration(langFile);
        try (InputStream resource = plugin.getResource("lang.yml")) {
            if (resource == null) return loaded;
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(new InputStreamReader(resource, StandardCharsets.UTF_8));
            loaded.setDefaults(defaults);
            loaded.options().copyDefaults(true);
            loaded.save(langFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not add new default messages to lang.yml: " + exception.getMessage());
        }
        return loaded;
    }
    public String getMessage(String path){
        return ColorUtil.color(langConfig.getString(path, "Message not found: "+path));
    }
    public List<String> getMessageList(String path){
        List<String> msg = langConfig.getStringList(path);
        List<String> new_msg = new ArrayList<>();
        for (String m : msg){
            m=m.replace("%prefix%", new getValues().getPrefix());
            new_msg.add(ColorUtil.color(m));
        }
        return new_msg;
    }

    public void reloadLangFile(){
        SNChristmas.getPlugin().setLangConfig(loadLangFile());
    }

}
