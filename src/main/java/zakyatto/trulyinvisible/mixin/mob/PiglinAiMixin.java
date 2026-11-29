package zakyatto.trulyinvisible.mixin.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zakyatto.trulyinvisible.mob.Retaliation;

/**
 * Piglin group anger: only called from {@code broadcastAngerTarget}, once per alerted piglin.
 */
@Mixin(PiglinAi.class)
abstract class PiglinAiMixin {
	@Inject(method = "setAngerTargetIfCloserThanCurrent", at = @At("HEAD"))
	private static void trulyinvisible$grantAlerted(ServerLevel level, AbstractPiglin body, LivingEntity newTarget, CallbackInfo ci) {
		Retaliation.onAlerted(null, body, newTarget);
	}
}
