package me.sendisz.snchristmas.Files.SQL;

import me.sendisz.snchristmas.SNChristmas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class dataBase {
    private final dataBaseManager dataBaseManager= SNChristmas.getPlugin().getDataBaseManager();

    public void saveOpenedDays(UUID playerUUID, List<Integer> openedDays) {
        String sql = "INSERT INTO AdventCalendar (UUID, OpenedDays) VALUES (?, ?) ON CONFLICT(UUID) DO UPDATE SET OpenedDays=excluded.OpenedDays";
        String openedDaysString = openedDays.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, playerUUID.toString());
            pstmt.setString(2, openedDaysString);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<Integer> loadOpenedDays(UUID playerUUID) {
        String sql = "SELECT OpenedDays FROM AdventCalendar WHERE UUID = ?";
        try (Connection conn = dataBaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, playerUUID.toString());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String openedDaysString = rs.getString("OpenedDays");
                if (openedDaysString == null || openedDaysString.isBlank()) return new ArrayList<>();
                return Arrays.stream(openedDaysString.split(","))
                        .map(Integer::valueOf)
                        .collect(Collectors.toList());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
    // -1 = already claimed, 0 = ordinary reward, positive = newly reached streak length.
    public int claim(UUID player, int day, java.time.LocalDate date, boolean trackStreak) throws SQLException {
        try (Connection conn = dataBaseManager.getConnection()) {
            conn.setAutoCommit(false);
            try (var read = conn.prepareStatement("SELECT OpenedDays, LastClaimDate, StreakLength FROM AdventCalendar WHERE UUID=?");
                 var write = conn.prepareStatement("REPLACE INTO AdventCalendar(UUID,OpenedDays,LastClaimDate,StreakLength) VALUES(?,?,?,?)")) {
                read.setString(1, player.toString());
                List<String> days = new ArrayList<>();
                java.time.LocalDate previous = null;
                int streak = 0;
                try (var row = read.executeQuery()) {
                    if (row.next()) {
                        String saved = row.getString(1);
                        if (saved != null && !saved.isBlank()) days.addAll(Arrays.asList(saved.split(",")));
                        if (row.getString(2) != null) previous = java.time.LocalDate.parse(row.getString(2));
                        streak = row.getInt(3);
                    }
                }
                if (days.contains(String.valueOf(day))) return -1;
                days.add(String.valueOf(day));
                boolean advance = trackStreak && (previous == null || date.isAfter(previous));
                if (advance) {
                    streak = date.minusDays(1).equals(previous) ? streak + 1 : 1;
                    previous = date;
                }
                write.setString(1, player.toString());
                write.setString(2, String.join(",", days));
                write.setString(3, trackStreak && previous != null ? previous.toString() : null);
                write.setInt(4, trackStreak ? streak : 0);
                write.executeUpdate();
                conn.commit();
                return advance ? streak : 0;
            }
        }
    }

    public void reset(UUID playerUUID, Integer day) {
        if (day == null) {
            executeDelete("DELETE FROM AdventCalendar WHERE UUID = ?", playerUUID.toString());
            return;
        }
        List<Integer> days = loadOpenedDays(playerUUID);
        days.removeIf(opened -> opened.equals(day));
        if (days.isEmpty()) executeDelete("DELETE FROM AdventCalendar WHERE UUID = ?", playerUUID.toString());
        else saveOpenedDays(playerUUID, days);
    }

    public void resetAll(Integer day) {
        if (day == null) {
            try (Connection conn = dataBaseManager.getConnection(); PreparedStatement statement = conn.prepareStatement("DELETE FROM AdventCalendar")) {
                statement.executeUpdate();
            } catch (SQLException exception) {
                exception.printStackTrace();
            }
            return;
        }
        for (UUID uuid : getAllPlayers()) reset(uuid, day);
    }

    private List<UUID> getAllPlayers() {
        List<UUID> players = new ArrayList<>();
        try (Connection conn = dataBaseManager.getConnection(); PreparedStatement statement = conn.prepareStatement("SELECT UUID FROM AdventCalendar"); ResultSet result = statement.executeQuery()) {
            while (result.next()) players.add(UUID.fromString(result.getString("UUID")));
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
        return players;
    }

    private void executeDelete(String sql, String uuid) {
        try (Connection conn = dataBaseManager.getConnection(); PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, uuid);
            statement.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }


}
