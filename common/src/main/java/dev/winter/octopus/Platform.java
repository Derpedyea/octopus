package dev.winter.octopus;

import java.util.Optional;

public interface Platform {
	void enableWhitelist();

	/** Blocks while it asks Mojang. */
	Optional<Player> findJavaPlayer(String username);

	void runOnServerThread(Runnable task);

	/** Returns false if the player was already whitelisted. */
	boolean whitelist(Player player);
}
