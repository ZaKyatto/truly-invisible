package zakyatto.trulyinvisible.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.mob.Retaliation;

/**
 * Zombie reinforcements spawned when a zombie is hurt are told to attack the zombie's target.
 */
@Mixin(Zombie.class)
abstract class ZombieMixin {
	@WrapOperation(
		method = "hurtServer",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/zombie/Zombie;setTarget(Lnet/minecraft/world/entity/LivingEntity;)V")
	)
	private void trulyinvisible$grantReinforcement(Zombie reinforcement, LivingEntity target, Operation<Void> original) {
		Retaliation.onAlerted((Zombie) (Object) this, reinforcement, target);
		original.call(reinforcement, target);
	}
}
