package org.mrghtchannel.secura2fa.Listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;

public class MoveListener implements Listener {

    private final Secura2fa plugin;

    public MoveListener(Secura2fa plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getTwoFactorManager().isLocked(player)) {
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        event.setCancelled(true);
        if (!plugin.getTwoFactorManager().usesTelegram(player.getUniqueId())
                && plugin.getTwoFactorManager().shouldNotify(player.getUniqueId(), 2000L)) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserMoveBlocked);
        }
    }
}
