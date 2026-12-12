package me.sendisz.snchristmas.Lights.Listeners;

import me.sendisz.snchristmas.Files.SQL.blockData;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Lights.createEditor;
import me.sendisz.snchristmas.Lights.Teleporter.teleporterGUI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import static me.sendisz.snchristmas.Commands.christmasCommand.editor_list;

public class itemClick implements Listener {

    @EventHandler
    public void onClick(PlayerInteractEvent e){

        Player p = e.getPlayer();
        if (editor_list.contains(p.getUniqueId())) {
            e.setCancelled(true);
            if (new createEditor().isTool(e.getItem(), "teleporter")) {
                new teleporterGUI().Open(p, 1);
            }else if (new createEditor().isTool(e.getItem(), "lights") && e.getClickedBlock() != null){
                String world = e.getClickedBlock().getWorld().getName();
                int x = e.getClickedBlock().getX();
                int y = e.getClickedBlock().getY();
                int z = e.getClickedBlock().getZ();
                switch(e.getAction()) {
                    case RIGHT_CLICK_BLOCK -> {
                        if (!new blockData().loadBlocks().contains(e.getClickedBlock().getLocation())) {
                            new blockData().saveBlockData(world, x, y, z);
                            String msg = replaceMsg(new langFile().getMessage("ADDED-LIGHT"),
                                    world, x,y,z);
                            p.sendMessage(new getValues().getPrefix()+msg);
                        } else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("ALREADY-ADDED"));
                    }
                    case LEFT_CLICK_BLOCK -> {
                        if (new blockData().loadBlocks().contains(e.getClickedBlock().getLocation())) {
                            new blockData().deleteBlock(world,x,y,z);
                            String msg = replaceMsg(new langFile().getMessage("REMOVED-LIGHT"),
                                    world, x,y,z);
                            p.sendMessage(new getValues().getPrefix()+msg);
                        }else p.sendMessage(new getValues().getPrefix()+new langFile().getMessage("BLOCK-IS-NOT-A-LIGHT"));
                    }
                }
            }
        }

    }
    private String replaceMsg(String s, String world, int x, int y, int z){
        s = s.replace("%world%", world);
        s = s.replace("%x%", x + "");
        s = s.replace("%y%", y + "");
        s = s.replace("%z%", z + "");
        return s;
    }
}
