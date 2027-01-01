package dev.winter.octopus;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executors;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Octopus implements DedicatedServerModInitializer {
	static final Logger LOGGER = LoggerFactory.getLogger("octopus");

	private JDA jda;

	@Override
	public void onInitializeServer() {
		ServerLifecycleEvents.SERVER_STARTED.register(this::start);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			if (jda != null) {
				jda.shutdownNow();
			}
		});
	}

	private void start(MinecraftServer server) {
		server.setUsingWhitelist(true);
		server.setEnforceWhitelist(true);

		Path file = FabricLoader.getInstance().getConfigDir().resolve("octopus.properties");
		try {
			Config config = Config.load(file);
			jda = JDABuilder.createLight(config.botToken(), List.of())
					// Username lookups block, and by default events run on the gateway thread.
					.setEventPool(Executors.newVirtualThreadPerTaskExecutor(), true)
					.addEventListeners(new WhitelistBot(server, config))
					.build();
		} catch (Exception e) {
			LOGGER.error("Discord bot not started: {}. Follow the guide in {}, then restart. The whitelist is on.",
					e.getMessage(), file);
		}
	}
}
