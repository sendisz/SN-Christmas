package me.sendisz.snchristmas.Gifts;

import me.sendisz.snchristmas.Files.SQL.giftData;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;

import java.util.List;
import java.util.UUID;

public class giftScheduler {

    public void Scheduler(){

        Bukkit.getScheduler().runTaskTimer(SNChristmas.getPlugin(), task->{
            giftList[] Gifts = SNChristmas.getPlugin().getGifts();
            if (Gifts==null||Gifts.length==0) return;
            List<UUID> uuids = new giftData().getAllPlayerUUIDs();
            for(UUID uuid : uuids){
                for (giftList list : Gifts){
                    java.util.Map<String, Integer> cooldowns = new giftData().loadPlayerGifts(uuid);
                    if (cooldowns.get(list.getName())!=null){
                        String cd = String.valueOf(cooldowns.get(list.getName())).replace(".0", "");
                        int cooldown;
                        try{
                            cooldown=Integer.parseInt(cd);
                        }catch(NumberFormatException e){e.printStackTrace(); return;}
                        cooldown--;
                        if (cooldown>0)
                            new giftData().addOrUpdateGift(uuid, list.getName(), cooldown);
                        else new giftData().removeGift(uuid, list.getName());
                    }
                }
            }

        },(20L*60), (20L*60));


    }

}
