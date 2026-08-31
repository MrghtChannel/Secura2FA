package org.mrghtchannel.secura2fa.Config.lang.util;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Locale;

public class LangReader {

    private static final String LANG_ERROR =
            "§4Критична помилка мови. Перевірте конфігурацію або повідомте про помилку!";

    private static final String DEFAULT_LANG = "uk";

    private static final String LANG_FOLDER_PATH = "plugins/2FA/lang/";

    private static final String lang = getLang();
    private static final String langConfigName = lang + ".yml";
    private static String getLang() {

        String folderPath = "plugins/2FA";
        String configName = "config.yml";

        File configPath = new File(folderPath, configName);

        if (!configPath.exists()) {
            return DEFAULT_LANG;
        }

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(configPath);

        if (!config.isString("Language")) {
            return DEFAULT_LANG;
        }

        String value = config.getString("Language");

        if (value == null || value.trim().isEmpty()) {
            return DEFAULT_LANG;
        }

        value = value.trim().toLowerCase(Locale.ROOT);

        switch (value) {
            case "uk":
            case "ua":
                return "uk";

            case "de":
            case "de-de":
                return "de";

            case "en":
            case "en-us":
            case "en-gb":
                return "en";

            default:
                return DEFAULT_LANG;
        }
    }

    public static final String SystemLangConfError =
            SystemReader("SystemLangConfError");

    public static final String SystemMySQLConnError =
            SystemReader("SystemMySQLConnError");

    public static final String SystemSavingMethod =
            SystemReader("SavingMethod");

    public static final String SystemSavingMethodMySQL =
            "§eMySQL";

    public static final String SystemSavingMethodLocalDB =
            SystemReader("SystemSavingMethodLocalDB");

    public static final String SystemVersionNewest =
            SystemReader("SystemVersionNewest");

    public static final String SystemVersionOld1 =
            SystemReader("SystemVersionOld1");

    public static final String SystemVersionOld2 =
            SystemReader("SystemVersionOld2");

    public static final String SystemVersionOld3 =
            "§eЗавантажити: §chttps://www.spigotmc.org/resources/simple-2fa.117855/history";

    public static final String SystemVersionSearchDeactivated =
            SystemReader("SystemVersionSearchDeactivated");

    public static final String SystemPluginActivated =
            SystemReader("SystemPluginActivated");

    public static final String SystemPluginDeactivated =
            SystemReader("SystemPluginDeactivated");

    public static final String SystemImportFolderError =
            SystemReader("SystemImportFolderError");

    public static final String SystemAddressUserError =
            SystemReader("SystemAddressUserError");

    public static final String UserPlayerNeeded =
            UserReader("PlayerNeeded");

    public static final String UserNoRegisterPerm =
            UserReader("NoRegisterPerm");

    public static final String UserInvSlots =
            UserReader("InvSlots");

    public static final String UserNotSetup =
            UserReader("NotSetup");

    public static final String UserSetupCompleted =
            UserReader("SetupCompleted");

    public static final String UserVerifyCompleted =
            UserReader("VerifyCompleted");

    public static final String UserVerifyNeeded =
            UserReader("VerifyNeeded");

    public static final String UserVerifyWrongCode =
            UserReader("VerifyWrongCode");

    public static final String UserVerifyGotCode =
            UserReader("VerifyGotCode");

    public static final String UserVerifyError =
            UserReader("VerifyError");

    public static final String UserVerifyLine1 =
            UserReader("VerifyLine1");

    public static final String UserVerifyLine2 =
            UserReader("VerifyLine2");

    public static final String UserVerifyLine3 =
            UserReader("VerifyLine3");

    public static final String UserVerified =
            UserReader("Verified");

    public static final String UserQRCodeGenError =
            UserReader("QRCodeGenError");

    public static final String UserMethodsHeader =
            UserReader("MethodsHeader");

    public static final String UserMethodGoogle =
            UserReader("MethodGoogle");

    public static final String UserMethodDiscord =
            UserReader("MethodDiscord");

