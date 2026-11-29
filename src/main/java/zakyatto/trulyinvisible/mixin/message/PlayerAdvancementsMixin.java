package zakyatto.trulyinvisible.mixin.message;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.message.IdentityHiding;

@Mixin(PlayerAdvancements.class)
abstract class PlayerAdvancementsMixin {
	@Shadow
	private ServerPlayer player;

	// The announcement is broadcast inside the DisplayInfo lambda of award().
	@WrapOperation(
		method = "lambda$award$0",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V")
	)
	private void trulyinvisible$broadcastAnnouncement(PlayerList playerList, Component message, boolean overlay, Operation<Void> original) {
		Component filtered = IdentityHiding.prepare(message, this.player.level().getServer(), this.player.getUUID(), "advancement")
			.forBroadcast();
		if (filtered != null) {
			original.call(playerList, filtered, overlay);
		}
	}
}
