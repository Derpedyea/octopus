package dev.winter.octopus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

@Mod(value = "octopus", dist = Dist.DEDICATED_SERVER)
public class OctopusNeoForge {
	public OctopusNeoForge() {
		Octopus octopus = new Octopus();
		NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) ->
				octopus.start(new MinecraftPlatform(event.getServer()), FMLPaths.CONFIGDIR.get()));
		NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> octopus.stop());
	}
}
