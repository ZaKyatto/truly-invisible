package zakyatto.trulyinvisible.mob;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.config.MobDetectionMode;
import zakyatto.trulyinvisible.config.TrulyInvisibleConfig;

/**
 * The single visibility rule behind every mob targeting check in HIDDEN mode.
 */
public final class MobDetection {
	private MobDetection() {
	}

	/**
	 * Returns whether the target must be invisible to the mob: HIDDEN mode is active, the target is
	 * a hidden player, the mob type is not excluded, armor doesn't reveal the player, and the mob is
	 * not currently retaliating against them.
	 */
	public static boolean isHiddenFrom(Mob mob, @Nullable Entity target) {
		TrulyInvisibleConfig config = ConfigManager.get();
		if (config.mobDetectionMode() != MobDetectionMode.HIDDEN || !(target instanceof ServerPlayer player) || !player.isInvisible()) {
			return false;
		}
		return isHiddenModeTarget(player, config)
			&& !config.excludedMobs().contains(mob.getType())
			&& !Retaliation.isRetaliating(player, mob);
	}

	/**
	 * Returns whether HIDDEN-mode rules currently apply to the player, regardless of which mob is looking.
	 */
	static boolean isHiddenModeTarget(ServerPlayer player, TrulyInvisibleConfig config) {
		return config.mobDetectionMode() == MobDetectionMode.HIDDEN
			&& config.isHiddenPlayer(player)
			&& !(config.armorRevealsInHiddenMode() && player.getArmorCoverPercentage() > 0.0F);
	}
}
