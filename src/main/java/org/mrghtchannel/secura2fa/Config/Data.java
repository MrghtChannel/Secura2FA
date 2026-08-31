package org.mrghtchannel.secura2fa.Config;

import org.bukkit.event.Listener;
import java.io.File;
import java.sql.*;
import java.util.UUID;
import org.mrghtchannel.secura2fa.Utils.RedisManager;
import org.mrghtchannel.secura2fa.Utils.SecretEncryptor;

public class Data implements Listener {

    private String DBHost, DBPort, DBName, DBUsername, DBPw;
    private boolean DBUse;
    private final RedisManager redis;
    private final SecretEncryptor encryptor;
    private final String folderPath = "plugins/2FA/data";
    private final String databasePath = "plugins/2FA/data/data.db";

    public Data(boolean dbuse, String dbhost, String dbport, String dbname, String dbusername, String dbpw,
                RedisManager redis, SecretEncryptor encryptor) {
        this.DBUse = dbuse;
        this.DBHost = dbhost;
        this.DBPort = dbport;
        this.DBName = dbname;
        this.DBUsername = dbusername;
        this.DBPw = dbpw;
        this.redis = redis;
        this.encryptor = encryptor;
        createFolder();
        createTable();
    }

    private void createFolder() {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    public Connection connect() throws SQLException {
        if (DBUse) {
            String url = "jdbc:mysql://" + DBHost + ":" + DBPort + "/" + DBName;
            return DriverManager.getConnection(url, DBUsername, DBPw);
        } else {
            return connectLocal();
        }
    }

    private Connection connectLocal() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
    }

