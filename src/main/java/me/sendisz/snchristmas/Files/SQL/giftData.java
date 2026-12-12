package me.sendisz.snchristmas.Files.SQL;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import me.sendisz.snchristmas.SNChristmas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class giftData {

    private final dataBaseManager dataBaseManager= SNChristmas.getPlugin().getDataBaseManager();
    private final Gson gson = new Gson();

    public void savePlayerGifts(UUID playerUUID, Map<String, Integer> gifts) {
        String sql = "REPLACE INTO PlayerGifts (UUID, Gifts) VALUES (?, ?)";
        String giftsJson = gson.toJson(gifts); // Serialize the HashMap to JSON
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, playerUUID.toString());
            pstmt.setString(2, giftsJson);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Integer> loadPlayerGifts(UUID playerUUID) {
        String sql = "SELECT Gifts FROM PlayerGifts WHERE UUID = ?";
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, playerUUID.toString());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String giftsJson = rs.getString("Gifts");
                Map<String, Integer> gifts = gson.fromJson(giftsJson, new TypeToken<Map<String, Integer>>() { }.getType());
                return gifts == null ? new HashMap<>() : gifts;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new HashMap<>();
    }

    public void addOrUpdateGift(UUID playerUUID, String giftName, int cooldownMinutes) {
        Map<String, Integer> gifts = loadPlayerGifts(playerUUID);
        gifts.put(giftName, cooldownMinutes);
        savePlayerGifts(playerUUID, gifts);
    }

    public void removeGift(UUID playerUUID, String giftName) {
        Map<String, Integer> gifts = loadPlayerGifts(playerUUID);
        if (gifts.containsKey(giftName)) {
            gifts.remove(giftName);
            savePlayerGifts(playerUUID, gifts);
        }
    }

    public List<UUID> getAllPlayerUUIDs() {
        List<UUID> uuids = new ArrayList<>();
        String sql = "SELECT UUID FROM PlayerGifts";

        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String uuidString = rs.getString("UUID");
                uuids.add(UUID.fromString(uuidString));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return uuids;
    }

    public void reset(UUID playerUUID, String giftName) {
        if (giftName == null) {
            deletePlayer(playerUUID);
        } else {
            removeGift(playerUUID, giftName);
        }
    }

    public void resetAll(String giftName) {
        if (giftName == null) {
            try (Connection conn = dataBaseManager.getConnection(); PreparedStatement statement = conn.prepareStatement("DELETE FROM PlayerGifts")) {
                statement.executeUpdate();
            } catch (SQLException exception) {
                exception.printStackTrace();
            }
            return;
        }
        for (UUID uuid : getAllPlayerUUIDs()) removeGift(uuid, giftName);
    }

    private void deletePlayer(UUID playerUUID) {
        try (Connection conn = dataBaseManager.getConnection(); PreparedStatement statement = conn.prepareStatement("DELETE FROM PlayerGifts WHERE UUID = ?")) {
            statement.setString(1, playerUUID.toString());
            statement.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }
}
