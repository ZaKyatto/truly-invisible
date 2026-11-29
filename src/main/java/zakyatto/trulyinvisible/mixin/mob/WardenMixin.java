package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.warden.Warden;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.MobDetection;

/**
 * Wardens replace {@code canAttack} with their own {@code canTargetEntity}, used for targeting and anger.
 */
@Mixin(Warden.class)
abstract class WardenMixin {
	@ModifyReturnValue(method = "canTargetEntity", at = @At("RETURN"))
	private boolean trulyinvisible$hideInvisiblePlayers(boolean canTarget, Entity entity) {
		return canTarget && !MobDetection.isHiddenFrom((Warden) (Object) this, entity);
	}
}
