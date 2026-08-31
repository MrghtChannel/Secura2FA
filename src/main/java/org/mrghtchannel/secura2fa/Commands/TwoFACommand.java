package org.mrghtchannel.secura2fa.Commands;

import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Secura2fa;
import org.mrghtchannel.secura2fa.Utils.QRCodeMap;
import org.mrghtchannel.secura2fa.Utils.TwoFAUtils;
import org.mrghtchannel.secura2fa.Utils.TwoFactorManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class TwoFACommand implements CommandExecutor, TabCompleter {

    private final Secura2fa plugin;
    private final CommandTelegram telegramCommand;

    public TwoFACommand(Secura2fa plugin, CommandTelegram telegramCommand) {
        this.plugin = plugin;
        this.telegramCommand = telegramCommand;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getPrefix() + LangReader.UserPlayerNeeded);
            return true;
        }

        Player player = (Player) sender;
        TwoFactorManager manager = plugin.getTwoFactorManager();

        if (args.length == 0) {
            sendMethods(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("te")) {
            telegramCommand.execute(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("go")) {
            if (args.length == 1) {
                handleGo(player, manager);
            } else {
                handleCode(player, manager, args[1]);
            }
            return true;
        }

        if (args[0].matches("\\d{6}")) {
            handleCode(player, manager, args[0]);
            return true;
        }

        player.sendMessage(plugin.getPrefix() + LangReader.UserMethodNotImplemented);
        return true;
    }

    private void sendMethods(Player player) {
        String prefix = plugin.getPrefix();
        player.sendMessage(prefix + LangReader.UserMethodsHeader);
        player.sendMessage(prefix + LangReader.UserMethodGoogle);
        // Discord is not yet implemented — only show it if the message itself is present
        // but mark it clearly. Skip Telegram entry if the bot is not configured.
        if (plugin.isTelegramConfigured()) {
            player.sendMessage(prefix + LangReader.UserMethodTelegram);
        }
    }

    private void handleGo(Player player, TwoFactorManager manager) {
        if (manager.isVerified(player.getUniqueId())) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerified);
            return;
        }

        if (manager.hasEnabled2FA(player.getUniqueId())) {
            boolean hasTelegram = manager.hasTelegram(player.getUniqueId()) && plugin.isTelegramConfigured();
            if (hasTelegram) {
                Long chatId = plugin.getData().getTelegramChatId(player.getUniqueId());
                if (chatId != null) {
                    plugin.getTelegramListener().requestLoginConfirmation(player.getUniqueId(), chatId, player.getName());
                }
                player.sendMessage(plugin.getPrefix() + LangReader.UserTelegramLoginNeeded);
            }
            if (manager.hasGoogleAuthenticator(player.getUniqueId())) {
                player.sendMessage(plugin.getPrefix() + LangReader.UserEnterCode);
            }
            return;
        }

        if (manager.hasPendingSecret(player.getUniqueId())) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyGotCode);
            return;
        }

        int hotbarSlot = findFreeHotbarSlot(player);
        if (hotbarSlot < 0) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserInvSlots);
            return;
        }

        try {
            GoogleAuthenticatorKey secretKey = TwoFAUtils.generateSecretKey();
            String issuer = plugin.getPluginConfig().ReadYML("Servername");
            if (issuer == null || issuer.isEmpty()) {
                issuer = "MinecraftServer";
            }
            String otpAuthUri = TwoFAUtils.getGoogleAuthenticatorBarCode(secretKey, player.getName(), issuer);
            String qrBase64 = TwoFAUtils.generateQRCodeImage(otpAuthUri);

            QRCodeMap qrCodeMap = plugin.getQrCodeMap();
            ItemStack map = qrCodeMap.createQRCodeMap(player, qrBase64);
            player.getInventory().setItem(hotbarSlot, map);
            player.getInventory().setHeldItemSlot(hotbarSlot);

            manager.setPendingSecret(player.getUniqueId(), secretKey.getKey());

            player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyLine1);
            // VerifyLine2 previously said "use this key:" but never showed the key (security
            // decision: raw secret must not appear in chat / server logs). We now skip that
            // line to avoid confusing the player with an empty "use this key:" message.
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyLine3);
        } catch (Exception e) {
            e.printStackTrace();
            player.sendMessage(plugin.getPrefix() + LangReader.UserQRCodeGenError);
        }
    }

    private void handleCode(Player player, TwoFactorManager manager, String code) {
        if (manager.isVerified(player.getUniqueId())) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerified);
            return;
        }

        String secret = manager.getSecretForVerify(player.getUniqueId());
        if (secret == null || secret.isEmpty()) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserNotSetup);
            return;
        }

        if (!code.matches("\\d{6}")) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyWrongCode);
            return;
        }

        if (!manager.verifyAndConsume(player.getUniqueId(), secret, code)) {
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyWrongCode);
            return;
        }

        boolean firstSetup = manager.hasPendingSecret(player.getUniqueId());
        if (firstSetup) {
            manager.saveSecret(player.getUniqueId(), secret);
            plugin.getQrCodeMap().removeMap(player);
            player.sendMessage(plugin.getPrefix() + LangReader.UserSetupCompleted);
            player.sendMessage(plugin.getPrefix() + LangReader.UserQRCodeMapRemoved);
        } else {
            player.sendMessage(plugin.getPrefix() + LangReader.UserVerifyCompleted);
        }
        manager.setVerified(player.getUniqueId(), true);
    }

    private int findFreeHotbarSlot(Player player) {
        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.getType() == Material.AIR) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String typed = args[0].toLowerCase(Locale.ROOT);
            List<String> result = new ArrayList<>();
            if ("go".startsWith(typed)) {
                result.add("go");
            }
            if (plugin.isTelegramConfigured() && "te".startsWith(typed)) {
                result.add("te");
            }
            if (typed.isEmpty()) {
                result.add("<code>");
            }
            return result;
        }
        return Collections.emptyList();
    }
}
