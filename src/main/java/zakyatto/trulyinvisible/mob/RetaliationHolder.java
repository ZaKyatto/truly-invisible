package zakyatto.trulyinvisible.mob;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import org.jspecify.annotations.Nullable;

/**
 * Implemented on {@code ServerPlayer} by mixin: per-player storage of the mobs currently allowed to
 * retaliate against that player, as mob entity ID to expiry server tick.
 */
public interface RetaliationHolder {
	/**
	 * Returns the retaliation map, or {@code null} if it was never created.
	 */
	@Nullable Int2LongOpenHashMap trulyinvisible$getRetaliations();

	/**
	 * Returns the retaliation map, creating it if necessary.
	 */
	Int2LongOpenHashMap trulyinvisible$getOrCreateRetaliations();
}
