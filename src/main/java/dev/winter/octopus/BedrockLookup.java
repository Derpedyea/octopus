package dev.winter.octopus;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.players.NameAndId;

public class BedrockLookup {
	private static final String XUID_URL = "https://api.geysermc.org/v2/xbox/xuid/";
	private static final HttpClient HTTP = HttpClient.newHttpClient();
	private static final Map<String, NameAndId> SEEN = new ConcurrentHashMap<>();

	/** Geyser only reports gamertags to its API after a successful login, which the whitelist blocks for new players. */
	public static void remember(NameAndId player) {
		if (player.id().getMostSignificantBits() == 0) {
			SEEN.put(player.name().toLowerCase(Locale.ROOT), player);
		}
	}

	/** Finds the name and UUID that Floodgate gives this player. */
	static Optional<NameAndId> find(String input) {
		// In game, spaces show as underscores. Gamertags never contain underscores.
		String gamertag = input.replace('_', ' ').replace("#", "").strip();
		String dotted = "." + gamertag.replace(' ', '_');
		String name = dotted.substring(0, Math.min(dotted.length(), 16));
		NameAndId seen = SEEN.get(name.toLowerCase(Locale.ROOT));
		if (seen != null) {
			return Optional.of(seen);
		}

		String encoded = URLEncoder.encode(gamertag, StandardCharsets.UTF_8).replace("+", "%20");
		HttpRequest request = HttpRequest.newBuilder(URI.create(XUID_URL + encoded))
				.timeout(Duration.ofSeconds(10))
				.build();
		try {
			HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() != 200) {
				return Optional.empty();
			}
			long xuid = JsonParser.parseString(response.body()).getAsJsonObject().get("xuid").getAsLong();
			return Optional.of(new NameAndId(new UUID(0, xuid), name));
		} catch (IOException | InterruptedException e) {
			Octopus.LOGGER.warn("Gamertag lookup failed", e);
			return Optional.empty();
		}
	}
}
