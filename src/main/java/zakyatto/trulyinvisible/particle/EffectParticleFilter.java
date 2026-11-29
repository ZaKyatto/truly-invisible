package zakyatto.trulyinvisible.particle;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.config.TrulyInvisibleConfig;
import zakyatto.trulyinvisible.mixin.particle.LivingEntityAccessor;

/**
 * Filters the synced effect particle data of invisible entities before it is sent to other players.
 * The entity's real effects and its server-side data are never modified.
 */
public final class EffectParticleFilter {
	private static final EntityDataAccessor<List<ParticleOptions>> EFFECT_PARTICLES = LivingEntityAccessor.trulyinvisible$getEffectParticlesData();

	private EffectParticleFilter() {
	}

	/**
	 * Returns whether other players should receive filtered particle data for this entity.
	 */
	public static boolean shouldFilter(Entity entity, TrulyInvisibleConfig config) {
		if (!config.hideParticles() || !entity.isInvisible() || !(entity instanceof LivingEntity)) {
			return false;
		}
		return entity instanceof ServerPlayer player ? config.isHiddenPlayer(player) : config.applyToMobs() && config.isEnabledIn(entity.level());
	}

	/**
	 * Returns a copy of the packet with the effect particle value filtered, or {@code null} if the
	 * packet needs no change (entity not hidden, or packet doesn't contain particle data).
	 */
	public static @Nullable ClientboundSetEntityDataPacket filterPacket(Entity entity, ClientboundSetEntityDataPacket packet, TrulyInvisibleConfig config) {
		if (!shouldFilter(entity, config)) {
			return null;
		}
		List<SynchedEntityData.DataValue<?>> filtered = filterValues((LivingEntity) entity, packet.packedItems(), config);
		return filtered != null ? new ClientboundSetEntityDataPacket(packet.id(), filtered) : null;
	}

	/**
	 * Returns a copy of the values with the effect particle value filtered, or {@code null} if the
	 * list doesn't contain particle data.
	 */
	public static @Nullable List<SynchedEntityData.DataValue<?>> filterValues(LivingEntity entity, List<SynchedEntityData.DataValue<?>> values, TrulyInvisibleConfig config) {
		int particlesId = EFFECT_PARTICLES.id();
		for (int i = 0; i < values.size(); i++) {
			if (values.get(i).id() == particlesId) {
				List<SynchedEntityData.DataValue<?>> copy = new ArrayList<>(values);
				copy.set(i, SynchedEntityData.DataValue.create(EFFECT_PARTICLES, visibleParticles(entity, config)));
				return copy;
			}
		}
		return null;
	}

	private static List<ParticleOptions> visibleParticles(LivingEntity entity, TrulyInvisibleConfig config) {
		if (config.hideAllEffectParticlesWhileInvisible()) {
			return List.of();
		}
		List<ParticleOptions> particles = new ArrayList<>();
		for (MobEffectInstance effect : entity.getActiveEffects()) {
			if (effect.isVisible() && !effect.is(MobEffects.INVISIBILITY)) {
				particles.add(effect.getParticleOptions());
			}
		}
		return particles;
	}

	/**
	 * Marks the entity's particle data dirty so it is resent (and re-filtered) on the next sync,
	 * even if the particle list itself didn't change.
	 */
	public static void forceResync(LivingEntity entity) {
		SynchedEntityData data = entity.getEntityData();
		data.set(EFFECT_PARTICLES, data.get(EFFECT_PARTICLES), true);
	}

	/**
	 * Forces a particle resync for every invisible living entity, used after a config reload.
	 */
	public static void resyncAll(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			for (Entity entity : level.getAllEntities()) {
				if (entity instanceof LivingEntity living && living.isInvisible()) {
					forceResync(living);
				}
			}
		}
	}
}
