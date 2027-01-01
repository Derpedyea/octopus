<p align="center"><img src="assets/hero.png" width="570" alt="Octopus"></p>

# Octopus

Server-side mod and plugin for Fabric, NeoForge, Forge and Paper. Players click a button in Discord, enter their username, and get whitelisted. Nobody else can join.

- **Java players** enter their username.
- **Bedrock players** enter their gamertag with a dot in front, like `.Steve`. Needs [Geyser](https://modrinth.com/mod/geyser) and [Floodgate](https://modrinth.com/mod/floodgate) on the server.
- All text players see in Discord can be changed in the config.

## Install

1. Download the jar for your server from the [latest release](https://github.com/Derpedyea/octopus/releases/latest):

   | Server | Minecraft | Folder |
   | --- | --- | --- |
   | Paper, Folia, Purpur | 1.20.6 to 26.4.1 | `plugins/` |
   | Fabric, with [Fabric API](https://modrinth.com/mod/fabric-api) | 1.20.1 to 1.21.8, 1.21.10 to 26.4.1 | `mods/` |
   | NeoForge | 1.21.1, 1.21.10 to 26.4.1 | `mods/` |
   | Forge | 1.20.1 | `mods/` |

   The file name says which loader and Minecraft versions a jar is for.
2. Start the server once. It creates `octopus.properties` in `config/`, or in `plugins/Octopus/` on Paper.
3. Follow the guide at the top of that file, then restart.

Installing it turns the whitelist on right away, so run `whitelist add <username>` in the console if you need in before the bot is set up.

## Bedrock notes

- If a gamertag is not found, the player should try to join once. They are turned away, but the server now knows them, so entering it in Discord again works until the next restart.
- Players who linked their Bedrock account to a Java account enter their Java username, without a dot.
- Keep Floodgate's default `username-prefix: "."` and `replace-spaces: true`.

## Offline Java players

With the OfflineJoin mod instead of Floodgate, set `dot-names=offlinejoin`. Dotted names then whitelist offline Java players, and capitals must match their launcher. These names are not verified, so anyone who knows one can join with it.

## Build

```sh
./gradlew build    # all jars, in build/libs/
```

Needs Java 25. `./gradlew :paper:build` builds one; `./gradlew projects` lists them.

| Folder | Contents |
| --- | --- |
| `common/` | The Discord bot, config and Bedrock lookup. No Minecraft code. |
| `minecraft/` | Whitelist code shared by the mod loaders, one folder per version of Minecraft's API. |
| `fabric/`, `neoforge/`, `forge/`, `paper/` | Entry point and metadata. Each `gradle.properties` inside is one jar. |

To support a new Minecraft version, test the newest jar on it and raise `minecraft_max`. If Minecraft's API changed, add a folder with its own `gradle.properties` and list it in `settings.gradle`.

## Release

Push a tag and GitHub Actions builds the jars with that version and publishes them:

```sh
git tag v1.0.1 && git push origin v1.0.1
```

## License

[MIT](LICENSE)
