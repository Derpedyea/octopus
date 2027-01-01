package dev.winter.octopus;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executors;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Octopus {
	static final Logger LOGGER = LoggerFactory.getLogger("octopus");

	private JDA jda;

	public void start(Platform platform, Path configDir) {
		platform.enableWhitelist();

		Path file = configDir.resolve("octopus.properties");
		try {
			Config config = Config.load(file);
			jda = JDABuilder.createLight(config.botToken(), List.of())
					// Username lookups block, and by default events run on the gateway thread.
					.setEventPool(Executors.newCachedThreadPool(), true)
					.addEventListeners(new WhitelistBot(platform, config))
					.build();
		} catch (Exception e) {
			LOGGER.error("Discord bot not started: {}. Follow the guide in {}, then restart. The whitelist is on.",
					e.getMessage(), file);
		}
	}

	public void stop() {
		if (jda != null) {
			jda.shutdownNow();
		}
	}
}
