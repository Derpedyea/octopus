package dev.winter.octopus;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class OctopusPaper extends JavaPlugin implements Listener {
	private final Octopus octopus = new Octopus();

	@Override
	public void onEnable() {
		getServer().getPluginManager().registerEvents(this, this);
		octopus.start(new PaperPlatform(this), getDataFolder().toPath());
	}

	@Override
	public void onDisable() {
		octopus.stop();
	}

	@EventHandler
	public void onLogin(AsyncPlayerPreLoginEvent event) {
		BedrockLookup.remember(new Player(event.getUniqueId(), event.getName()));
	}
}
