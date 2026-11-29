package zakyatto.trulyinvisible.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;
import zakyatto.trulyinvisible.TrulyInvisible;

/**
 * Loads, validates and holds the mod configuration stored in {@code config/truly-invisible.properties}.
 */
public final class ConfigManager {
	private static final String FILE_NAME = TrulyInvisible.MOD_ID + ".properties";

	private static final List<Option> OPTIONS = List.of(
		new Option("Effect particles", "hideParticles", "true", """
			Hide the effect particles of invisible players from other players.
			The effects themselves are not changed; only what other players are sent is filtered."""),
		new Option(null, "hideAllEffectParticlesWhileInvisible", "true", """
			true:  hide the particles of every effect (speed, strength, ...) while invisible.
			false: only hide the particles of the invisibility effect itself."""),
		new Option(null, "selfSeesParticles", "false", """
			Whether invisible players still see their own effect particles."""),
		new Option(null, "applyToMobs", "true", """
			Also hide the effect particles of invisible non-player entities."""),

		new Option("Messages", "messageMode", "OBFUSCATE", """
			How death, kill and advancement messages are shown when the player involved
			is invisible at the moment of the event.
			  VANILLA:   unchanged vanilla messages.
			  OBFUSCATE: replace the invisible player's name, team prefix/suffix/color and
			             (if they are the killer) the item name with obfuscated text.
			  HIDE:      do not broadcast the message at all."""),
		new Option(null, "logHiddenMessages", "true", """
			Write the original text of every obfuscated or hidden message to the server log,
			so operators can still see what happened."""),

		new Option("Mob detection", "mobDetectionMode", "HIDDEN", """
			How mobs detect invisible players.
			  VANILLA: vanilla rules (reduced detection range, armor increases visibility).
			  HIDDEN:  mobs cannot detect or target invisible players at all, unless the player
			           attacks them (nearby mobs alerted by vanilla group retaliation included)."""),
		new Option(null, "retaliationForgetSeconds", "10", """
			HIDDEN mode: seconds after the player's last attack until a retaliating mob forgets
			them again. Range: 1-3600."""),
		new Option(null, "armorRevealsInHiddenMode", "false", """
			HIDDEN mode: if true, wearing any armor restores vanilla detection."""),
		new Option(null, "excludedMobs", "minecraft:warden, minecraft:ender_dragon, minecraft:wither", """
			Entity IDs that always use vanilla detection, comma-separated."""),

		new Option("Dimensions", "disabledDimensions", "", """
			Dimension IDs in which every feature of this mod behaves like vanilla, comma-separated.
			Example: minecraft:the_nether, minecraft:the_end""")
	);

	private static final Map<String, Option> OPTIONS_BY_KEY = OPTIONS.stream()
		.collect(Collectors.toUnmodifiableMap(Option::key, Function.identity()));

	private static volatile TrulyInvisibleConfig current = parse(Map.of(), false);

	private ConfigManager() {
	}

	/**
	 * Returns the active configuration. Cheap enough to call on hot paths.
	 */
	public static TrulyInvisibleConfig get() {
		return current;
	}

	/**
	 * Reads the config file, creating it or adding missing options first if necessary, and makes
	 * the result the active configuration. Invalid values are logged and replaced by their defaults.
	 *
	 * @throws IOException if the file cannot be read or written; the active configuration is then unchanged
	 */
	public static void load() throws IOException {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
		Map<String, String> raw = Files.exists(path) ? read(path) : Map.of();

		for (String key : raw.keySet()) {
			if (!OPTIONS_BY_KEY.containsKey(key)) {
				TrulyInvisible.LOGGER.warn("Unknown config option '{}' in {}", key, path);
			}
		}

		TrulyInvisibleConfig parsed = parse(raw, true);
		if (!raw.keySet().containsAll(OPTIONS_BY_KEY.keySet())) {
			write(path, raw);
		}
		current = parsed;
	}

