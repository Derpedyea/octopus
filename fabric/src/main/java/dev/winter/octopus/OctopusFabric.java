package dev.winter.octopus;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

public class OctopusFabric implements DedicatedServerModInitializer {
	@Override
	public void onInitializeServer() {
		Octopus octopus = new Octopus();
		ServerLifecycleEvents.SERVER_STARTED.register(server ->
				octopus.start(new MinecraftPlatform(server), FabricLoader.getInstance().getConfigDir()));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> octopus.stop());
	}
}
