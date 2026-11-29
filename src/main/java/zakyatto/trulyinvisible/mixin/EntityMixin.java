package zakyatto.trulyinvisible.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zakyatto.trulyinvisible.InvisibilityTransitions;

@Mixin(Entity.class)
abstract class EntityMixin {
	@Inject(method = "setInvisible", at = @At("HEAD"))
	private void trulyinvisible$onInvisibilityChange(boolean invisible, CallbackInfo ci) {
		Entity self = (Entity) (Object) this;
		if (self.isInvisible() != invisible) {
			InvisibilityTransitions.onChanged(self, invisible);
		}
	}
}
