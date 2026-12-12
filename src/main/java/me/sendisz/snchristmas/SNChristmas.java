package me.sendisz.snchristmas;

import me.sendisz.snchristmas.Calendar.GUI.calendarListener;
import me.sendisz.snchristmas.Calendar.Values.Calendar;
import me.sendisz.snchristmas.Calendar.Values.setCalendar;
import me.sendisz.snchristmas.Calendar.registerCommands;
import me.sendisz.snchristmas.Commands.christmasCommand;
import me.sendisz.snchristmas.Commands.christmasTC;
import me.sendisz.snchristmas.Files.SQL.dataBaseManager;
import me.sendisz.snchristmas.Files.calendarFile;
import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.Gifts.giftGUI.giftListener;
import me.sendisz.snchristmas.Gifts.giftList.createList;
import me.sendisz.snchristmas.Gifts.giftList.giftList;
import me.sendisz.snchristmas.Gifts.giftScheduler;
import me.sendisz.snchristmas.Lights.Listeners.itemClick;
import me.sendisz.snchristmas.Lights.Listeners.itemDrop;
import me.sendisz.snchristmas.Lights.Teleporter.teleporterListener;
import me.sendisz.snchristmas.Lights.lightChanging;
import me.sendisz.snchristmas.Management.managementListener;
import me.sendisz.snchristmas.Update.updateChecker;
import me.sendisz.snchristmas.Update.updateListener;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SNChristmas extends JavaPlugin {

    private static SNChristmas plugin = null;
    private FileConfiguration langConfig = null;
    private FileConfiguration calendarConfig = null;
    private Calendar C = null;
    private dataBaseManager dataBaseManager;
    private giftList[] Gifts;
    private updateChecker updater;
    private me.sendisz.snchristmas.Management.GiftEditor giftEditor;
    public me.sendisz.snchristmas.Management.GiftEditor getGiftEditor() { return giftEditor; }

    @Override
    public void onEnable() {
        plugin=this;

        //config
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();
        // Read merged sections back so new GUI buttons work on the first upgraded startup.
        reloadConfig();

        //database
        File dataFolder = getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        dataBaseManager = new dataBaseManager(new File(dataFolder, "data.db").getAbsolutePath());
        createTables();

        //lang.yml
        langConfig=new langFile().loadLangFile();

        //update
        updater = new updateChecker(this);
        reloadUpdater();

        //Calendar
        calendarConfig=new calendarFile().loadCalendarFile();
        C=new setCalendar().setValues();

        //light changing
        new lightChanging().startChanging();

        //gifts
        File giftFolder = new File(getDataFolder(), "gifts");
        if (!giftFolder.exists())
            giftFolder.mkdir();
        installExampleGift(giftFolder);
        Gifts=new createList().Create();
        new giftScheduler().Scheduler();

        //commands
        getCommand("sn-christmas").setExecutor(new christmasCommand());
        getCommand("sn-christmas").setTabCompleter(new christmasTC());
        new registerCommands().registerCalendarCommand(new getValues().getAdditionalCmds(), "calendar");
        new registerCommands().registerCalendarCommand(new getValues().getGiftsCommands(), "gifts");

        //listeners
        giftEditor = new me.sendisz.snchristmas.Management.GiftEditor(this);
        getServer().getPluginManager().registerEvents(giftEditor, this);
        //getServer().getPluginManager().registerEvents(new additionalCommands(), this);
        getServer().getPluginManager().registerEvents(new calendarListener(), this);
        getServer().getPluginManager().registerEvents(new itemDrop(), this);
        getServer().getPluginManager().registerEvents(new itemClick(), this);
        getServer().getPluginManager().registerEvents(new teleporterListener(), this);
        getServer().getPluginManager().registerEvents(new giftListener(), this);
        getServer().getPluginManager().registerEvents(new updateListener(updater), this);
        getServer().getPluginManager().registerEvents(new managementListener(), this);
    }

    @Override
    public void onDisable() {
        new lightChanging().stopChanging();
        for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
            if (christmasCommand.editor_list.contains(player.getUniqueId())) new me.sendisz.snchristmas.Lights.manageInventory().returnInv(player);
        }
        christmasCommand.editor_list.clear();
    }
    public static SNChristmas getPlugin(){return plugin;}
    public void reloadUpdater() { updater.reload(); }
    //lang.yml
    public FileConfiguration getLangConfig() {return langConfig;}
    public void setLangConfig(FileConfiguration langConfig){this.langConfig=langConfig;}
    //calendar.yml
    public FileConfiguration getCalendarConfig() {return calendarConfig;}
    public void setCalendarConfig(FileConfiguration calendarConfig){this.calendarConfig=calendarConfig;}
    public Calendar getCalendar(){return C;}
    public void setCalendar(Calendar C){this.C=C;}
    //gifts
    public giftList[] getGifts(){return Gifts;}
    public giftList[] reloadGifts(){
        Gifts=new createList().Create();
        return Gifts;
    }
    private void installExampleGift(File giftFolder) {
        if (!getConfig().getBoolean("example-gift.create-on-first-start", true)) return;
        File exampleGift = new File(giftFolder, "christmas-crate.yml");
        if (exampleGift.exists()) return;
        saveResource("gifts/christmas-crate.yml", false);
        getLogger().info("Created the editable example gift: gifts/christmas-crate.yml");
    }
    //database
    private void createTables() {
        String calendarTable = "CREATE TABLE IF NOT EXISTS AdventCalendar (UUID TEXT PRIMARY KEY, OpenedDays TEXT)";
        String blockTable = "CREATE TABLE IF NOT EXISTS BlockData ("
                + "World TEXT,"
                + "X INTEGER, "
                + "Y INTEGER, "
                + "Z INTEGER)";
        String giftTable = "CREATE TABLE IF NOT EXISTS PlayerGifts (" +
                "UUID TEXT PRIMARY KEY, " +
                "Gifts TEXT NOT NULL)";
        try (Connection conn = dataBaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(calendarTable);
            java.util.Set<String> columns = new java.util.HashSet<>();
            try (var rows = stmt.executeQuery("PRAGMA table_info(AdventCalendar)")) {
                while (rows.next()) columns.add(rows.getString("name"));
            }
            if (!columns.contains("LastClaimDate")) stmt.executeUpdate("ALTER TABLE AdventCalendar ADD COLUMN LastClaimDate TEXT");
            if (!columns.contains("StreakLength")) stmt.executeUpdate("ALTER TABLE AdventCalendar ADD COLUMN StreakLength INTEGER DEFAULT 0");
            stmt.executeUpdate(blockTable);
            stmt.executeUpdate(giftTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public dataBaseManager getDataBaseManager(){return dataBaseManager;}
}
