package zakyatto.trulyinvisible;

import java.io.IOException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zakyatto.trulyinvisible.command.TrulyInvisibleCommand;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.mob.Retaliation;

/**
 * Server-side entrypoint for Truly Invisible.
 */
public final class TrulyInvisible implements ModInitializer {
	public static final String MOD_ID = "truly-invisible";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Loaded on server start rather than here, so entity types added by other mods can be resolved.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			try {
				ConfigManager.load();
			} catch (IOException e) {
				LOGGER.error("Failed to load config, using defaults", e);
			}
		});
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> TrulyInvisibleCommand.register(dispatcher));
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> Retaliation.onDamaged(entity, source));
	}
}
