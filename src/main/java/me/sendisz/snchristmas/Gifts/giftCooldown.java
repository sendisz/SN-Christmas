package me.sendisz.snchristmas.Gifts;

import me.sendisz.snchristmas.Files.SQL.giftData;
import org.bukkit.entity.Player;

public class giftCooldown {

    public int Cooldown(Player p, String name){
        if (new giftData().loadPlayerGifts(p.getUniqueId())!=null&&new giftData().loadPlayerGifts(p.getUniqueId()).get(name)!=null) {
            String cd = String.valueOf(new giftData().loadPlayerGifts(p.getUniqueId()).get(name)).replace(".0", "");
            int cooldown;
            try{
                cooldown=Integer.parseInt(cd);
            }catch(NumberFormatException e){e.printStackTrace(); return 0;}

            return cooldown;
        }
        else return 0;
    }
}
