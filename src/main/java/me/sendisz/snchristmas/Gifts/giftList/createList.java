package me.sendisz.snchristmas.Gifts.giftList;

import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class createList {

    private final SNChristmas plugin = SNChristmas.getPlugin();

    public giftList[] Create(){
        File[] gifts=new File(plugin.getDataFolder().getAbsolutePath() + File.separator + "gifts").listFiles();
        if (gifts!=null&&gifts.length>0){
            List<giftList> loadedGifts = new ArrayList<>();
            for(File f : gifts){
                if (!f.isFile() || !f.getName().endsWith(".yml")) continue;
                FileConfiguration giftData = YamlConfiguration.loadConfiguration(f);
                String name = f.getName().substring(0, f.getName().length() - 4);
                ItemStack item;
                if (giftData.getBoolean("custom-item.enabled", false))
                    item = ItemFactory.build(giftData.getConfigurationSection("custom-item"), Material.CHEST, Map.of("%gift_name%", name));
                else
                    item = giftData.getItemStack("item");
                if (item == null) {
                    plugin.getLogger().warning("Gift '" + name + "' has no valid item and was skipped.");
                    continue;
                }
                boolean can_be_claimed = giftData.getBoolean("item-functions.can-be-claimed");
                int cooldown = giftData.getInt("item-functions.cooldown");
                int slot = giftData.getInt("item-functions.slot");
                int max_rewards = giftData.getInt("item-rewards.max-rewards");
                List<giftList.Reward> rewardList = new ArrayList<>();
                for (String key : rewardKeys(giftData)) {
                    String path = "item-rewards." + key;
                    String command = giftData.getString(path + ".command", "").trim();
                    double weight = giftData.getDouble(path + ".chance");
                    if (Double.isFinite(weight) && weight > 0 && !command.isEmpty())
                        rewardList.add(new giftList.Reward(weight, command));
                }
                loadedGifts.add(new giftList(name, item, can_be_claimed, cooldown, slot, max_rewards, rewardList));
            }
            return loadedGifts.isEmpty() ? null : loadedGifts.toArray(new giftList[0]);
        }
        return null;
    }

    public static List<String> rewardKeys(FileConfiguration yaml) {
        var section = yaml.getConfigurationSection("item-rewards");
        if (section == null) return List.of();
        return section.getKeys(false).stream().filter(key -> key.matches("[1-9][0-9]*-reward")).toList();
    }

}
