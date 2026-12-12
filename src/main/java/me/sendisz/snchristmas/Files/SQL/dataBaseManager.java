package me.sendisz.snchristmas.Files.SQL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dataBaseManager {

    private final String dbFilePath;

    public dataBaseManager(String dbFilePath) {
        this.dbFilePath = dbFilePath;
    }

    public Connection getConnection() throws SQLException {
        // SQLite connection URL
        String url = "jdbc:sqlite:" + dbFilePath;
        return DriverManager.getConnection(url);
    }

}