    public static final String UserMethodTelegram =
            UserReader("MethodTelegram");

    public static final String UserMethodNotImplemented =
            UserReader("MethodNotImplemented");

    public static final String UserTelegramNotConfigured = UserReader("TelegramNotConfigured");
    public static final String UserTelegramLinkStart = UserReader("TelegramLinkStart");
    public static final String UserTelegramAlreadyLinked = UserReader("TelegramAlreadyLinked");
    public static final String UserTelegramLinked = UserReader("TelegramLinked");
    public static final String UserTelegramLoginNeeded = UserReader("TelegramLoginNeeded");
    public static final String UserTelegramLoginApproved = UserReader("TelegramLoginApproved");
    public static final String UserTelegramStartWithoutCode = UserReader("TelegramStartWithoutCode");
    public static final String UserTelegramLinkCodeInvalid = UserReader("TelegramLinkCodeInvalid");
    public static final String UserTelegramLinkedBot = UserReader("TelegramLinkedBot");
    public static final String UserTelegramLoginRequest = UserReader("TelegramLoginRequest");
    public static final String UserTelegramConfirmButton = UserReader("TelegramConfirmButton");
    public static final String UserTelegramDenyButton = UserReader("TelegramDenyButton");
    public static final String UserTelegramLoginConfirmed = UserReader("TelegramLoginConfirmed");
    public static final String UserTelegramLoginDenied = UserReader("TelegramLoginDenied");
    public static final String UserTelegramLoginExpired = UserReader("TelegramLoginExpired");
    public static final String UserTelegramAlreadyAuthenticated = UserReader("TelegramAlreadyAuthenticated");
    public static final String UserTelegramCopyCode = UserReader("TelegramCopyCode");

    public static final String UserCommandBlocked =
            UserReader("CommandBlocked");

    public static final String UserMoveBlocked =
            UserReader("MoveBlocked");

    public static final String UserEnterCode =
            UserReader("EnterCode");

    public static final String UserUnlinkComplete =
            UserReader("UnlinkComplete");

    public static final String UserUnlinkOtherComplete =
            UserReader("UnlinkOtherComplete");

    public static final String UserUnlinkOtherCompleteAdmin =
            UserReader("UnlinkOtherCompleteAdmin");

    public static final String UserUnlinkOtherFail =
            UserReader("UnlinkOtherFail");

    public static final String UserRelogin =
            UserReader("Relogin");

    public static final String UserReloadKickMSG =
            UserReader("ReloadKickMSG");

    public static final String UserQRCodeMapRemoved =
            UserReader("QRCodeMapRemoved");

    private static String UserReader(String reading) {

        File configPath =
                new File(LANG_FOLDER_PATH, langConfigName);

        if (!configPath.exists()) {

            Bukkit.getConsoleSender().sendMessage(
                    SystemLangConfError
            );

            return LANG_ERROR;
        }

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(configPath);

        if (!config.isString(reading)) {
            return LANG_ERROR;
        }

        String value = config.getString(reading);

        if (value == null) {
            return LANG_ERROR;
        }

        return ChatColor.translateAlternateColorCodes(
                '&',
                value
        );
    }

