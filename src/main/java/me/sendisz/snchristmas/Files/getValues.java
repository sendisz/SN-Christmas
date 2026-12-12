package me.sendisz.snchristmas.Files;

import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ColorUtil;
import me.sendisz.snchristmas.Utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.configuration.Configuration;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class getValues {

    private SNChristmas plugin = SNChristmas.getPlugin();
    private Configuration config = plugin.getConfig();

    public String getPrefix(){return ColorUtil.color(config.getString("prefix", ""));}
    public List<String> getAdditionalCmds(){
        if (config.getStringList("calendar-commands").size()>0)
            return config.getStringList("calendar-commands");
        return null;
    }
    //Calendar
    public boolean getCalendarStatus(){return config.getBoolean("calendar-enabled");}
    public int calendarSlots(){return inventorySize(config.getInt("calendar-gui.slots", 54));}
    public String calendarTitle(){return ColorUtil.color(config.getString("calendar-gui.title", "Advent Calendar"));}
    public ItemStack getFiller(){
        if (config.isConfigurationSection("calendar-gui.fill-item"))
            return ItemFactory.build(config.getConfigurationSection("calendar-gui.fill-item"), Material.BLACK_STAINED_GLASS_PANE, Map.of());
        return new ItemStack(ItemFactory.parseMaterial(config.getString("calendar-gui.fill-item"), Material.BLACK_STAINED_GLASS_PANE));
    }
    public boolean getAccessPreviousRewards(){return config.getBoolean("access-previous-rewards");}
    public boolean calendarWithPermission(){return config.getBoolean("calendar-with-permission");}
    //Lights
    public String editorName(){return ColorUtil.color(config.getString("editor-item.name", "Editor"));}
    public boolean editorGlow(){return config.getBoolean("editor-item.glow");}
    public List<String> editorLore(){
        List<String> list = config.getStringList("editor-item.lore");
        List<String> new_list = new ArrayList<>();
        for(String s : list){
            new_list.add(ColorUtil.color(s));
        }
        return new_list;
    }
    public String teleporterName(){return ColorUtil.color(config.getString("teleporter.name", "Teleporter"));}
    public boolean teleporterGlow(){return config.getBoolean("teleporter.glow");}
    public List<String> teleporterLore(){
        List<String> list = config.getStringList("teleporter.lore");
        List<String> new_list = new ArrayList<>();
        for(String s : list){
            new_list.add(ColorUtil.color(s));
        }
        return new_list;
    }
    public List<Material> garlandBlocks(){
        List<Material>blocks=new ArrayList<>();
        List<String> list = config.getStringList("garland-blocks");
        for (String s : list){
            try{
                Material material = Material.valueOf(s.toUpperCase());
                blocks.add(material);
            }catch(IllegalArgumentException e){
                System.out.println("Invalid material: " + s);
            }
        }
        return blocks;
    }
    public int changeInterval(){return config.getInt("changing-interval");}
    public boolean christmasLights(){return config.getBoolean("christmas-lights");}
    //gifts
    public boolean giftFunction(){return config.getBoolean("gifts-enabled");}
    public String giftGuiTitle(){return ColorUtil.color(config.getString("gift-gui.title", "Gifts"));}
    public int giftGuiSize(){return inventorySize(config.getInt("gift-gui.size", 27));}
    private int inventorySize(int size) { return (Math.max(9, Math.min(size, 54)) + 8) / 9 * 9; }
    public ItemStack giftGuiFiller(){
        if (config.isConfigurationSection("gift-gui.fill-item"))
            return ItemFactory.build(config.getConfigurationSection("gift-gui.fill-item"), Material.BLACK_STAINED_GLASS_PANE, Map.of());
        String s = config.getString("gift-gui.fill-item");
        ItemStack item=null;
        if (s!=null)
            item=new ItemStack(ItemFactory.parseMaterial(s, Material.BLACK_STAINED_GLASS_PANE));
        return item;
    }
    public List<String> giftGuiLore(){
        List<String> lore = config.getStringList("gift-gui.gift-lore");
        List<String> newlore = new ArrayList<>();
        for (String s : lore)
            newlore.add(ColorUtil.color(s));
        return newlore;
    }
    public List<String> giftGuiLoreNotAvailable(){
        List<String> lore = config.getStringList("gift-gui.gift-not-availabe-lore");
        List<String> newlore = new ArrayList<>();
        for (String s : lore)
            newlore.add(ColorUtil.color(s));
        return newlore;
    }
    public String giftAvailable(){return ColorUtil.color(config.getString("gift-gui.gift-available", "available"));}

    public List<String> getGiftsCommands(){
        if (config.getStringList("gift-commands").size()>0)
            return config.getStringList("gift-commands");
        return null;
    }
}
