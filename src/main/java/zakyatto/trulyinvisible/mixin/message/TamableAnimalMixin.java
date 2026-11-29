package zakyatto.trulyinvisible.mixin.message;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.message.IdentityHiding;

@Mixin(TamableAnimal.class)
abstract class TamableAnimalMixin {
	@WrapOperation(
		method = "die",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;sendSystemMessage(Lnet/minecraft/network/chat/Component;)V")
	)
	private void trulyinvisible$sendPetDeathMessage(ServerPlayer owner, Component message, Operation<Void> original) {
		TamableAnimal self = (TamableAnimal) (Object) this;
		Component filtered = IdentityHiding.prepare(message, owner.level().getServer(), self.getUUID(), "pet death")
			.forRecipient(owner.getUUID());
		if (filtered != null) {
			original.call(owner, filtered);
		}
	}
}
