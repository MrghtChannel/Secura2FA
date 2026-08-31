package org.mrghtchannel.secura2fa.Config.lang;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class de {

    private String folderPath = "plugins/2FA/lang";
    private String configName = "de.yml";

    private final Map<String, String> defaultValues = new HashMap<String, String>() {{
        put("PlayerNeeded", "&cNur Spieler können diesen Befehl verwenden.");
        put("NoRegisterPerm", "&cSie haben keine Berechtigung zur Registrierung!");
        put("InvSlots", "&cEiner Ihrer Slots in der Hotbar muss frei sein, damit Sie den QR-Code direkt erhalten können!");
        put("NotSetup", "&cSie haben 2FA noch nicht eingerichtet. Verwenden Sie /2fa, um zu beginnen.");
        put("SetupCompleted", "&aSie haben 2FA erfolgreich eingerichtet.");
        put("VerifyCompleted", "&aSie wurden verifiziert!");
        put("VerifyNeeded", "&cSie müssen Ihren 2FA-Code mit /2fa <Code> eingeben.");
        put("VerifyWrongCode", "&cUngültiger Code! Bitte versuchen Sie es erneut.");
        put("VerifyGotCode", "&cSie haben bereits einen QR-Code erhalten. Richten Sie diesen in Ihrer Authenticator-App ein.");
        put("VerifyError", "&cEs ist ein Fehler aufgetreten. Bitte kontaktieren Sie einen Administrator. Weitere Details in der Konsole.");
        put("VerifyLine1", "&aScannen Sie diesen QR-Code mit Ihrer Authentifizierungs-App.");
        put("VerifyLine2", "&aAlternativ können Sie auch diesen Schlüssel verwenden: &e");
        put("VerifyLine3", "&aNutzen Sie danach /2fa <Code> (den Sie durch die Authentifikation-App erhalten) um die Verifizierung abzuschließen.");
        put("Verified", "&cSie sind bereits verifiziert.");
        put("QRCodeGenError", "&cDer QR-Code konnte nicht generiert werden!");
        put("MethodsHeader", "&eVerfügbare 2FA-Methoden:");
        put("MethodGoogle", "&aGoogle Authenticator &7- /2fa go");
        put("MethodDiscord", "&7Discord &8- demnächst");
        put("MethodTelegram", "&aTelegram &7- /2fa te");
        put("TelegramNotConfigured", "&cTelegram-2FA wurde vom Serveradministrator nicht eingerichtet.");
        put("TelegramLinkStart", "&aÖffnen Sie %bot% und senden Sie: &e/start %code%&a. Der Code läuft in 5 Minuten ab.");
        put("TelegramAlreadyLinked", "&eIhr Telegram-Konto ist bereits verknüpft.");
        put("TelegramLinked", "&aTelegram-2FA wurde erfolgreich verknüpft.");
        put("TelegramLoginNeeded", "&eBestätigen Sie diese Anmeldung in Telegram.");
        put("TelegramLoginApproved", "&aTelegram-Anmeldung bestätigt.");
        put("TelegramStartWithoutCode", "Bitte verwenden Sie zuerst /2fa te in Minecraft und senden Sie danach /start <Code>.");
        put("TelegramLinkCodeInvalid", "Dieser Verknüpfungscode ist ungültig oder abgelaufen.");
        put("TelegramLinkedBot", "Telegram-2FA wurde erfolgreich verknüpft.");
        put("TelegramLoginRequest", "Anmeldeanfrage für %player%. Die Bestätigung ist 2 Minuten gültig.");
        put("TelegramConfirmButton", "Anmeldung bestätigen");
        put("TelegramDenyButton", "Ablehnen");
        put("TelegramLoginConfirmed", "Anmeldung bestätigt.");
        put("TelegramLoginDenied", "Anmeldung abgelehnt.");
        put("TelegramLoginExpired", "Diese Anmeldeanfrage ist abgelaufen oder wurde bereits verwendet.");
        put("TelegramAlreadyAuthenticated", "Diese Anmeldung wurde bereits bestätigt.");
        put("TelegramCopyCode", "&eKlicken Sie, um den Code zu kopieren");
        put("MethodNotImplemented", "&cDiese Methode ist noch nicht implementiert. Nutzen Sie /2fa go für Google Authenticator.");
        put("CommandBlocked", "&cSie können keine Befehle verwenden, bis 2FA abgeschlossen ist. Nutzen Sie /2fa oder /2fa <Code>.");
        put("MoveBlocked", "&cSie können sich nicht bewegen, bis 2FA abgeschlossen ist. Nutzen Sie /2fa.");
        put("EnterCode", "&cGeben Sie Ihren 2FA-Code mit /2fa <Code> ein.");
        put("UnlinkComplete", "&aIhre 2FA wurde entfernt. Sie können nun die Verknüpfung in Ihrer 2FA-App auflösen.");
        put("UnlinkOtherComplete", "&cIhre 2FA wurde &evon einem Admin &centfernt. Bitte lösen Sie nun die Verknüpfung in Ihrer 2FA-App auf.");
        put("UnlinkOtherCompleteAdmin", "&aDie Verknüpfung wurde erfolgreich aufgehoben!");
        put("UnlinkOtherFail", "&cDer Spieler muss online sein, damit Sie dessen Verknüpfung aufheben können!");
        put("Relogin", "&aSie wurden erkannt und automatisch angemeldet.");
        put("ReloadKickMSG", "&cSie wurden vom Server getrennt, weil das 2FA-Plugin deaktiviert wurde. Möglicherweise aufgrund eines Neuladens des Servers.");
        put("QRCodeMapRemoved", "&7Die QR-Code-Karte wurde aus Ihrem Inventar entfernt.");
    }};

    public de() {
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
