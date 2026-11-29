package zakyatto.trulyinvisible;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import zakyatto.trulyinvisible.mob.Retaliation;
import zakyatto.trulyinvisible.particle.EffectParticleFilter;

/**
 * Reacts to an entity's invisible flag turning on or off. This is the single place where the mod
 * learns about invisibility starting or ending (effect, expiry, milk, death, commands, spectator mode).
 */
public final class InvisibilityTransitions {
	private InvisibilityTransitions() {
	}

	/**
	 * Called right before the entity's invisible flag changes to {@code invisible}.
	 */
	public static void onChanged(Entity entity, boolean invisible) {
		if (!(entity instanceof LivingEntity living) || !(entity.level() instanceof ServerLevel)) {
			return;
		}
		EffectParticleFilter.forceResync(living);
		if (entity instanceof ServerPlayer player) {
			Retaliation.clear(player);
		}
	}
}
