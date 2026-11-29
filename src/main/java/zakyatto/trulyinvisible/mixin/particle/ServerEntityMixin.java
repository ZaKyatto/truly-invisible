package zakyatto.trulyinvisible.mixin.particle;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import zakyatto.trulyinvisible.config.ConfigManager;
import zakyatto.trulyinvisible.config.TrulyInvisibleConfig;
import zakyatto.trulyinvisible.particle.EffectParticleFilter;

@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {
	@Shadow
	@Final
	private Entity entity;

	@WrapOperation(
		method = "sendDirtyEntityData",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerEntity$Synchronizer;sendToTrackingPlayersAndSelf(Lnet/minecraft/network/protocol/Packet;)V",
			ordinal = 0
		)
	)
	private void trulyinvisible$filterDirtyParticles(
		ServerEntity.Synchronizer synchronizer, Packet<? super ClientGamePacketListener> packet, Operation<Void> original
	) {
		TrulyInvisibleConfig config = ConfigManager.get();
		ClientboundSetEntityDataPacket filtered = packet instanceof ClientboundSetEntityDataPacket dataPacket
			? EffectParticleFilter.filterPacket(this.entity, dataPacket, config)
			: null;

		if (filtered == null) {
			original.call(synchronizer, packet);
		} else if (this.entity instanceof ServerPlayer self) {
			synchronizer.sendToTrackingPlayers(filtered);
			self.connection.send(config.selfSeesParticles() ? packet : filtered);
		} else {
			original.call(synchronizer, filtered);
		}
	}

	@ModifyArg(
		method = "sendPairingData",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ClientboundSetEntityDataPacket;<init>(ILjava/util/List;)V"
		),
		index = 1
	)
	private List<SynchedEntityData.DataValue<?>> trulyinvisible$filterPairingParticles(
		List<SynchedEntityData.DataValue<?>> values, @Local(argsOnly = true) ServerPlayer viewer
	) {
		TrulyInvisibleConfig config = ConfigManager.get();
		if (viewer == this.entity && config.selfSeesParticles() || !EffectParticleFilter.shouldFilter(this.entity, config)) {
			return values;
		}
		List<SynchedEntityData.DataValue<?>> filtered = EffectParticleFilter.filterValues((LivingEntity) this.entity, values, config);
		return filtered != null ? filtered : values;
	}
}
