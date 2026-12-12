package me.sendisz.snchristmas.Update;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class updateListener implements Listener {
    private final updateChecker updater;

    public updateListener(updateChecker updater) {
        this.updater = updater;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        updater.checkForUpdates(event.getPlayer());
    }

}