    public static String SystemReader(String reading) {

        switch (lang) {

            case "uk":

                switch (reading) {

                    case "SystemLangConfError":
                        return "§4Не вдалося знайти файл вибраної мови. " +
                                "Перевірте конфігурацію! §c(" +
                                LANG_FOLDER_PATH +
                                langConfigName +
                                ")";

                    case "SystemMySQLConnError":
                        return "§cПомилка підключення до MySQL бази даних. Плагін вимкнено:";

                    case "SavingMethod":
                        return "§7Метод збереження: ";

                    case "SystemSavingMethodLocalDB":
                        return "§eЛокальна база даних";

                    case "SystemVersionNewest":
                        return "§eПлагін використовує §aостанню §eверсію.";

                    case "SystemVersionOld1":
                        return "§eЗнайдено новішу версію плагіна:";

                    case "SystemVersionOld2":
                        return "§eПоточна: §cv%_VERSIONOLD_% §e| Нова: §av%_VERSIONNEW_%";

                    case "SystemVersionSearchDeactivated":
                        return "§cПеревірку оновлень §4вимкнено§c.";

                    case "SystemPluginActivated":
                        return "§a§l2FA-плагін увімкнено!";

                    case "SystemPluginDeactivated":
                        return "§c§l2FA-плагін вимкнено!";

                    case "SystemImportFolderError":
                        return "§cПід час імпорту сталася помилка!";

                    case "SystemAddressUserError":
                        return "§4Сталася помилка: §cзапитувана адреса має значення null!";

                    default:
                        return LANG_ERROR;
                }

            case "de":

                switch (reading) {

                    case "SystemLangConfError":
                        return "§4Der angegebene Dateipfad für die Sprachauswahl " +
                                "konnte nicht gefunden werden. Bitte überprüfe " +
                                "die Konfiguration! §c(" +
                                LANG_FOLDER_PATH +
                                langConfigName +
                                ")";

                    case "SystemMySQLConnError":
                        return "§cFehler beim Verbindungsaufbau mit der MySQL-Datenbank. " +
                                "Plugin deaktiviert:";

                    case "SavingMethod":
                        return "§7Speichermethode: ";

                    case "SystemSavingMethodLocalDB":
                        return "§eLokale Datenbank";

                    case "SystemVersionNewest":
                        return "§eDas Plugin ist auf der §aaktuellsten §eVersion.";

                    case "SystemVersionOld1":
                        return "§eNeuere Plugin-Version gefunden:";

                    case "SystemVersionOld2":
                        return "§eAktuell: §cv%_VERSIONOLD_% §e| Neu: §av%_VERSIONNEW_%";

                    case "SystemVersionSearchDeactivated":
                        return "§cUpdate-Suche ist §4deaktiviert§c.";

                    case "SystemPluginActivated":
                        return "§a§l2FA-Plugin aktiviert!";

                    case "SystemPluginDeactivated":
                        return "§c§l2FA-Plugin deaktiviert!";

                    case "SystemImportFolderError":
                        return "§cBeim Importieren ist ein Fehler aufgetreten!";

                    case "SystemAddressUserError":
                        return "§4Ein Fehler ist aufgetreten: §cDie angeforderte Adresse ist null!";

                    default:
                        return LANG_ERROR;
                }


            case "en":

                switch (reading) {

                    case "SystemLangConfError":
                        return "§4The specified file path for the language " +
                                "selection could not be found. Please check " +
                                "the configuration! §c(" +
                                LANG_FOLDER_PATH +
                                langConfigName +
                                ")";

                    case "SystemMySQLConnError":
                        return "§cError establishing connection to the MySQL database. " +
                                "Plugin disabled:";

                    case "SavingMethod":
                        return "§7Storage method: ";

                    case "SystemSavingMethodLocalDB":
                        return "§eLocal database";

                    case "SystemVersionNewest":
                        return "§eThe plugin is on the §alatest §eversion.";

                    case "SystemVersionOld1":
                        return "§eNewer plugin version found:";

                    case "SystemVersionOld2":
                        return "§eCurrent: §cv%_VERSIONOLD_% §e| New: §av%_VERSIONNEW_%";

                    case "SystemVersionSearchDeactivated":
                        return "§cUpdate search is §4disabled§c.";

                    case "SystemPluginActivated":
                        return "§a§l2FA-Plugin activated!";

                    case "SystemPluginDeactivated":
                        return "§c§l2FA-Plugin deactivated!";

                    case "SystemImportFolderError":
                        return "§cAn error occurred while importing!";

                    case "SystemAddressUserError":
                        return "§4An error occurred: §cThe requested address is null!";

                    default:
                        return LANG_ERROR;
                }


            default:
                return LANG_ERROR;
        }
    }
}
