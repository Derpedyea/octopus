package dev.winter.octopus;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;

record MinecraftPlatform(MinecraftServer server) implements Platform {
	@Override
	public void enableWhitelist() {
		server.getPlayerList().setUsingWhiteList(true);
		server.setEnforceWhitelist(true);
	}

	@Override
	public Optional<Player> findJavaPlayer(String username) {
		return server.getProfileCache().get(username).map(found -> new Player(found.getId(), found.getName()));
	}

	@Override
	public void runOnServerThread(Runnable task) {
		server.execute(task);
	}

	@Override
	public boolean whitelist(Player player) {
		GameProfile profile = new GameProfile(player.id(), player.name());
		UserWhiteList whitelist = server.getPlayerList().getWhiteList();
		if (whitelist.isWhiteListed(profile)) {
			return false;
		}
		whitelist.add(new UserWhiteListEntry(profile));
		// Mojang cannot resolve dotted names, so /whitelist remove only finds them in this cache.
		server.getProfileCache().add(profile);
		return true;
	}
}
