package zakyatto.trulyinvisible.mixin.mob;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zakyatto.trulyinvisible.mob.Retaliation;

/**
 * Hoglin group attack: only called from {@code broadcastAttackTarget}, once per alerted hoglin.
 */
@Mixin(HoglinAi.class)
abstract class HoglinAiMixin {
	@Inject(method = "setAttackTargetIfCloserThanCurrent", at = @At("HEAD"))
	private static void trulyinvisible$grantAlerted(Hoglin body, LivingEntity newTarget, CallbackInfo ci) {
		Retaliation.onAlerted(null, body, newTarget);
	}
}
