package org.mrghtchannel.secura2fa.Listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;

import java.util.Locale;

public class CommandListener implements Listener {

    private final Secura2fa plugin;

    public CommandListener(Secura2fa plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getTwoFactorManager().isLocked(player)) {
            return;
        }

        String message = event.getMessage().trim();
        if (message.startsWith("/")) {
            message = message.substring(1);
        }
        String normalized = message.toLowerCase(Locale.ROOT).trim();
        if (normalized.startsWith("secura2fa:")) {
            normalized = normalized.substring("secura2fa:".length());
        }
        if (isAllowed(normalized)) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(plugin.getPrefix() + LangReader.UserCommandBlocked);
    }

    private boolean isAllowed(String command) {
        if (command.equals("2fa") || command.equals("twofa")) {
            return true;
        }
        if (command.equals("2fa go") || command.equals("twofa go")) {
            return true;
        }
        if (command.equals("2fa te") || command.equals("twofa te")) {
            return true;
        }
        return command.matches("^(2fa|twofa) go \\d{6}$");
    }
}
