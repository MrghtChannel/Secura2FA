package org.mrghtchannel.secura2fa.Commands;

import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;
import java.security.SecureRandom;

public class CommandTelegram {
    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private final Secura2fa plugin;
    private final SecureRandom random = new SecureRandom();
    public CommandTelegram(Secura2fa plugin) { this.plugin = plugin; }
    public void execute(Player player) {
        if (!plugin.isTelegramConfigured()) { player.sendMessage(plugin.getPrefix() + LangReader.UserTelegramNotConfigured); return; }
        if (plugin.getData().getTelegramChatId(player.getUniqueId()) != null) { player.sendMessage(plugin.getPrefix() + LangReader.UserTelegramAlreadyLinked); return; }
        String code = createCode();
        plugin.getTelegramListener().createLinkCode(code, player.getUniqueId());
        String bot = plugin.getPluginConfig().ReadYML("TelegramBotUsername");
        String target = bot == null || bot.isBlank() ? "your Telegram bot" : "@" + bot.replace("@", "");
        String text = plugin.getPrefix() + LangReader.UserTelegramLinkStart.replace("%bot%", target);
        String[] messageParts = text.split("%code%", 2);
        TextComponent message = new TextComponent(ChatColor.translateAlternateColorCodes('&', messageParts[0]));
        TextComponent codeComponent = new TextComponent(code);
        codeComponent.setClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, code));
        codeComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(ChatColor.translateAlternateColorCodes('&', LangReader.UserTelegramCopyCode)).create()));
        message.addExtra(codeComponent);
        if (messageParts.length > 1) message.addExtra(ChatColor.translateAlternateColorCodes('&', messageParts[1]));
        player.spigot().sendMessage(message);
    }
    private String createCode() { StringBuilder code = new StringBuilder(8); for (int i = 0; i < 8; i++) code.append(ALPHABET[random.nextInt(ALPHABET.length)]); return code.toString(); }
}
