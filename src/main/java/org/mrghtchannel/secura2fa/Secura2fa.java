package org.mrghtchannel.secura2fa;

import org.bukkit.plugin.java.JavaPlugin;
import org.mrghtchannel.secura2fa.Commands.TwoFACommand;
import org.mrghtchannel.secura2fa.Commands.CommandTelegram;
import org.mrghtchannel.secura2fa.Config.Config;
import org.mrghtchannel.secura2fa.Config.Data;
import org.mrghtchannel.secura2fa.Config.lang.de;
import org.mrghtchannel.secura2fa.Config.lang.en;
import org.mrghtchannel.secura2fa.Config.lang.uk;
import org.mrghtchannel.secura2fa.Config.lang.util.LangReader;
import org.mrghtchannel.secura2fa.Listeners.CommandListener;
import org.mrghtchannel.secura2fa.Listeners.JoinListener;
import org.mrghtchannel.secura2fa.Listeners.MoveListener;
import org.mrghtchannel.secura2fa.Listeners.QuitListener;
import org.mrghtchannel.secura2fa.Listeners.TelegramListener;
import org.mrghtchannel.secura2fa.Utils.BotManager;
import org.mrghtchannel.secura2fa.Utils.QRCodeMap;
import org.mrghtchannel.secura2fa.Utils.TwoFactorManager;
import org.mrghtchannel.secura2fa.Utils.RedisManager;
import org.mrghtchannel.secura2fa.Utils.SecretEncryptor;

public class Secura2fa extends JavaPlugin {

    private Config pluginConfig;
    private Data data;
    private QRCodeMap qrCodeMap;
    private TwoFactorManager twoFactorManager;
    private BotManager botManager;
    private TelegramListener telegramListener;
    private RedisManager redisManager;
    private SecretEncryptor secretEncryptor;

    @Override
    public void onEnable() {
        this.pluginConfig = new Config();
        new en();
        new de();
        new uk();

        boolean dbUse = Boolean.parseBoolean(this.pluginConfig.ReadYML("Use"));
        this.redisManager = new RedisManager(this.pluginConfig);
        this.secretEncryptor = new SecretEncryptor(getLogger());
        this.data = new Data(
                dbUse,
                this.pluginConfig.ReadYML("Host"),
                this.pluginConfig.ReadYML("Port"),
                this.pluginConfig.ReadYML("Database"),
                this.pluginConfig.ReadYML("Username"),
                this.pluginConfig.ReadYML("Password"),
                this.redisManager,
                this.secretEncryptor
        );
        this.qrCodeMap = new QRCodeMap();
        this.twoFactorManager = new TwoFactorManager(this.data, this.redisManager);
        this.botManager = new BotManager(this);
        if (isTelegramConfigured()) {
            this.telegramListener = new TelegramListener(this);
            getServer().getScheduler().runTaskAsynchronously(this, telegramListener);
        }

        TwoFACommand command = new TwoFACommand(this, new CommandTelegram(this));
        if (getCommand("2fa") != null) {
            getCommand("2fa").setExecutor(command);
            getCommand("2fa").setTabCompleter(command);
        }

        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        getServer().getPluginManager().registerEvents(new QuitListener(this), this);
        getServer().getPluginManager().registerEvents(new MoveListener(this), this);
        getServer().getPluginManager().registerEvents(new CommandListener(this), this);

        getLogger().info(LangReader.SystemPluginActivated);
    }

    @Override
    public void onDisable() {
        if (telegramListener != null) telegramListener.stop();
        getLogger().info(LangReader.SystemPluginDeactivated);
    }

    public Config getPluginConfig() {
        return pluginConfig;
    }

    public Data getData() {
        return data;
    }

    public QRCodeMap getQrCodeMap() {
        return qrCodeMap;
    }

    public TwoFactorManager getTwoFactorManager() {
        return twoFactorManager;
    }

    public BotManager getBotManager() { return botManager; }
    public RedisManager getRedisManager() { return redisManager; }
    public TelegramListener getTelegramListener() { return telegramListener; }
    public boolean isTelegramConfigured() {
        String token = pluginConfig.ReadYML("TelegramBotToken");
        return token != null && !token.isBlank();
    }

    public String getPrefix() {
        String prefix = this.pluginConfig.ReadYML("Prefix");
        return prefix != null ? prefix : "";
    }
}
