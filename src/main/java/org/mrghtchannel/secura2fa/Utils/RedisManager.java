package org.mrghtchannel.secura2fa.Utils;

import org.mrghtchannel.secura2fa.Config.Config;
import redis.clients.jedis.Jedis;

public final class RedisManager {
    private static final String PREFIX = "secura2fa:";
    private final boolean enabled;
    private final String host;
    private final int port;
    private final String password;
    private final int database;

    public RedisManager(Config config) {
        enabled = Boolean.parseBoolean(config.ReadYML("RedisUse"));
        host = value(config.ReadYML("RedisHost"), "127.0.0.1");
        port = integer(config.ReadYML("RedisPort"), 6379);
        password = config.ReadYML("RedisPassword");
        database = integer(config.ReadYML("RedisDatabase"), 0);
    }

    public boolean isEnabled() { return enabled; }
    public String get(String key) { return execute(jedis -> jedis.get(PREFIX + key), null); }
    public void set(String key, String value) { execute(jedis -> { jedis.set(PREFIX + key, value); return null; }, null); }
    public void setEx(String key, long seconds, String value) { execute(jedis -> { jedis.setex(PREFIX + key, seconds, value); return null; }, null); }
    public void delete(String key) { execute(jedis -> { jedis.del(PREFIX + key); return null; }, null); }

    private <T> T execute(RedisOperation<T> operation, T fallback) {
        if (!enabled) return fallback;
        try (Jedis jedis = new Jedis(host, port)) {
            if (password != null && !password.isBlank()) jedis.auth(password);
            if (database != 0) jedis.select(database);
            return operation.run(jedis);
        } catch (Exception ignored) {
            return fallback;
        }
    }
    private static String value(String value, String fallback) { return value == null || value.isBlank() ? fallback : value; }
    private static int integer(String value, int fallback) { try { return Integer.parseInt(value); } catch (Exception ignored) { return fallback; } }
    @FunctionalInterface private interface RedisOperation<T> { T run(Jedis jedis); }
}
