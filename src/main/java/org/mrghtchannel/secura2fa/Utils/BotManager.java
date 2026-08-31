package org.mrghtchannel.secura2fa.Utils;

import kong.unirest.Unirest;
import org.json.JSONArray;
import org.json.JSONObject;
import org.bukkit.ChatColor;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;

public class BotManager {
    private final Secura2fa plugin;
    public BotManager(Secura2fa plugin) { this.plugin = plugin; }
    private String apiUrl() { String token = plugin.getPluginConfig().ReadYML("TelegramBotToken"); return token == null || token.isBlank() ? null : "https://api.telegram.org/bot" + token; }
    public void sendMessage(long chatId, String text) { String api = apiUrl(); if (api != null) Unirest.post(api + "/sendMessage").field("chat_id", Long.toString(chatId)).field("text", plain(text)).asEmpty(); }
    public void requestLoginConfirmation(long chatId, String playerName, String requestId) {
        String api = apiUrl(); if (api == null) return;
        JSONObject allow = new JSONObject().put("text", "✅ " + plain(LangReader.UserTelegramConfirmButton)).put("callback_data", "login:" + requestId);
        JSONObject deny = new JSONObject().put("text", "❌ " + plain(LangReader.UserTelegramDenyButton)).put("callback_data", "login:deny:" + requestId);
        JSONObject keyboard = new JSONObject().put("inline_keyboard", new JSONArray().put(new JSONArray().put(allow).put(deny)));
        String text = LangReader.UserTelegramLoginRequest.replace("%player%", playerName);
        Unirest.post(api + "/sendMessage").field("chat_id", Long.toString(chatId)).field("text", plain(text)).field("reply_markup", keyboard.toString()).asEmpty();
    }
    public void answerCallback(String callbackId, String text) { String api = apiUrl(); if (api != null) Unirest.post(api + "/answerCallbackQuery").field("callback_query_id", callbackId).field("text", plain(text)).asEmpty(); }
    public void editMessage(long chatId, long messageId, String text) {
        String api = apiUrl();
        if (api != null) Unirest.post(api + "/editMessageText").field("chat_id", Long.toString(chatId))
                .field("message_id", Long.toString(messageId)).field("text", plain(text)).asEmpty();
    }
    private String plain(String text) { return ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', text)); }
}
