package me.sendisz.snchristmas.Files;

import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class giftFile {

    private final SNChristmas plugin = SNChristmas.getPlugin();

    public void CreateFile(Player p, String name){

        File file = new File(plugin.getDataFolder()+"/gifts", name.toLowerCase()+".yml");
        if (!file.exists()){
            try{
                file.createNewFile();
            }catch(IOException e){
                p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-ERROR"));
                e.printStackTrace();
                return;
            }
        }
        FileConfiguration dataFile = YamlConfiguration.loadConfiguration(file);

        ItemStack heldItem = p.getInventory().getItemInMainHand().clone();
        dataFile.set("item", heldItem);
        ItemMeta heldMeta = heldItem.getItemMeta();
        dataFile.set("custom-item.enabled", true);
        dataFile.set("custom-item.material", heldItem.getType().name());
        dataFile.set("custom-item.amount", heldItem.getAmount());
        if (heldMeta != null) {
            if (heldMeta.hasDisplayName()) dataFile.set("custom-item.name", heldMeta.getDisplayName());
            if (heldMeta.hasLore()) dataFile.set("custom-item.lore", heldMeta.getLore());
            if (heldMeta.hasCustomModelData()) dataFile.set("custom-item.custom-model-data", heldMeta.getCustomModelData());
            dataFile.set("custom-item.unbreakable", heldMeta.isUnbreakable());
        }
        dataFile.set("custom-item.glow", false);
        dataFile.set("custom-item.item-flags", List.of("HIDE_ATTRIBUTES"));
        List<String> header =new ArrayList<>();
        header.add("In this file you can add or remove rewards, change cooldown and other stuff");
        dataFile.options().setHeader(header);

        dataFile.addDefault("\nitem-functions", "can-be-claimed");
        dataFile.addDefault("item-functions", "cooldown");
        dataFile.addDefault("item-functions", "slot");

        dataFile.set("item-functions.can-be-claimed", plugin.getConfig().getBoolean("gift-creation-defaults.can-be-claimed", true));
        dataFile.set("item-functions.cooldown", plugin.getConfig().getInt("gift-creation-defaults.cooldown-minutes", 1440));
        dataFile.set("item-functions.slot", plugin.getConfig().getInt("gift-creation-defaults.slot", 0));

        dataFile.addDefault("\nitem-rewards", "max-rewards");
        dataFile.addDefault("item-rewards", "1-reward");
        dataFile.addDefault("item-rewards", "2-reward");

        dataFile.set("item-rewards.max-rewards", plugin.getConfig().getInt("gift-creation-defaults.max-rewards", 1));
        org.bukkit.configuration.ConfigurationSection defaultRewards = plugin.getConfig().getConfigurationSection("gift-creation-defaults.rewards");
        if (defaultRewards != null) {
            int rewardNumber = 1;
            for (String key : defaultRewards.getKeys(false)) {
                dataFile.set("item-rewards." + rewardNumber + "-reward.chance", defaultRewards.getDouble(key + ".chance", 100.0));
                dataFile.set("item-rewards." + rewardNumber + "-reward.command", defaultRewards.getString(key + ".command", ""));
                rewardNumber++;
            }
        }

        try{
            dataFile.save(file);
        }catch(IOException e){
            p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFT-ERROR"));
            e.printStackTrace();
            return;
        }
        try{
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            List<String> updatedLines = new ArrayList<>();
            for (String line : lines) {
                if (line.contains("item-functions")) {
                    updatedLines.add("""


                        #If setting can-be-claimed is set to false, players won't have access to redeem this item's rewards
                        #Cooldown is in minutes (so 60 = 1 hour)
                        #Slot represents where will this gift will be placed at /christmas gifts""");
                } else if (line.contains("item-rewards"))
                    updatedLines.add("\n\n#max-rewards is the number how many rewards from one redeem player can get");
                updatedLines.add(line);
            }
            Files.write(file.toPath(), updatedLines, StandardCharsets.UTF_8);
            p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("GIFT-CREATED").replace("%gift_name%", name.toUpperCase()));
        }catch(IOException e){
            p.sendMessage(new getValues().getPrefix() + new langFile().getMessage("GIFT-ERROR"));
            e.printStackTrace();
            return;
        }
        plugin.reloadGifts();
    }

    public void RemoveGift(String name){
        File file = new File(plugin.getDataFolder()+"/gifts", name.toLowerCase()+".yml");
        file.delete();
        plugin.reloadGifts();
    }
    public ItemStack getGiftItem(String name){
        File file = new File(plugin.getDataFolder()+"/gifts", name+".yml");
        FileConfiguration dataFile = YamlConfiguration.loadConfiguration(file);
        if (dataFile.getBoolean("custom-item.enabled", false))
            return me.sendisz.snchristmas.Utils.ItemFactory.build(dataFile.getConfigurationSection("custom-item"), org.bukkit.Material.CHEST, java.util.Map.of("%gift_name%", name));
        return dataFile.getItemStack("item");
    }
}
