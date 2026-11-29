package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.MobDetection;

/**
 * Non-combat detection (mobs looking at players, brain "visible player" sensors). Only checks where
 * vanilla applies its invisibility range reduction are affected; combat checks already go through
 * {@code canAttack}, and range-less checks such as food temptation stay vanilla.
 */
@Mixin(TargetingConditions.class)
abstract class TargetingConditionsMixin {
	@Shadow
	@Final
	private boolean isCombat;

	@Shadow
	private double range;

	@Shadow
	private boolean testInvisible;

	@ModifyReturnValue(method = "test", at = @At("RETURN"))
	private boolean trulyinvisible$hideInvisiblePlayers(boolean matches, ServerLevel level, @Nullable LivingEntity targeter, LivingEntity target) {
		return matches
			&& !(!this.isCombat && this.testInvisible && this.range > 0.0 && targeter instanceof Mob mob && MobDetection.isHiddenFrom(mob, target));
	}
}
