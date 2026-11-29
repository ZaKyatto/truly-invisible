package zakyatto.trulyinvisible.command;

import com.mojang.brigadier.CommandDispatcher;
import java.io.IOException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import zakyatto.trulyinvisible.TrulyInvisible;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.particle.EffectParticleFilter;

/**
 * {@code /trulyinvisible reload}, restricted to operators (permission level 2, like {@code /reload}).
 */
public final class TrulyInvisibleCommand {
	private TrulyInvisibleCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("trulyinvisible")
			.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
			.then(Commands.literal("reload").executes(context -> reload(context.getSource()))));
	}

	private static int reload(CommandSourceStack source) {
		try {
			ConfigManager.load();
		} catch (IOException e) {
			TrulyInvisible.LOGGER.error("Failed to reload config", e);
			source.sendFailure(Component.literal("Failed to reload Truly Invisible config: " + e.getMessage()));
			return 0;
		}
		// Particle filtering may have changed for entities that are already invisible.
		EffectParticleFilter.resyncAll(source.getServer());
		source.sendSuccess(() -> Component.literal("Truly Invisible config reloaded (see the server log for any warnings)."), true);
		return 1;
	}
}
