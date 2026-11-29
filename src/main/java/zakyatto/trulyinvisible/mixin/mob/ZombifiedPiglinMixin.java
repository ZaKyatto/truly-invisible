package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.Retaliation;

/**
 * Zombified piglins periodically re-alert nearby ones while angry; the alert happens in the
 * {@code forEach} lambda of {@code alertOthers}.
 */
@Mixin(ZombifiedPiglin.class)
abstract class ZombifiedPiglinMixin {
	@WrapOperation(
		method = "lambda$alertOthers$3",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/zombie/ZombifiedPiglin;setTarget(Lnet/minecraft/world/entity/LivingEntity;)V")
	)
	private void trulyinvisible$grantAlerted(ZombifiedPiglin other, LivingEntity target, Operation<Void> original) {
		Retaliation.onAlerted((ZombifiedPiglin) (Object) this, other, target);
		original.call(other, target);
	}
}
