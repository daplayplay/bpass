package com.example.battlepass.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class SqliteStorage {

    private final File dbFile;
    private Connection connection;

    public SqliteStorage(File dbFile) {
        this.dbFile = dbFile;
    }

    public synchronized void initialize() throws SQLException {
        File parent = dbFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
        this.connection = DriverManager.getConnection(url);

        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL;");
            stmt.execute("PRAGMA synchronous=NORMAL;");
            stmt.execute("CREATE TABLE IF NOT EXISTS battlepass_claims (player_uuid TEXT NOT NULL, day INTEGER NOT NULL, claimed_at INTEGER NOT NULL, PRIMARY KEY (player_uuid, day));");
        }
    }

    public synchronized Set<Integer> getClaimedDays(UUID playerUuid) throws SQLException {
        Set<Integer> days = new HashSet<>();
        String sql = "SELECT day FROM battlepass_claims WHERE player_uuid = ? ORDER BY day ASC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerUuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    days.add(rs.getInt("day"));
                }
            }
        }
        return days;
    }

    public synchronized boolean tryInsertClaim(UUID playerUuid, int day) throws SQLException {
        String sql = "INSERT OR IGNORE INTO battlepass_claims (player_uuid, day, claimed_at) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerUuid.toString());
            ps.setInt(2, day);
            ps.setLong(3, Instant.now().getEpochSecond());
            return ps.executeUpdate() > 0;
        }
    }

    public synchronized boolean deleteClaim(UUID playerUuid, int day) throws SQLException {
        String sql = "DELETE FROM battlepass_claims WHERE player_uuid = ? AND day = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, playerUuid.toString());
            ps.setInt(2, day);
            return ps.executeUpdate() > 0;
        }
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
