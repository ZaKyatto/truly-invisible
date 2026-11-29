package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.MobDetection;

/**
 * {@code Mob#canAttack} is consulted by target acquisition ({@code TargetingConditions}), by
 * {@code getTarget()/setTarget()} and by brain target validation, so gating it covers every mob
 * whose override calls {@code super}.
 */
@Mixin(Mob.class)
abstract class MobMixin {
	@ModifyReturnValue(method = "canAttack", at = @At("RETURN"))
	private boolean trulyinvisible$hideInvisiblePlayers(boolean canAttack, LivingEntity target) {
		return canAttack && !MobDetection.isHiddenFrom((Mob) (Object) this, target);
	}
}
