package org.mrghtchannel.secura2fa.Config.lang;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class en {

    private String folderPath = "plugins/2FA/lang";
    private String configName = "en.yml";

    private final Map<String, String> defaultValues = new HashMap<String, String>() {{
        put("PlayerNeeded", "&cOnly players can use this command.");
        put("NoRegisterPerm", "&cYou do not have permission to register!");
        put("InvSlots", "&cOne slot in your hotbar must be free so you can receive the QR code directly!");
        put("NotSetup", "&cYou have not set up 2FA yet. Use /2fa to start.");
        put("SetupCompleted", "&aYou have successfully set up 2FA.");
        put("VerifyCompleted", "&aYou have been verified!");
        put("VerifyNeeded", "&cYou must enter your 2FA code using /2fa <code>.");
        put("VerifyWrongCode", "&cInvalid code! Please try again.");
        put("VerifyGotCode", "&cYou have already received a QR code. Set it up in your authenticator app.");
        put("VerifyError", "&cAn error has occurred. Please contact an administrator. See the console for more details.");
        put("VerifyLine1", "&aScan this QR code with your authenticator app.");
        put("VerifyLine2", "&aAlternatively, you can use this key: &e");
        put("VerifyLine3", "&aThen use /2fa <code> (provided by your authenticator app) to complete verification.");
        put("Verified", "&cYou are already verified.");
        put("QRCodeGenError", "&cFailed to generate the QR code!");
        put("MethodsHeader", "&eAvailable 2FA methods:");
        put("MethodGoogle", "&aGoogle Authenticator &7- /2fa go");
        put("MethodDiscord", "&7Discord &8- coming soon");
        put("MethodTelegram", "&aTelegram &7- /2fa te");
        put("TelegramNotConfigured", "&cTelegram 2FA is not configured by the server administrator.");
        put("TelegramLinkStart", "&aOpen %bot% and send: &e/start %code%&a. This code expires in 5 minutes.");
        put("TelegramAlreadyLinked", "&eYour Telegram account is already linked.");
        put("TelegramLinked", "&aTelegram 2FA has been linked successfully.");
        put("TelegramLoginNeeded", "&eConfirm this login in Telegram.");
        put("TelegramLoginApproved", "&aTelegram login confirmed.");
        put("TelegramStartWithoutCode", "Please use /2fa te in Minecraft first, then send /start <code>.");
        put("TelegramLinkCodeInvalid", "This linking code is invalid or has expired.");
        put("TelegramLinkedBot", "Telegram 2FA linked successfully.");
        put("TelegramLoginRequest", "Login request for %player%. Confirmation is valid for 2 minutes.");
        put("TelegramConfirmButton", "Confirm login");
        put("TelegramDenyButton", "Deny");
        put("TelegramLoginConfirmed", "Login confirmed.");
        put("TelegramLoginDenied", "Login denied.");
        put("TelegramLoginExpired", "This login request has expired or was already used.");
        put("TelegramAlreadyAuthenticated", "This login has already been confirmed.");
        put("TelegramCopyCode", "&eClick to copy the code");
        put("MethodNotImplemented", "&cThis method is not yet implemented. Use /2fa go for Google Authenticator.");
        put("CommandBlocked", "&cYou cannot use commands until 2FA is completed. Use /2fa or /2fa <code>.");
        put("MoveBlocked", "&cYou cannot move until 2FA is completed. Use /2fa.");
        put("EnterCode", "&cEnter your 2FA code using /2fa <code>.");
        put("UnlinkComplete", "&aYour 2FA has been removed. You can now unlink it in your authenticator app.");
        put("UnlinkOtherComplete", "&cYour 2FA has been removed &eby an administrator&c. Please unlink it in your authenticator app.");
        put("UnlinkOtherCompleteAdmin", "&aThe player's 2FA was successfully removed!");
        put("UnlinkOtherFail", "&cThe player must be online before you can unlink their 2FA!");
        put("Relogin", "&aYou have been recognised and signed in automatically.");
        put("ReloadKickMSG", "&cYou were disconnected because the 2FA plugin was disabled, possibly due to a server reload.");
        put("QRCodeMapRemoved", "&7The QR code map has been removed from your inventory.");
    }};

    public en() {
        createFolder();
        createYML();
    }

    public void createFolder() {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            boolean created = folder.mkdirs();
        }
    }

    public void createYML() {
        File file = new File(folderPath, configName);
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        boolean saveNeeded = false;

        for (Map.Entry<String, String> entry : defaultValues.entrySet()) {
            if (!config.contains(entry.getKey())) {
                config.set(entry.getKey(), entry.getValue());
                saveNeeded = true;
            }
        }

        if (saveNeeded) {
            try {
                config.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
