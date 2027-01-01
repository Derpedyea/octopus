package dev.winter.octopus;

import java.util.Optional;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.modals.Modal;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;

class WhitelistBot extends ListenerAdapter {
	private static final String ID = "octopus-whitelist";
	private static final String USERNAME = "username";
	private static final Permission[] PERMISSIONS = {
			Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_HISTORY
	};

	private final MinecraftServer server;
	private final Config config;

	WhitelistBot(MinecraftServer server, Config config) {
		this.server = server;
		this.config = config;
	}

	@Override
	public void onReady(ReadyEvent event) {
		TextChannel channel = event.getJDA().getTextChannelById(config.channelId());
		if (channel == null) {
			Octopus.LOGGER.error("No text channel with channel-id {}. Check the ID, and that the bot is invited: {}",
					config.channelId(), event.getJDA().getInviteUrl(PERMISSIONS));
			return;
		}
		if (!channel.getGuild().getSelfMember().hasPermission(channel, PERMISSIONS)) {
			Octopus.LOGGER.error("The bot needs View Channel, Send Messages and Read Message History in #{}",
					channel.getName());
			return;
		}

		ActionRow row = ActionRow.of(Button.success(ID, config.buttonLabel()));
		channel.getHistory().retrievePast(100).queue(messages -> messages.stream()
				.filter(this::isPanel)
				.findFirst()
				.ifPresentOrElse(
						panel -> panel.editMessage(config.panelMessage()).setComponents(row).queue(),
						() -> channel.sendMessage(config.panelMessage()).setComponents(row).queue()));
		Octopus.LOGGER.info("Discord whitelist ready in #{}", channel.getName());
	}

	private boolean isPanel(Message message) {
		return message.getAuthor().equals(message.getJDA().getSelfUser())
				&& message.getComponentTree().find(Button.class, button -> ID.equals(button.getCustomId())).isPresent();
	}

	@Override
	public void onButtonInteraction(ButtonInteractionEvent event) {
		if (!event.getComponentId().equals(ID)) {
			return;
		}
		TextInput username = TextInput.create(USERNAME, TextInputStyle.SHORT)
				.setPlaceholder(config.fieldPlaceholder())
				.setRequiredRange(1, 18)
				.build();
		event.replyModal(Modal.create(ID, config.formTitle())
				.addComponents(Label.of(config.fieldLabel(), config.fieldHint(), username))
				.build()).queue();
	}

	@Override
	public void onModalInteraction(ModalInteractionEvent event) {
		if (!event.getModalId().equals(ID)) {
			return;
		}
		String username = event.getValue(USERNAME).getAsString().strip();
		boolean bedrock = config.floodgate() && username.startsWith(".");
		if (!username.matches(bedrock ? "\\.[\\p{L}\\p{N}_ #]+" : "\\.?\\w{1,16}")) {
			event.reply(config.invalidMessage()).setEphemeral(true).queue();
			return;
		}

		event.deferReply(true).queue();
		Optional<NameAndId> player;
		if (bedrock) {
			player = BedrockLookup.find(username.substring(1));
		} else if (username.startsWith(".")) {
			player = Optional.of(offlinePlayer(username));
		} else {
			player = server.services().nameToIdCache().get(username);
		}
		if (player.isEmpty()) {
			event.getHook().sendMessage(config.notFoundMessage()).queue();
			return;
		}
		server.execute(() -> {
			whitelist(player.get(), event.getUser().getName(), event.getUser().getId());
			event.getHook().sendMessage(config.successMessage().replace("{username}", player.get().name().replace("_", "\\_")))
					.queue();
		});
	}

	/** Must match OfflineJoin: the UUID comes from the name without the dot, and the dotted name is cut to 16. */
	private static NameAndId offlinePlayer(String dottedName) {
		return new NameAndId(NameAndId.createOffline(dottedName.substring(1)).id(),
				dottedName.substring(0, Math.min(dottedName.length(), 16)));
	}

	private void whitelist(NameAndId player, String discordName, String discordId) {
		UserWhiteList whitelist = server.getPlayerList().getWhiteList();
		if (!whitelist.isWhiteListed(player)) {
			whitelist.add(new UserWhiteListEntry(player));
			// Mojang cannot resolve dotted names, so /whitelist remove only finds them in this cache.
			server.services().nameToIdCache().add(player);
			Octopus.LOGGER.info("{} ({}) whitelisted {}", discordName, discordId, player.name());
		}
	}
}
