package org.mrghtchannel.secura2fa.Listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.mrghtchannel.secura2fa.Secura2fa;

public class QuitListener implements Listener {

    private final Secura2fa plugin;

    public QuitListener(Secura2fa plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getQrCodeMap().removeMap(event.getPlayer());
        plugin.getTwoFactorManager().onQuit(event.getPlayer().getUniqueId());
    }
}
