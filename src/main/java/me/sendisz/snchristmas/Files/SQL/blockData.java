package me.sendisz.snchristmas.Files.SQL;

import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class blockData {

    private final dataBaseManager dataBaseManager= SNChristmas.getPlugin().getDataBaseManager();

    public void saveBlockData(String world, int x, int y, int z) {
        String sql = "INSERT INTO BlockData (World, X, Y, Z) VALUES ( ?, ?, ?, ?)";
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, world);
            pstmt.setInt(2, x);
            pstmt.setInt(3, y);
            pstmt.setInt(4, z);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<Location> loadBlocks() {
        List<Location> locations = new ArrayList<>();
        String sql = "SELECT World, X, Y, Z FROM BlockData";
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String world = rs.getString("World");
                int x = rs.getInt("X");
                int y = rs.getInt("Y");
                int z = rs.getInt("Z");
                Location loc = new Location(Bukkit.getWorld(world), x,y,z);
                locations.add(loc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locations;
    }
    public void deleteBlock(String world, int x, int y, int z) {
        String sql = "DELETE FROM BlockData WHERE World = ? AND X = ? AND Y = ? AND Z = ?";
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, world);
            pstmt.setInt(2, x);
            pstmt.setInt(3, y);
            pstmt.setInt(4, z);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void clearAllBlocks() {
        String sql = "DELETE FROM BlockData";
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
