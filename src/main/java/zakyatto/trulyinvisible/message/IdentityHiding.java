package zakyatto.trulyinvisible.message;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import zakyatto.trulyinvisible.TrulyInvisible;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.config.MessageMode;
import zakyatto.trulyinvisible.config.TrulyInvisibleConfig;

/**
 * Applies the configured {@link MessageMode} to messages that may reference invisible players.
 */
public final class IdentityHiding {
	private IdentityHiding() {
	}

	/**
	 * Analyzes a message once, so it can then be rendered for different audiences.
	 *
	 * @param message the original vanilla message
	 * @param server  the server, used to resolve referenced players
	 * @param subject the entity the message is about (the victim or the advancement earner); items in
	 *                the message are only hidden when someone <em>other</em> than the subject is hidden,
	 *                because every item in a vanilla death message belongs to the killer
	 * @param kind    a short description for the log, such as "death"
	 */
	public static Prepared prepare(Component message, MinecraftServer server, UUID subject, String kind) {
		TrulyInvisibleConfig config = ConfigManager.get();
		if (config.messageMode() == MessageMode.VANILLA) {
			return new Prepared(message, Set.of(), subject, MessageMode.VANILLA);
		}

		Set<UUID> hidden = ComponentObfuscator.findEntities(message, uuid -> {
			ServerPlayer player = server.getPlayerList().getPlayer(uuid);
			return player != null && config.isHiddenPlayer(player);
		});
		if (!hidden.isEmpty() && config.logHiddenMessages()) {
			String action = config.messageMode() == MessageMode.HIDE ? "Hid" : "Obfuscated";
			TrulyInvisible.LOGGER.info("{} {} message: {}", action, kind, message.getString());
		}
		return new Prepared(message, hidden, subject, config.messageMode());
	}

	/**
	 * A message together with the invisible players it references.
	 *
	 * @param original the unmodified message
	 * @param hidden   UUIDs of referenced players that are hidden (empty in VANILLA mode)
	 * @param subject  the entity the message is about
	 * @param mode     the message mode at the time of analysis
	 */
	public record Prepared(Component original, Set<UUID> hidden, UUID subject, MessageMode mode) {
		/**
		 * The message for a general broadcast, or {@code null} if it must not be sent.
		 */
		public @Nullable Component forBroadcast() {
			if (this.hidden.isEmpty()) {
				return this.original;
			}
			return this.mode == MessageMode.HIDE ? null : this.render(this.hidden);
		}

		/**
		 * The message for a single recipient, who is allowed to see their own name, or {@code null}
		 * if it must not be sent.
		 */
		public @Nullable Component forRecipient(UUID recipient) {
			Set<UUID> others = this.without(recipient);
			if (others.isEmpty()) {
				return this.original;
			}
			return this.mode == MessageMode.HIDE ? null : this.render(others);
		}

		/**
		 * The message for a recipient who must always receive something (the victim's death screen):
		 * like {@link #forRecipient}, but obfuscated instead of suppressed in HIDE mode.
		 */
		public Component forRequiredRecipient(UUID recipient) {
			Set<UUID> others = this.without(recipient);
			return others.isEmpty() ? this.original : this.render(others);
		}

		private Set<UUID> without(UUID uuid) {
			if (!this.hidden.contains(uuid)) {
				return this.hidden;
			}
			Set<UUID> others = new HashSet<>(this.hidden);
			others.remove(uuid);
			return others;
		}

		private Component render(Set<UUID> toHide) {
			boolean hideItems = toHide.size() > 1 || !toHide.contains(this.subject);
			return ComponentObfuscator.obfuscate(this.original, toHide, hideItems);
		}
	}
}
