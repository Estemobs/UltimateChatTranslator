# Changelog

All notable changes to Ultimate Chat Translator are documented in this file.

## [Unreleased]

## [1.3.3] - 2027-01-01

### Fixed
- Chat messages are translated again: Google refused the address used for the chat (HTTP 429), so chat now uses the same one as signs and menus

## [1.3.2] - 2026-12-30

### Fixed
- The files for Minecraft 1.20.1, 1.21.4 and 1.21.8 start again: they asked for Minecraft 1.21.1, so Fabric Loader refused them
- Minecraft 1.21.8: opening a chest or the inventory no longer fails
- Minecraft 1.20.1: the mod runs on Java 17, the version this Minecraft uses
- Build: Gradle wrapper 9.8 added; CI and `build.sh` fixed (fabric-loom 1.19 needs Gradle ≥ 9.8 and a JDK ≥ 25 to run Gradle — the mod itself still targets Java 21, or Java 17 for Minecraft 1.20.1)
- `fabric.mod.json` now declares the mod as client-only (`"environment": "client"`), so it is no longer listed as server-compatible on Modrinth
- `renovate.json` is no longer packaged inside the jar
- Translation requests run on a dedicated thread pool instead of the shared ForkJoinPool, and failures are logged instead of silently ignored
- Signs, menus and tooltips are translated again after a network error or a rate limit, instead of staying in the original language; the lines of a sign or tooltip are sent in one request

### Changed
- Sources moved to the standard `src/main/java` / `src/main/resources` layout; empty server entrypoint removed

## [1.3.1] - 2026-07-27

### Fixed
- Your own messages now show the translated text instead of the original in your chat (other players still receive the original)
- Sign translation no longer flickers on dedicated servers
- Several Brazilian Portuguese and Chinese translations in the settings GUI

### Changed
- Translation service now uses a more reliable Google Translate endpoint — no API key required
- Reduced redundant re-translation calls when switching languages

## [1.3.0] - 2026-07-24

- Rewrites I/O in ModConfig.java with try-with-resources
- Renames variables in TranslationService.java

## [1.2.0] - 2026-06-28

Multi-version release.

- Ports the mod to Minecraft 1.21.4 and adds multi-version support (1.20.1, 1.21.1, 1.21.4, 1.21.8) with per-version builds.
- Renames the mod to "Ultimate Chat Translator" and updates all references in code and README.
- Sets Estemobs as the mod author.
- Points the Mod Menu website/issues buttons to the GitHub repo.
- Fixes the error message style for missing translations.

## [1.1.0] - 2026-06-28

- Adds sign translation for signs placed in the world.
- Adds menu and tooltip translation for chest-like menus and item tooltips.
- Adds a localized settings screen, available in any of the 11 supported languages.
- Adds speaker-prefix handling so translated messages keep the original sender's name.
- Adds the MIT license.
- Renames the mod to "Universal Chat Translator".
- Adds automated tests and a GitHub Actions workflow for build and release.

## [1.0.1] - 2026-04-19

- Adds handling of the sent-message language and improves in-chat message processing.

## [1.0.0] - 2026-04-19

Initial release.

- Live chat translation, incoming and outgoing, via Google Translate's public endpoint.
- *Auto Translate* and *Button Mode* translation modes.
- Mod Menu integration for configuring languages in-game.
- Hardened parsing of sent messages and cleaned-up chat mixin constants.

[1.3.0]: https://github.com/Estemobs/UltimateChatTranslator/releases/tag/v1.3.0
