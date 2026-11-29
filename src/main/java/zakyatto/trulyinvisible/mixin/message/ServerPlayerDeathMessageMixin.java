package zakyatto.trulyinvisible.mixin.message;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zakyatto.trulyinvisible.message.IdentityHiding;

/**
 * The death message is computed once in {@code die}; the victim's death screen gets a version that
 * keeps their own name, and the three team-dependent broadcasts get the public version (or nothing).
 */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerDeathMessageMixin {
	@ModifyExpressionValue(
		method = "die",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatTracker;getDeathMessage()Lnet/minecraft/network/chat/Component;")
	)
	private Component trulyinvisible$prepareDeathMessage(Component original, @Share("broadcast") LocalRef<Component> broadcast) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		IdentityHiding.Prepared prepared = IdentityHiding.prepare(original, self.level().getServer(), self.getUUID(), "death");
		broadcast.set(prepared.forBroadcast());
		return prepared.forRequiredRecipient(self.getUUID());
	}

	@WrapOperation(
		method = "die",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V")
	)
	private void trulyinvisible$broadcastToAll(
		PlayerList playerList, Component message, boolean overlay, Operation<Void> original, @Share("broadcast") LocalRef<Component> broadcast
	) {
		Component publicMessage = broadcast.get();
		if (publicMessage != null) {
			original.call(playerList, publicMessage, overlay);
		}
	}

	@WrapOperation(
		method = "die",
		at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemToTeam(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;)V"),
			@At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemToAllExceptTeam(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;)V")
		}
	)
	private void trulyinvisible$broadcastByTeam(
		PlayerList playerList, Player player, Component message, Operation<Void> original, @Share("broadcast") LocalRef<Component> broadcast
	) {
		Component publicMessage = broadcast.get();
		if (publicMessage != null) {
			original.call(playerList, player, publicMessage);
		}
	}
}
