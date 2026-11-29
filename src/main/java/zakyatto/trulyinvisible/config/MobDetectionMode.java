package zakyatto.trulyinvisible.config;

/**
 * How mobs detect invisible players.
 */
public enum MobDetectionMode {
	/** Vanilla rules: reduced detection range, armor increases visibility. */
	VANILLA,
	/** Mobs cannot detect or target invisible players unless the player attacks them. */
	HIDDEN
}
