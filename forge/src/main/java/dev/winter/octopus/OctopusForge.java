package dev.winter.octopus;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod("octopus")
public class OctopusForge {
	public OctopusForge() {
		if (!FMLEnvironment.dist.isDedicatedServer()) {
			return;
		}
		Octopus octopus = new Octopus();
		MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) ->
				octopus.start(new MinecraftPlatform(event.getServer()), FMLPaths.CONFIGDIR.get()));
		MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> octopus.stop());
	}
}
