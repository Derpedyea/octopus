package dev.winter.octopus;

import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;

record MinecraftPlatform(MinecraftServer server) implements Platform {
	@Override
	public void enableWhitelist() {
		server.setUsingWhitelist(true);
		server.setEnforceWhitelist(true);
	}

	@Override
	public Optional<Player> findJavaPlayer(String username) {
		return server.services().nameToIdCache().get(username).map(found -> new Player(found.id(), found.name()));
	}

	@Override
	public void runOnServerThread(Runnable task) {
		server.execute(task);
	}

	@Override
	public boolean whitelist(Player player) {
		NameAndId profile = new NameAndId(player.id(), player.name());
		UserWhiteList whitelist = server.getPlayerList().getWhiteList();
		if (whitelist.isWhiteListed(profile)) {
			return false;
		}
		whitelist.add(new UserWhiteListEntry(profile));
		// Mojang cannot resolve dotted names, so /whitelist remove only finds them in this cache.
		server.services().nameToIdCache().add(profile);
		return true;
	}
}
