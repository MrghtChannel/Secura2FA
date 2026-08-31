package org.mrghtchannel.secura2fa.Listeners;

import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TelegramListener implements Runnable {
    private final Secura2fa plugin;
    private final Map<String, UUID> linkCodes = new ConcurrentHashMap<>();
    private final Map<String, LoginRequest> loginRequests = new ConcurrentHashMap<>();
    private final Map<String, Long> confirmedRequests = new ConcurrentHashMap<>();
    private volatile boolean running = true;
    private long offset;
    public TelegramListener(Secura2fa plugin) { this.plugin = plugin; }
    public void stop() { running = false; }
    public void createLinkCode(String code, UUID playerId) {
        linkCodes.put(code, playerId);
        plugin.getRedisManager().setEx("telegram:link:" + code, 300L, playerId.toString());
        Bukkit.getScheduler().runTaskLater(plugin, () -> linkCodes.remove(code, playerId), 20L * 60L * 5L);
    }
    public void requestLoginConfirmation(UUID playerId, long chatId, String playerName) {
        String requestId = UUID.randomUUID().toString();
        loginRequests.put(requestId, new LoginRequest(playerId, chatId, System.currentTimeMillis() + 120_000L));
        plugin.getRedisManager().setEx("telegram:login:" + requestId, 120L, playerId + "|" + chatId + "|" + (System.currentTimeMillis() + 120_000L));
        Bukkit.getScheduler().runTaskLater(plugin, () -> loginRequests.remove(requestId), 20L * 120L);
        plugin.getBotManager().requestLoginConfirmation(chatId, playerName, requestId);
    }
    @Override public void run() {
        String token = plugin.getPluginConfig().ReadYML("TelegramBotToken");
        int backoffSeconds = 1;
        while (running && token != null && !token.isBlank()) {
            try {
                HttpResponse<String> response = Unirest.get("https://api.telegram.org/bot" + token + "/getUpdates").queryString("offset", offset).queryString("timeout", 25).asString();
                if (response.getStatus() != 200) {
                    plugin.getLogger().warning("Telegram API returned HTTP " + response.getStatus() + ". Retrying in " + backoffSeconds + "s.");
                    Thread.sleep(backoffSeconds * 1000L);
                    backoffSeconds = Math.min(backoffSeconds * 2, 60); // exponential back-off, cap at 60s
                    continue;
                }
                backoffSeconds = 1; // reset on success
                JSONArray updates = new JSONObject(response.getBody()).optJSONArray("result");
                if (updates == null) continue;
                for (int i = 0; i < updates.length(); i++) { JSONObject update = updates.getJSONObject(i); offset = update.getLong("update_id") + 1; if (update.has("message")) handleMessage(update.getJSONObject("message")); else if (update.has("callback_query")) handleCallback(update.getJSONObject("callback_query")); }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                if (running) {
                    plugin.getLogger().warning("Telegram polling failed: " + e.getMessage() + ". Retrying in " + backoffSeconds + "s.");
                    try { Thread.sleep(backoffSeconds * 1000L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                    backoffSeconds = Math.min(backoffSeconds * 2, 60);
                }
            }
        }
    }
    private void handleMessage(JSONObject message) {
        String text = message.optString("text", "").trim();
        long chatId = message.getJSONObject("chat").getLong("id");
        if (!text.toLowerCase(Locale.ROOT).startsWith("/start")) return;
        String[] parts = text.split("\\s+", 2);
        if (parts.length < 2) { plugin.getBotManager().sendMessage(chatId, LangReader.UserTelegramStartWithoutCode); return; }
        String code = parts[1].trim().toUpperCase(Locale.ROOT);
        String redisPlayerId = plugin.getRedisManager().get("telegram:link:" + code);
        plugin.getRedisManager().delete("telegram:link:" + code);
        UUID playerId = redisPlayerId == null ? linkCodes.remove(code) : UUID.fromString(redisPlayerId);
        if (playerId == null) { plugin.getBotManager().sendMessage(chatId, LangReader.UserTelegramLinkCodeInvalid); return; }
        plugin.getData().linkTelegram(playerId, chatId);
        plugin.getBotManager().sendMessage(chatId, LangReader.UserTelegramLinkedBot);
        Bukkit.getScheduler().runTask(plugin, () -> {
            plugin.getTwoFactorManager().setVerified(playerId, true);
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) player.sendMessage(plugin.getPrefix() + LangReader.UserTelegramLinked);
        });
    }
    private void handleCallback(JSONObject callback) {
        long chatId = callback.getJSONObject("from").getLong("id");
        String[] parts = callback.optString("data").split(":", 3);
        if (parts.length != 2 && parts.length != 3 || !"login".equals(parts[0])) { plugin.getBotManager().answerCallback(callback.getString("id"), LangReader.UserTelegramLoginExpired); return; }
        String requestId = parts.length == 2 ? parts[1] : parts[2];
        LoginRequest request = loginRequests.remove(requestId);
        String redisRequest = plugin.getRedisManager().get("telegram:login:" + requestId);
        plugin.getRedisManager().delete("telegram:login:" + requestId);
        if (request == null && redisRequest != null) {
            String[] requestParts = redisRequest.split("\\|", 3);
            try { request = new LoginRequest(UUID.fromString(requestParts[0]), Long.parseLong(requestParts[1]), Long.parseLong(requestParts[2])); }
            catch (RuntimeException ignored) { request = null; }
        }
        if (request == null) {
            Long confirmedAt = confirmedRequests.get(requestId);
            boolean confirmed = confirmedAt != null && confirmedAt >= System.currentTimeMillis()
                    || plugin.getRedisManager().get("telegram:confirmed:" + requestId) != null;
            plugin.getBotManager().answerCallback(callback.getString("id"), confirmed ? LangReader.UserTelegramAlreadyAuthenticated : LangReader.UserTelegramLoginExpired);
            return;
        }
        if (request.chatId != chatId || request.expiresAt < System.currentTimeMillis()) { plugin.getBotManager().answerCallback(callback.getString("id"), LangReader.UserTelegramLoginExpired); return; }
        if (parts.length == 3 && "deny".equals(parts[1])) {
            LoginRequest deniedRequest = request;
            Bukkit.getScheduler().runTask(plugin, () -> {
                Player player = Bukkit.getPlayer(deniedRequest.playerId);
                if (player != null && player.isOnline()) {
                    player.kickPlayer(LangReader.UserTelegramLoginDenied);
                }
            });
            plugin.getBotManager().answerCallback(callback.getString("id"), LangReader.UserTelegramLoginDenied);
            return;
        }
        LoginRequest activeRequest = request;
        Bukkit.getScheduler().runTask(plugin, () -> {
            Player player = Bukkit.getPlayer(activeRequest.playerId);
            if (player == null || !player.isOnline()) {
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () ->
                    plugin.getBotManager().answerCallback(callback.getString("id"), LangReader.UserTelegramLoginExpired));
                return;
            }
            if (plugin.getTwoFactorManager().isVerified(activeRequest.playerId)) {
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () ->
                    plugin.getBotManager().answerCallback(callback.getString("id"), LangReader.UserTelegramAlreadyAuthenticated));
                return;
            }
            plugin.getTwoFactorManager().setVerified(activeRequest.playerId, true);
            player.sendMessage(plugin.getPrefix() + LangReader.UserTelegramLoginApproved);
            confirmedRequests.put(requestId, activeRequest.expiresAt);
            long remainingSeconds = Math.max(1L, (activeRequest.expiresAt - System.currentTimeMillis()) / 1000L);
            plugin.getRedisManager().setEx("telegram:confirmed:" + requestId, remainingSeconds, "1");
            Bukkit.getScheduler().runTaskLater(plugin, () -> confirmedRequests.remove(requestId), Math.max(1L, (activeRequest.expiresAt - System.currentTimeMillis()) / 50L));
            // Fire HTTP replies off the main thread
            final long messageId = callback.getJSONObject("message").getLong("message_id");
            final String callbackId = callback.getString("id");
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                plugin.getBotManager().answerCallback(callbackId, LangReader.UserTelegramLoginConfirmed);
                plugin.getBotManager().editMessage(chatId, messageId, LangReader.UserTelegramLoginConfirmed);
            });
        });
    }
    private record LoginRequest(UUID playerId, long chatId, long expiresAt) { }
}