    private void createTable() {
        String sqlKey, sqlIP, sqlTelegram;
        if (DBUse) {
            sqlKey = "CREATE TABLE IF NOT EXISTS `keys` ("
                    + "`uuid` VARCHAR(36) PRIMARY KEY,"
                    + "`key` VARCHAR(255)"
                    + ");";
            sqlIP = "CREATE TABLE IF NOT EXISTS `ips` ("
                    + "`uuid` VARCHAR(36) PRIMARY KEY,"
                    + "`ip` VARCHAR(255),"
                    + "`login` VARCHAR(255)"
                    + ");";
            sqlTelegram = "CREATE TABLE IF NOT EXISTS `telegram_links` ("
                    + "`uuid` VARCHAR(36) PRIMARY KEY,"
                    + "`chat_id` BIGINT UNIQUE"
                    + ");";
        } else {
            sqlKey = "CREATE TABLE IF NOT EXISTS keys ("
                    + "uuid TEXT PRIMARY KEY,"
                    + "key TEXT"
                    + ");";
            sqlIP = "CREATE TABLE IF NOT EXISTS ips ("
                    + "uuid TEXT PRIMARY KEY,"
                    + "ip TEXT,"
                    + "login TEXT"
                    + ");";
            sqlTelegram = "CREATE TABLE IF NOT EXISTS telegram_links ("
                    + "uuid TEXT PRIMARY KEY,"
                    + "chat_id INTEGER UNIQUE"
                    + ");";
        }

        try (Connection connection = connect();
             PreparedStatement stmtKeys = connection.prepareStatement(sqlKey);
             PreparedStatement stmtIPs = connection.prepareStatement(sqlIP);
             PreparedStatement stmtTelegram = connection.prepareStatement(sqlTelegram)) {

            stmtKeys.execute();
            stmtIPs.execute();
            stmtTelegram.execute();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getKey(UUID uuid) {
        String cached = redis.get("key:" + uuid);
        if (cached != null) return decryptAndMigrateKey(uuid, cached);
        String sql = DBUse ? "SELECT `key` FROM `keys` WHERE `uuid` = ?" : "SELECT key FROM keys WHERE uuid = ?";
        try (Connection connection = connect();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String key = rs.getString("key");
                if (key == null) return null;
                return decryptAndMigrateKey(uuid, key);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void setKey(UUID uuid, String key) {
        String encryptedKey = encryptor.encrypt(key);
        redis.set("key:" + uuid, encryptedKey);
        String sql = "INSERT INTO `keys` (`uuid`, `key`) VALUES (?, ?) ON DUPLICATE KEY UPDATE `key` = VALUES(`key`);";
        if (!DBUse) {
            sql = "INSERT INTO keys (uuid, key) VALUES (?, ?) ON CONFLICT(uuid) DO UPDATE SET key = EXCLUDED.key;";
        }
        try (Connection connection = connect();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, encryptedKey);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setIP(UUID uuid, String ip, String login) {
        String sql = "INSERT INTO `ips` (`uuid`, `ip`, `login`) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE `ip` = VALUES(`ip`), `login` = VALUES(`login`);";
        if (!DBUse) {
            sql = "INSERT INTO ips (uuid, ip, login) VALUES (?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET ip = EXCLUDED.ip, login = EXCLUDED.login;";
        }
        try (Connection connection = connect();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, ip);
            stmt.setString(3, login);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getIP(UUID uuid) {
        String sql = DBUse ? "SELECT `ip` FROM `ips` WHERE `uuid` = ?" : "SELECT ip FROM ips WHERE uuid = ?";
        try (Connection connection = connect();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("ip");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getLogin(UUID uuid) {
        String sql = DBUse ? "SELECT `login` FROM `ips` WHERE `uuid` = ?" : "SELECT login FROM ips WHERE uuid = ?";
        try (Connection connection = connect();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("login");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void remove(UUID uuid) {
        Long telegramChatId = getTelegramChatId(uuid);
        redis.delete("key:" + uuid);
        redis.delete("telegram:uuid:" + uuid);
        if (telegramChatId != null) redis.delete("telegram:chat:" + telegramChatId);
        String sqlDeleteKey = "DELETE FROM `keys` WHERE `uuid` = ?";
        String sqlDeleteIP = "DELETE FROM `ips` WHERE `uuid` = ?";
        String sqlDeleteTelegram = "DELETE FROM `telegram_links` WHERE `uuid` = ?";
        if (!DBUse) {
            sqlDeleteKey = "DELETE FROM keys WHERE uuid = ?";
            sqlDeleteIP = "DELETE FROM ips WHERE uuid = ?";
            sqlDeleteTelegram = "DELETE FROM telegram_links WHERE uuid = ?";
        }
        try (Connection connection = connect();
             PreparedStatement stmtDeleteKey = connection.prepareStatement(sqlDeleteKey);
             PreparedStatement stmtDeleteIP = connection.prepareStatement(sqlDeleteIP);
             PreparedStatement stmtDeleteTelegram = connection.prepareStatement(sqlDeleteTelegram)) {
            stmtDeleteKey.setString(1, uuid.toString());
            stmtDeleteIP.setString(1, uuid.toString());
            stmtDeleteTelegram.setString(1, uuid.toString());
            stmtDeleteKey.executeUpdate();
            stmtDeleteIP.executeUpdate();
            stmtDeleteTelegram.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Converts legacy plaintext secrets to encrypted storage on their first read.
     * Redis receives only encrypted values as well.
     */
    private String decryptAndMigrateKey(UUID uuid, String storedKey) {
        String secret = encryptor.decrypt(storedKey);
        if (!encryptor.isEncrypted(storedKey)) {
            setKey(uuid, secret);
        } else {
            redis.set("key:" + uuid, storedKey);
        }
        return secret;
    }

    public Long getTelegramChatId(UUID uuid) {
        String cached = redis.get("telegram:uuid:" + uuid);
        if (cached != null) try { return Long.parseLong(cached); } catch (NumberFormatException ignored) { redis.delete("telegram:uuid:" + uuid); }
        String sql = DBUse ? "SELECT `chat_id` FROM `telegram_links` WHERE `uuid` = ?" : "SELECT chat_id FROM telegram_links WHERE uuid = ?";
        try (Connection connection = connect(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) return null;
            long chatId = rs.getLong("chat_id");
            redis.set("telegram:uuid:" + uuid, Long.toString(chatId));
            redis.set("telegram:chat:" + chatId, uuid.toString());
            return chatId;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public UUID getUuidByTelegramChatId(long chatId) {
        String cached = redis.get("telegram:chat:" + chatId);
        if (cached != null) try { return UUID.fromString(cached); } catch (IllegalArgumentException ignored) { redis.delete("telegram:chat:" + chatId); }
        String sql = DBUse ? "SELECT `uuid` FROM `telegram_links` WHERE `chat_id` = ?" : "SELECT uuid FROM telegram_links WHERE chat_id = ?";
        try (Connection connection = connect(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, chatId);
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) return null;
            UUID uuid = UUID.fromString(rs.getString("uuid"));
            redis.set("telegram:uuid:" + uuid, Long.toString(chatId));
            redis.set("telegram:chat:" + chatId, uuid.toString());
            return uuid;
        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void linkTelegram(UUID uuid, long chatId) {
        Long oldChatId = getTelegramChatId(uuid);
        if (oldChatId != null && oldChatId != chatId) redis.delete("telegram:chat:" + oldChatId);
        redis.set("telegram:uuid:" + uuid, Long.toString(chatId));
        redis.set("telegram:chat:" + chatId, uuid.toString());
        String sql = DBUse
                ? "INSERT INTO `telegram_links` (`uuid`, `chat_id`) VALUES (?, ?) ON DUPLICATE KEY UPDATE `chat_id` = VALUES(`chat_id`)"
                : "INSERT INTO telegram_links (uuid, chat_id) VALUES (?, ?) ON CONFLICT(uuid) DO UPDATE SET chat_id = excluded.chat_id";
        try (Connection connection = connect(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setLong(2, chatId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
