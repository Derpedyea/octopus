![An octopus pressing a "Get whitelisted" button and holding up whitelisted player names](assets/hero.png)

# Octopus

Server-side Fabric mod for Minecraft 26.3. Players click a button in Discord, enter their username, and get whitelisted. Nobody else can join.

- **Java players** enter their username.
- **Bedrock players** enter their gamertag with a dot in front, like `.Steve`. Needs [Geyser](https://modrinth.com/mod/geyser) and [Floodgate](https://modrinth.com/mod/floodgate) on the server.
- All text players see in Discord can be changed in the config.

## Install

1. Put the jar from the [latest release](https://github.com/Derpedyea/octopus/releases/latest) and [Fabric API](https://modrinth.com/mod/fabric-api) in the server's `mods/` folder. Needs Java 25.
2. Start the server once. It creates `config/octopus.properties`.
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
./gradlew build    # build/libs/octopus-26.3-<version>.jar
```

## Release

Push a tag and GitHub Actions builds the jar with that version and publishes it:

```sh
git tag v1.0.1 && git push origin v1.0.1
```

## License

[MIT](LICENSE)
