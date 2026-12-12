package me.sendisz.snchristmas.Calendar.Values;

import me.sendisz.snchristmas.SNChristmas;
import me.sendisz.snchristmas.Utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class setCalendar {

    public Calendar setValues() {
        Configuration config = SNChristmas.getPlugin().getConfig();
        FileConfiguration calendarConfig = SNChristmas.getPlugin().getCalendarConfig();
        Calendar calendar = new Calendar();
        int slots = normalizeInventorySize(config.getInt("calendar-gui.slots", 54));
        int days = Math.max(1, Math.min(config.getInt("calendar-settings.days", 25), slots));
        boolean randomize = config.getBoolean("calendar-gui.randomize-items", false);
        boolean centerDays = config.getBoolean("calendar-gui.center-days", true);
        List<Integer> centeredSlots = createCenteredSlots(
                slots,
                days,
                config.getInt("calendar-gui.items-per-row", 5)
        );

        List<Integer> randomizedSlots = new ArrayList<>();
        for (int slot = 0; slot < slots; slot++) randomizedSlots.add(slot);
        Collections.shuffle(randomizedSlots);

        for (int day = 1; day <= days; day++) {
            String dayPath = "calendar-days.day-" + day;
            List<String> rewards = calendarConfig.getStringList(dayPath + ".reward-commands");
            if (rewards.isEmpty()) {
                String legacyReward = calendarConfig.getString(dayPath + ".reward-command", "");
                if (!legacyReward.isBlank()) rewards = List.of(legacyReward);
            }

            String stateRoot = config.getBoolean("calendar-gui.use-default-values", false)
                    ? "calendar-items" : dayPath;
            Configuration source = config.getBoolean("calendar-gui.use-default-values", false) ? config : calendarConfig;
            Map<String, String> placeholders = Map.of("%day%", String.valueOf(day));
            ItemStack unavailable = buildState(source.getConfigurationSection(stateRoot + ".not-available"), Material.BARRIER, placeholders);
            ItemStack available = buildState(source.getConfigurationSection(stateRoot + ".available"), Material.GREEN_WOOL, placeholders);
            ItemStack taken = buildState(source.getConfigurationSection(stateRoot + ".already-taken"), Material.LIME_DYE, placeholders);

            int slot;
            if (randomize) slot = randomizedSlots.get(day - 1);
            else if (centerDays) slot = centeredSlots.get(day - 1);
            else slot = calendarConfig.getInt(dayPath + ".slot", day - 1);
            if (slot < 0 || slot >= slots) {
                SNChristmas.getPlugin().getLogger().warning("Calendar day " + day + " has invalid slot " + slot + " and was skipped.");
                continue;
            }
            calendar.addDay(new dayValues(day, slot, rewards, unavailable, available, taken));
        }
        return calendar;
    }

    private ItemStack buildState(ConfigurationSection section, Material fallback, Map<String, String> placeholders) {
        return ItemFactory.build(section, fallback, placeholders);
    }

    private int normalizeInventorySize(int requested) {
        int normalized = Math.max(9, Math.min(54, requested));
        return ((normalized + 8) / 9) * 9;
    }

    private List<Integer> createCenteredSlots(int inventorySize, int days, int configuredItemsPerRow) {
        int inventoryRows = inventorySize / 9;
        int minimumColumns = (int) Math.ceil(days / (double) inventoryRows);
        int columns = Math.max(minimumColumns, Math.max(1, Math.min(9, configuredItemsPerRow)));
        int requiredRows = (int) Math.ceil(days / (double) columns);
        int startRow = Math.max(0, (inventoryRows - requiredRows + 1) / 2);
        List<Integer> slots = new ArrayList<>(days);

        int remaining = days;
        for (int row = 0; row < requiredRows; row++) {
            int itemsInRow = Math.min(columns, remaining);
            int startColumn = (9 - itemsInRow) / 2;
            for (int column = 0; column < itemsInRow; column++) {
                slots.add((startRow + row) * 9 + startColumn + column);
            }
            remaining -= itemsInRow;
        }
        return slots;
    }
}
