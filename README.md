# Secura2FA

A Spigot/Paper plugin that adds **mandatory two-factor authentication** for players.

Until 2FA is completed, players **cannot move or use commands**.

## Features

* **Google Authenticator** — TOTP authentication with QR code
* **Telegram** — login confirmation via Telegram bot
* **AES-256-GCM** — encrypted secret storage
* **SQLite / MySQL** — flexible database backend
* **Redis** — optional cache to reduce database load
* **3 Languages** — English, Ukrainian, German

## Requirements

| Software       | Version                  |
| -------------- | ------------------------ |
| Java           | 21+                      |
| Spigot / Paper | 1.21.1+                  |
| MySQL          | 5.7+ / 8.0+ *(optional)* |
| Redis          | Any version *(optional)* |

## Configuration

`plugins/2FA/config.yml`

```yaml
Prefix: '&5&l2FA &8≫ '
Language: 'en'
Metrics: 'true'
Servername: 'MinecraftServer'

RegisterPerm: 'system.2fa.register'
Autologin: 'true'
Range: '900'

Type: 'choice'
TypePerm: 'system.2fa.needed'

ReloadKick: 'true'
Updates: 'true'
UpdatePerms: 'system.ads.notify'

Use: 'false'
Host: '127.0.0.1'
Port: '3306'
Database: '2fadb'
Username: 'User'
Password: '123456789'

TelegramBotToken: ''
TelegramBotUsername: ''

RedisUse: 'false'
RedisHost: '127.0.0.1'
RedisPort: '6379'
RedisPassword: ''
RedisDatabase: '0'
```

## Languages

Translations are located in:

```text
plugins/2FA/lang/
```

Supported languages:

`en` · `uk` · `de`

All messages can be customized and support Minecraft `&` color codes.

## Commands

| Command       | Description                 |
| ------------- | --------------------------- |
| `/2fa`        | Show available 2FA methods  |
| `/2fa go`     | Set up Google Authenticator |
| `/2fa <code>` | Verify a 6-digit TOTP code  |
| `/2fa te`     | Link a Telegram account     |

Alias: `/twofa`

## Telegram Setup

1. Create a bot using **@BotFather**.
2. Add the bot token and username to `config.yml`.
3. Restart the server.
4. Run `/2fa te` in Minecraft.
5. Send `/start <code>` to the bot.
6. On future logins, confirm the login using the Telegram button.

> If the login was already confirmed through Google Authenticator, Telegram will automatically show that the login is already verified.

## Build

```bash
git clone https://github.com/MrghtChannel/Secura2FA.git
cd Secura2FA
mvn clean package
```

The compiled plugin will be available at:

```text
target/Secura2FA.jar
```

## Permissions

| Permission            | Description          | Default |
| --------------------- | -------------------- | ------- |
| `system.2fa.register` | Configure 2FA        | `true`  |
| `system.2fa.needed`   | Require 2FA          | `false` |
| `system.ads.notify`   | Update notifications | `op`    |

## License

**MIT License** — see [`LICENSE`](LICENSE).