	private static Map<String, String> read(Path path) throws IOException {
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			properties.load(reader);
		}
		Map<String, String> raw = new HashMap<>();
		properties.forEach((key, value) -> raw.put(key.toString(), value.toString().trim()));
		return raw;
	}

	private static void write(Path path, Map<String, String> raw) throws IOException {
		StringBuilder out = new StringBuilder()
			.append("# Truly Invisible configuration\n")
			.append("# Apply changes with /trulyinvisible reload (operators only) or a server restart.\n")
			.append("# Invalid values are reported in the server log and replaced by their defaults.\n");

		for (Option option : OPTIONS) {
			out.append('\n');
			if (option.section() != null) {
				out.append("# ===== ").append(option.section()).append(" =====\n\n");
			}
			option.comment().lines().forEach(line -> out.append("# ").append(line).append('\n'));
			out.append("# Default: ").append(option.defaultValue().isEmpty() ? "(empty)" : option.defaultValue()).append('\n');
			out.append(option.key()).append(" = ").append(raw.getOrDefault(option.key(), option.defaultValue())).append('\n');
		}

		Files.createDirectories(path.getParent());
		Path temp = path.resolveSibling(FILE_NAME + ".tmp");
		Files.writeString(temp, out, StandardCharsets.UTF_8);
		Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}

	private static TrulyInvisibleConfig parse(Map<String, String> raw, boolean warn) {
		Parser parser = new Parser(raw, warn);
		return new TrulyInvisibleConfig(
			parser.bool("hideParticles"),
			parser.bool("hideAllEffectParticlesWhileInvisible"),
			parser.bool("selfSeesParticles"),
			parser.bool("applyToMobs"),
			parser.enumValue("messageMode", MessageMode.class),
			parser.bool("logHiddenMessages"),
			parser.enumValue("mobDetectionMode", MobDetectionMode.class),
			parser.integer("retaliationForgetSeconds", 1, 3600),
			parser.bool("armorRevealsInHiddenMode"),
			parser.entityTypes("excludedMobs"),
			parser.identifiers("disabledDimensions")
		);
	}

	private record Option(@Nullable String section, String key, String defaultValue, String comment) {
	}

	private record Parser(Map<String, String> raw, boolean warn) {
		boolean bool(String key) {
			return this.parse(key, value -> switch (value.toLowerCase(Locale.ROOT)) {
				case "true" -> true;
				case "false" -> false;
				default -> null;
			}, "true or false");
		}

		<E extends Enum<E>> E enumValue(String key, Class<E> type) {
			return this.parse(key, value -> {
				try {
					return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
				} catch (IllegalArgumentException e) {
					return null;
				}
			}, "one of " + Arrays.toString(type.getEnumConstants()));
		}

		int integer(String key, int min, int max) {
			return this.parse(key, value -> {
				try {
					int parsed = Integer.parseInt(value);
					return parsed >= min && parsed <= max ? parsed : null;
				} catch (NumberFormatException e) {
					return null;
				}
			}, "a whole number from " + min + " to " + max);
		}

		Set<Identifier> identifiers(String key) {
			Set<Identifier> result = new LinkedHashSet<>();
			for (String entry : this.listEntries(key)) {
				Identifier id = Identifier.tryParse(entry);
				if (id != null) {
					result.add(id);
				} else {
					this.warnInvalidEntry(key, entry, "not a valid ID");
				}
			}
			return result;
		}

		Set<EntityType<?>> entityTypes(String key) {
			Set<EntityType<?>> result = new LinkedHashSet<>();
			for (Identifier id : this.identifiers(key)) {
				BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresentOrElse(
					result::add,
					() -> this.warnInvalidEntry(key, id.toString(), "unknown entity type")
				);
			}
			return result;
		}

		private List<String> listEntries(String key) {
			return Arrays.stream(this.value(key).split(","))
				.map(String::trim)
				.filter(entry -> !entry.isEmpty())
				.toList();
		}

		private String value(String key) {
			String value = this.raw.get(key);
			return value != null ? value : OPTIONS_BY_KEY.get(key).defaultValue();
		}

		private <T> T parse(String key, Function<String, @Nullable T> parser, String expected) {
			T parsed = parser.apply(this.value(key));
			if (parsed != null) {
				return parsed;
			}
			String fallback = OPTIONS_BY_KEY.get(key).defaultValue();
			if (this.warn) {
				TrulyInvisible.LOGGER.warn("Invalid value '{}' for config option '{}' (expected {}), using default '{}'",
					this.value(key), key, expected, fallback);
			}
			return parser.apply(fallback);
		}

		private void warnInvalidEntry(String key, String entry, String reason) {
			if (this.warn) {
				TrulyInvisible.LOGGER.warn("Ignoring '{}' in config option '{}': {}", entry, key, reason);
			}
		}
	}
}
