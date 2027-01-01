package dev.winter.octopus;

import com.destroystokyo.paper.profile.PlayerProfile;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;

record PaperPlatform(Plugin plugin) implements Platform {
	@Override
	public void enableWhitelist() {
		plugin.getServer().setWhitelist(true);
		plugin.getServer().setWhitelistEnforced(true);
	}

	@Override
	public Optional<Player> findJavaPlayer(String username) {
		PlayerProfile profile = plugin.getServer().createProfile(username);
		return profile.complete(false) ? Optional.of(new Player(profile.getId(), profile.getName())) : Optional.empty();
	}

	@Override
	public void runOnServerThread(Runnable task) {
		plugin.getServer().getGlobalRegionScheduler().execute(plugin, task);
	}

	/**
	 * The API cannot whitelist a UUID together with a name, so this goes through CraftServer. Its profile type is
	 * GameProfile up to 1.21.8 and NameAndId since. Both are created from a UUID and a name.
	 */
	@Override
	public boolean whitelist(Player player) {
		Server server = plugin.getServer();
		try {
			Method getOfflinePlayer = Arrays.stream(server.getClass().getMethods())
					.filter(method -> method.getName().equals("getOfflinePlayer"))
					.filter(method -> !Set.of(UUID.class, String.class).contains(method.getParameterTypes()[0]))
					.findFirst().orElseThrow(NoSuchMethodException::new);
			Class<?> profileType = getOfflinePlayer.getParameterTypes()[0];
			Object profile = profileType.getConstructor(UUID.class, String.class).newInstance(player.id(), player.name());

			OfflinePlayer offlinePlayer = (OfflinePlayer) getOfflinePlayer.invoke(server, profile);
			if (offlinePlayer.isWhitelisted()) {
				return false;
			}
			offlinePlayer.setWhitelisted(true);

			// Mojang cannot resolve dotted names, so /whitelist remove only finds them in this cache.
			Object minecraftServer = call(server, "getServer");
			Object cache = profileType.getSimpleName().equals("NameAndId")
					? call(call(minecraftServer, "services"), "nameToIdCache")
					: call(minecraftServer, "getProfileCache");
			cache.getClass().getMethod("add", profileType).invoke(cache, profile);
			return true;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("This Paper version is not supported", e);
		}
	}

	private static Object call(Object target, String method) throws ReflectiveOperationException {
		return target.getClass().getMethod(method).invoke(target);
	}
}
