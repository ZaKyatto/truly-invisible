package zakyatto.trulyinvisible.mob;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.config.TrulyInvisibleConfig;

/**
 * Tracks which mobs may target an invisible player in HIDDEN mode because the player attacked them
 * (or a mob that alerted them). Entries expire lazily: an expired entry simply fails the next check.
 */
public final class Retaliation {
	private static final long NONE = Long.MIN_VALUE;
	private static final int PRUNE_THRESHOLD = 32;

	private Retaliation() {
	}

	/**
	 * Fabric {@code AFTER_DAMAGE} handler. Grants retaliation when vanilla itself just recorded the
	 * invisible player as the mob's attacker, which mirrors vanilla's rules for projectiles, thrown
	 * potions and damage types that must not cause anger.
	 */
	public static void onDamaged(LivingEntity victim, DamageSource source) {
		if (!(victim instanceof Mob mob) || !(source.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		TrulyInvisibleConfig config = ConfigManager.get();
		if (MobDetection.isHiddenModeTarget(player, config)
			&& mob.getLastHurtByMobTimestamp() == mob.tickCount
			&& mob.getLastHurtByMob() == player) {
			grant(player, mob, config);
		}
	}

	/**
	 * Called by vanilla group-alert mechanisms right before {@code alerted} is told to attack
	 * {@code target}. Grants retaliation if the target is a hidden player and the alerting mob
	 * (when known) is itself allowed to target them.
	 */
	public static void onAlerted(@Nullable Mob alerter, Mob alerted, @Nullable LivingEntity target) {
		if (!(target instanceof ServerPlayer player)) {
			return;
		}
		TrulyInvisibleConfig config = ConfigManager.get();
		if (MobDetection.isHiddenModeTarget(player, config) && (alerter == null || !MobDetection.isHiddenFrom(alerter, player))) {
			grant(player, alerted, config);
		}
	}

	static boolean isRetaliating(ServerPlayer player, Mob mob) {
		Int2LongOpenHashMap retaliations = ((RetaliationHolder) player).trulyinvisible$getRetaliations();
		if (retaliations == null || retaliations.isEmpty()) {
			return false;
		}
		long expiry = retaliations.getOrDefault(mob.getId(), NONE);
		if (expiry == NONE) {
			return false;
		}
		if (expiry > currentTick(player)) {
			return true;
		}
		retaliations.remove(mob.getId());
		return false;
	}

	/**
	 * Forgets all retaliating mobs of the player.
	 */
	public static void clear(ServerPlayer player) {
		Int2LongOpenHashMap retaliations = ((RetaliationHolder) player).trulyinvisible$getRetaliations();
		if (retaliations != null) {
			retaliations.clear();
		}
	}

	private static void grant(ServerPlayer player, Mob mob, TrulyInvisibleConfig config) {
		Int2LongOpenHashMap retaliations = ((RetaliationHolder) player).trulyinvisible$getOrCreateRetaliations();
		long now = currentTick(player);
		if (retaliations.size() >= PRUNE_THRESHOLD) {
			retaliations.int2LongEntrySet().removeIf(entry -> entry.getLongValue() <= now);
		}
		retaliations.put(mob.getId(), now + config.retaliationForgetTicks());
	}

	private static long currentTick(ServerPlayer player) {
		return player.level().getServer().getTickCount();
	}
}
