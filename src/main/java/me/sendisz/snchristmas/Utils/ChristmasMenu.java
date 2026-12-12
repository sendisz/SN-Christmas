package me.sendisz.snchristmas.Utils;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class ChristmasMenu implements InventoryHolder {
    public enum Kind { CALENDAR, GIFTS, MANAGEMENT, LIGHTS }
    private final Kind kind;
    private final Inventory inventory;

    public ChristmasMenu(Kind kind, int size, String title) {
        this.kind = kind;
        inventory = Bukkit.createInventory(this, size, title);
    }
    public Inventory getInventory() { return inventory; }
    public static boolean matches(Inventory inventory, Kind kind) {
        return inventory.getHolder() instanceof ChristmasMenu menu && menu.kind == kind;
    }
}
