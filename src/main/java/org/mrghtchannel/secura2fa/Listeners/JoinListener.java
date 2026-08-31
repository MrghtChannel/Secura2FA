package org.mrghtchannel.secura2fa.Listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;
import org.mrghtchannel.secura2fa.Utils.TwoFactorManager;

public class JoinListener implements Listener {

    private final Secura2fa plugin;

    public JoinListener(Secura2fa plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        TwoFactorManager manager = plugin.getTwoFactorManager();
        manager.onJoin(player.getUniqueId());

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline() || manager.isVerified(player.getUniqueId())) {
                return;
            }
            if (manager.hasEnabled2FA(player.getUniqueId())) {
                if (manager.hasTelegram(player.getUniqueId()) && plugin.isTelegramConfigured()) {
                    Long chatId = plugin.getData().getTelegramChatId(player.getUniqueId());
                    if (chatId != null) plugin.getTelegramListener().requestLoginConfirmation(player.getUniqueId(), chatId, player.getName());
                    player.sendMessage(plugin.getPrefix() + LangReader.UserTelegramLoginNeeded);
                }
                if (manager.hasGoogleAuthenticator(player.getUniqueId())) {
                    player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyNeeded);
                }
            } else {
                player.sendMessage(plugin.getPrefix() + LangReader.UserNotSetup);
            }
        }, 1L);
    }
}
