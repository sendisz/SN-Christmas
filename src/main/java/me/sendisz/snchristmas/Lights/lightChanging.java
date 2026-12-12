package me.sendisz.snchristmas.Lights;

import me.sendisz.snchristmas.Files.SQL.blockData;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class lightChanging {
    private static BukkitTask task;

    public void startChanging() {
        stopChanging();
        if (!new getValues().christmasLights()) return;
        long interval = Math.max(1L, new getValues().changeInterval()) * 20L;
        task = SNChristmas.getPlugin().getServer().getScheduler().runTaskTimer(SNChristmas.getPlugin(), () -> {
            if (!new getValues().christmasLights()) return;
            List<Material> blocks = new getValues().garlandBlocks();
            if (blocks.isEmpty()) return;
            for (Location location : new blockData().loadBlocks()) {
                if (location.getWorld() != null && location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
                    location.getBlock().setType(blocks.get(ThreadLocalRandom.current().nextInt(blocks.size())), false);
                }
            }
        }, interval, interval);
    }

    public void stopChanging() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
