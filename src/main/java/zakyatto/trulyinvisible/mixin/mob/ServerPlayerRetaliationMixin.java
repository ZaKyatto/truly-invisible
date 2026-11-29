package zakyatto.trulyinvisible.mixin.mob;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zakyatto.trulyinvisible.mob.RetaliationHolder;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerRetaliationMixin implements RetaliationHolder {
	@Unique
	private @Nullable Int2LongOpenHashMap trulyinvisible$retaliations;

	@Override
	public @Nullable Int2LongOpenHashMap trulyinvisible$getRetaliations() {
		return this.trulyinvisible$retaliations;
	}

	@Override
	public Int2LongOpenHashMap trulyinvisible$getOrCreateRetaliations() {
		if (this.trulyinvisible$retaliations == null) {
			this.trulyinvisible$retaliations = new Int2LongOpenHashMap(4);
		}
		return this.trulyinvisible$retaliations;
	}
}
