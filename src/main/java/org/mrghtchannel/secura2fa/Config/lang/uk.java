package org.mrghtchannel.secura2fa.Config.lang;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class uk {

    private String folderPath = "plugins/2FA/lang";
    private String configName = "uk.yml";

    private final Map<String, String> defaultValues = new HashMap<String, String>() {{
        put("PlayerNeeded", "&cТільки гравці можуть використовувати цю команду.");
        put("NoRegisterPerm", "&cУ вас немає дозволу на реєстрацію!");
        put("InvSlots", "&cОдин зі слотів вашої гарячої панелі має бути вільним, щоб ви могли одразу отримати QR-код!");
        put("NotSetup", "&cВи ще не налаштували 2FA. Використовуйте /2fa, щоб почати.");
        put("SetupCompleted", "&aВи успішно налаштували 2FA.");
        put("VerifyCompleted", "&aВас успішно підтверджено!");
        put("VerifyNeeded", "&cВи повинні ввести свій 2FA-код за допомогою /2fa <код>.");
        put("VerifyWrongCode", "&cНевірний код! Спробуйте ще раз.");
        put("VerifyGotCode", "&cВи вже отримали QR-код. Налаштуйте його у своєму застосунку-автентифікаторі.");
        put("VerifyError", "&cСталася помилка. Будь ласка, зверніться до адміністратора. Детальніше дивіться у консолі.");
        put("VerifyLine1", "&aВідскануйте цей QR-код за допомогою свого застосунку-автентифікатора.");
        put("VerifyLine2", "&aТакож ви можете використати цей ключ: &e");
        put("VerifyLine3", "&aПісля цього використайте /2fa <код> (код, який ви отримуєте у застосунку-автентифікаторі), щоб завершити перевірку.");
        put("Verified", "&cВи вже підтверджені.");
        put("QRCodeGenError", "&cНе вдалося створити QR-код!");
        put("MethodsHeader", "&eДоступні способи 2FA:");
        put("MethodGoogle", "&aGoogle Authenticator &7- /2fa go");
        put("MethodDiscord", "&7Discord &8- незабаром");
        put("MethodTelegram", "&aTelegram &7- /2fa te");
        put("TelegramNotConfigured", "&cTelegram 2FA не налаштовано адміністратором сервера.");
        put("TelegramLinkStart", "&aВідкрийте %bot% і надішліть: &e/start %code%&a. Код дійсний 5 хвилин.");
        put("TelegramAlreadyLinked", "&eВаш Telegram-акаунт уже прив'язано.");
        put("TelegramLinked", "&aTelegram 2FA успішно прив'язано.");
        put("TelegramLoginNeeded", "&eПідтвердіть цей вхід у Telegram.");
        put("TelegramLoginApproved", "&aВхід через Telegram підтверджено.");
        put("TelegramStartWithoutCode", "Спочатку використайте /2fa te у Minecraft, а потім надішліть /start <код>.");
        put("TelegramLinkCodeInvalid", "Код прив'язки недійсний або його строк дії минув.");
        put("TelegramLinkedBot", "Telegram 2FA успішно прив'язано.");
        put("TelegramLoginRequest", "Запит на вхід для %player%. Підтвердження дійсне 2 хвилини.");
        put("TelegramConfirmButton", "Підтвердити вхід");
        put("TelegramDenyButton", "Відхилити");
        put("TelegramLoginConfirmed", "Вхід підтверджено.");
        put("TelegramLoginDenied", "Вхід відхилено.");
        put("TelegramLoginExpired", "Строк дії запиту на вхід минув або його вже використано.");
        put("TelegramAlreadyAuthenticated", "Вхід уже підтверджено.");
        put("TelegramCopyCode", "&eНатисніть, щоб скопіювати код");
        put("MethodNotImplemented", "&cЦей спосіб ще не реалізовано. Використовуйте /2fa go для Google Authenticator.");
        put("CommandBlocked", "&cКоманди недоступні, поки 2FA не завершено. Використовуйте /2fa або /2fa <код>.");
        put("MoveBlocked", "&cВи не можете рухатися, поки 2FA не завершено. Використовуйте /2fa.");
        put("EnterCode", "&cВведіть свій 2FA-код командою /2fa <код>.");
        put("UnlinkComplete", "&aВашу 2FA було видалено. Тепер ви можете видалити прив'язку у своєму застосунку 2FA.");
        put("UnlinkOtherComplete", "&cВашу 2FA було &eвидалено адміністратором&c. Будь ласка, тепер видаліть прив'язку у своєму застосунку 2FA.");
        put("UnlinkOtherCompleteAdmin", "&aПрив'язку успішно видалено!");
        put("UnlinkOtherFail", "&cГравець повинен бути онлайн, щоб ви могли видалити його прив'язку!");
        put("Relogin", "&aВас розпізнано — вхід виконано автоматично.");
        put("ReloadKickMSG", "&cВас було відключено від сервера, оскільки плагін 2FA було вимкнено. Можливо, через перезавантаження сервера.");
        put("QRCodeMapRemoved", "&7QR-код карту було видалено з вашого інвентарю.");
    }};

    public uk() {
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
