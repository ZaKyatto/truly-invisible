package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.MobDetection;

/**
 * The ender dragon overrides {@code canAttack} without calling {@code super}.
 */
@Mixin(EnderDragon.class)
abstract class EnderDragonMixin {
	@ModifyReturnValue(method = "canAttack", at = @At("RETURN"))
	private boolean trulyinvisible$hideInvisiblePlayers(boolean canAttack, LivingEntity target) {
		return canAttack && !MobDetection.isHiddenFrom((EnderDragon) (Object) this, target);
	}
}
