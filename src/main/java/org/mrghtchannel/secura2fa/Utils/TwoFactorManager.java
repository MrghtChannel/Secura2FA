package org.mrghtchannel.secura2fa.Utils;

import org.bukkit.entity.Player;
import org.mrghtchannel.secura2fa.Config.Data;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TwoFactorManager {

    private final Data data;
    private final RedisManager redis;
    private final Map<UUID, Boolean> verified = new ConcurrentHashMap<>();
    private final Map<UUID, String> pendingSecrets = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastNotify = new ConcurrentHashMap<>();
    private final Map<String, Long> usedCodes = new ConcurrentHashMap<>();

    public TwoFactorManager(Data data, RedisManager redis) {
        this.data = data;
        this.redis = redis;
    }

    public void onJoin(UUID uuid) {
        verified.put(uuid, false);
        pendingSecrets.remove(uuid);
    }

    public void onQuit(UUID uuid) {
        verified.remove(uuid);
        pendingSecrets.remove(uuid);
        lastNotify.remove(uuid);
    }

    public boolean isVerified(UUID uuid) {
        return Boolean.TRUE.equals(verified.get(uuid));
    }

    public void setVerified(UUID uuid, boolean value) {
        verified.put(uuid, value);
        if (value) {
            pendingSecrets.remove(uuid);
        }
    }

    public boolean isLocked(Player player) {
        return !isVerified(player.getUniqueId());
    }

    public boolean hasEnabled2FA(UUID uuid) {
        String key = data.getKey(uuid);
        return (key != null && !key.isEmpty()) || data.getTelegramChatId(uuid) != null;
    }

    public boolean usesTelegram(UUID uuid) {
        return data.getTelegramChatId(uuid) != null && !hasGoogleAuthenticator(uuid);
    }
    
    public boolean hasTelegram(UUID uuid) {
        return data.getTelegramChatId(uuid) != null;
    }

    public boolean hasGoogleAuthenticator(UUID uuid) {
        String key = data.getKey(uuid);
        return key != null && !key.isEmpty();
    }

    public String getSavedSecret(UUID uuid) {
        return data.getKey(uuid);
    }

    public void saveSecret(UUID uuid, String secret) {
        data.setKey(uuid, secret);
    }

    public boolean hasPendingSecret(UUID uuid) {
        return pendingSecrets.containsKey(uuid);
    }

    public String getPendingSecret(UUID uuid) {
        return pendingSecrets.get(uuid);
    }

    public void setPendingSecret(UUID uuid, String secret) {
        pendingSecrets.put(uuid, secret);
    }

    public String getSecretForVerify(UUID uuid) {
        String pending = pendingSecrets.get(uuid);
        if (pending != null && !pending.isEmpty()) {
            return pending;
        }
        return data.getKey(uuid);
    }

    public boolean shouldNotify(UUID uuid, long cooldownMs) {
        long now = System.currentTimeMillis();
        Long last = lastNotify.get(uuid);
        if (last != null && now - last < cooldownMs) {
            return false;
        }
        lastNotify.put(uuid, now);
        return true;
    }

    public boolean verifyAndConsume(UUID uuid, String secret, String code) {
        if (!TwoFAUtils.verifyCode(secret, code)) {
            return false;
        }
        String usedKey = "used:" + uuid + ":" + code;
        if (redis.isEnabled()) {
            String already = redis.get(usedKey);
            if (already != null) {
                return false;
            }
            redis.setEx(usedKey, 90L, "1");
        } else {
            long now = System.currentTimeMillis();
            cleanExpiredUsedCodes(now);
            String mapKey = uuid + ":" + code;
            Long expiry = usedCodes.get(mapKey);
            if (expiry != null && expiry > now) {
                return false;
            }
            usedCodes.put(mapKey, now + 90_000L);
        }
        return true;
    }

    private void cleanExpiredUsedCodes(long now) {
        usedCodes.entrySet().removeIf(e -> e.getValue() <= now);
    }
}
