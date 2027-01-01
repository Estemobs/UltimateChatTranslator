<div align="center">

<img src="src/main/resources/assets/chat_language_translate/icon.png" width="96" height="96" alt="Ultimate Chat Translator icon" />

# Ultimate Chat Translator

**Automatically translates chat, signs, and in-game menus to the language you choose — live, in Minecraft.**

[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![Minecraft 1.20.1 - 1.21.8](https://img.shields.io/badge/Minecraft-1.20.1%20--%201.21.8-blue.svg)](https://fabricmc.net/)
[![Test Mod](https://github.com/Estemobs/UltimateChatTranslator/actions/workflows/tests.yml/badge.svg)](https://github.com/Estemobs/UltimateChatTranslator/actions/workflows/tests.yml)
[![Modrinth](https://img.shields.io/modrinth/v/ultimatechattranslator?label=Modrinth&color=00af5c)](https://modrinth.com/project/ultimatechattranslator)
[![GitHub Releases](https://img.shields.io/github/v/release/Estemobs/UltimateChatTranslator)](https://github.com/Estemobs/UltimateChatTranslator/releases)

</div>

## Features

- **Live chat translation** — incoming chat messages are translated to your chosen language as they appear.
- **Your own messages too** — what you type is shown translated in your own chat. Other players still receive your original text.
- **Two translation modes** — *Auto Translate* (everything is translated automatically) or *Button Mode* (a small clickable button appears next to each message, translate on demand).
- **Sign translation** — signs placed in the world are translated automatically when you look at them.
- **Menu & tooltip translation** — titles of chest-like menus (shops, spawn menus, etc.) and item tooltips are translated when they're not already in your language.
- **Localized settings screen** — the mod's own settings menu can be displayed in any of the 11 supported languages, independently of which languages you translate to/from.
- **Mod Menu integration** — every setting is one click away if you have [Mod Menu](https://modrinth.com/mod/modmenu) installed.

## Screenshots

**Chat, in Button Mode**: click `[Translate]` and the translation appears below.

![Minecraft chat with three messages in French, Spanish and German, each followed by a [Translate] button, and their English translations below.](docs/images/chat.webp)

**Signs, menus and item tooltips**

![Two columns. Left, the original: signs in French, Spanish and German and a shop menu in Spanish. Right, with the mod set to English: the same signs and menu in English.](docs/images/signs-and-menus.webp)

**Settings**, through Mod Menu: the languages for received and sent messages, and the language of the menu itself (11 available)

![The settings screen twice: in English on the left, in French on the right, after a click on the settings language button.](docs/images/settings.webp)

## Requirements

- Minecraft **1.20.1**, **1.21.1**, **1.21.4**, or **1.21.8**
- [Fabric Loader](https://fabricmc.net/use/) `>= 0.18.4`
- [Fabric API](https://modrinth.com/mod/fabric-api) (matching your Minecraft version)
- [Mod Menu](https://modrinth.com/mod/modmenu) *(optional, recommended for the settings screen)*

## Installation

1. Download the `.jar` matching your Minecraft version from [Modrinth](https://modrinth.com/project/ultimatechattranslator) or [GitHub Releases](https://github.com/Estemobs/UltimateChatTranslator/releases).
2. Drop it into your `mods` folder alongside Fabric API.
3. Launch Minecraft with the Fabric profile.
4. Open the settings via Mod Menu (or edit the generated config file) to pick your languages.

## Configuration

Open the mod's settings screen (via Mod Menu) to configure:

| Setting | Description |
|---|---|
| Mod Enabled | Turns all translation on/off. |
| Mode | *Auto Translate* (automatic) or *Button Mode* (click to translate). |
| Received msgs language | Language incoming chat messages are translated to. |
| Sent msgs language | Language your own messages are translated to, in your chat only. |
| Debug | Prints diagnostic info to chat. |
| In-game signs/menus | Toggles translation of signs, menu titles, and item tooltips. |
| Settings language | Language of this settings screen itself. |

Settings are saved to `chat_language_translate.json` in your Fabric config folder.

## Building from source

The project ships the Gradle wrapper (Gradle 9.8), so no Gradle install is needed.
You only need a **JDK 25 or newer** to run the build (fabric-loom 1.19 requirement);
the resulting jar still targets Java 21, like Minecraft.

```bash
./build.sh          # checks the JDK, then runs ./gradlew build
# or directly:
./gradlew build
```

The built jar is placed in `build/libs/`.

## How it works

Translation is performed through Google Translate's public web endpoint — **no API key required**, no configuration needed. **Privacy:** the text being translated (chat messages, sign text, menu titles) is sent to Google. All translation hooks are client-side only via [Fabric](https://fabricmc.net/) and [Mixin](https://github.com/SpongePowered/Mixin); no server-side component is needed.

> **Note:** The endpoint is undocumented and best-effort — occasional rate limits or downtime are possible.

## Contributing

Issues and pull requests are welcome. The test suite (`./gradlew test`) covers the pure translation/config logic and runs automatically on every push and pull request.

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for release notes.

## License

Released under the [MIT License](LICENSE).
