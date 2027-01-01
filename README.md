<img src="assets/icon.svg" width="64" height="64" alt="">

# Octopus

Server-side Fabric mod for Minecraft 26.3. Players click a button in Discord, enter their username, and get whitelisted. Nobody else can join.

All text players see in Discord can be changed in the config.

Names with a dot, like `.Steve`, are whitelisted for the OfflineJoin mod, which lets offline players join an online-mode server. The default text calls these Bedrock names, but real Geyser/Floodgate players are not supported yet: Floodgate gives them different UUIDs.

## Install

1. Put the Octopus jar and [Fabric API](https://modrinth.com/mod/fabric-api) in the server's `mods/` folder. Needs Java 25.
2. Start the server once. It creates `config/octopus.properties`.
3. Follow the guide at the top of that file, then restart.

Installing it turns the whitelist on right away, so run `whitelist add <username>` in the console if you need in before the bot is set up.

## Build

```sh
./gradlew build    # build/libs/octopus-26.3-<version>.jar
```
