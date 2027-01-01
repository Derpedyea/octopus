package dev.winter.octopus;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

record Config(String botToken, String channelId, boolean floodgate, String panelMessage, String buttonLabel,
		String formTitle, String fieldLabel, String fieldHint, String fieldPlaceholder,
		String successMessage, String notFoundMessage, String invalidMessage) {
	static Config load(Path file) throws IOException {
		if (Files.notExists(file)) {
			Files.createDirectories(file.getParent());
			try (InputStream template = Config.class.getResourceAsStream("/octopus.properties")) {
				Files.copy(template, file);
			}
		}
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(file)) {
			properties.load(reader);
		}
		return new Config(
				require(properties, "bot-token"),
				require(properties, "channel-id"),
				isFloodgate(require(properties, "dot-names")),
				require(properties, "panel-message"),
				require(properties, "button-label"),
				require(properties, "form-title"),
				require(properties, "field-label"),
				require(properties, "field-hint"),
				require(properties, "field-placeholder"),
				require(properties, "success-message"),
				require(properties, "not-found-message"),
				require(properties, "invalid-message"));
	}

	private static boolean isFloodgate(String dotNames) {
		return switch (dotNames) {
			case "floodgate" -> true;
			case "offlinejoin" -> false;
			default -> throw new IllegalArgumentException("dot-names must be floodgate or offlinejoin");
		};
	}

	private static String require(Properties properties, String key) {
		String value = properties.getProperty(key, "").strip();
		if (value.isEmpty()) {
			throw new IllegalArgumentException(key + " is empty");
		}
		return value;
	}
}
