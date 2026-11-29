package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.Retaliation;

/**
 * Group retaliation of goal-based mobs (wolves, bees, zombified piglins, raiders, ...). Wrapping the
 * call site also covers subclasses that override {@code alertOther}.
 */
@Mixin(HurtByTargetGoal.class)
abstract class HurtByTargetGoalMixin extends TargetGoal {
	private HurtByTargetGoalMixin(Mob mob, boolean mustSee) {
		super(mob, mustSee);
	}

	@WrapOperation(
		method = "alertOthers",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/target/HurtByTargetGoal;alertOther(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/entity/LivingEntity;)V")
	)
	private void trulyinvisible$grantAlerted(HurtByTargetGoal goal, Mob other, LivingEntity target, Operation<Void> original) {
		Retaliation.onAlerted(this.mob, other, target);
		original.call(goal, other, target);
	}
}
