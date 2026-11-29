package zakyatto.trulyinvisible.config;

import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Immutable snapshot of the mod configuration. A new instance replaces the old one on reload,
 * so readers never observe a half-updated config.
 *
 * @param hideParticles                        hide effect particles of invisible entities from other players
 * @param hideAllEffectParticlesWhileInvisible hide every effect's particles while invisible, not only invisibility's
 * @param selfSeesParticles                    whether an invisible player still sees their own particles
 * @param applyToMobs                          also hide particles of invisible non-player entities
 * @param messageMode                          how messages involving invisible players are broadcast
 * @param logHiddenMessages                    log the original text of every anonymized or hidden message
 * @param mobDetectionMode                     how mobs detect invisible players
 * @param retaliationForgetSeconds             seconds after the last attack until a retaliating mob forgets the player
 * @param armorRevealsInHiddenMode             whether wearing armor restores vanilla detection in HIDDEN mode
 * @param excludedMobs                         mob types that always use vanilla detection
 * @param disabledDimensions                   dimensions in which every feature behaves like vanilla
 */
public record TrulyInvisibleConfig(
	boolean hideParticles,
	boolean hideAllEffectParticlesWhileInvisible,
	boolean selfSeesParticles,
	boolean applyToMobs,
	MessageMode messageMode,
	boolean logHiddenMessages,
	MobDetectionMode mobDetectionMode,
	int retaliationForgetSeconds,
	boolean armorRevealsInHiddenMode,
	Set<EntityType<?>> excludedMobs,
	Set<Identifier> disabledDimensions
) {
	public TrulyInvisibleConfig {
		excludedMobs = Set.copyOf(excludedMobs);
		disabledDimensions = Set.copyOf(disabledDimensions);
	}

	/**
	 * Returns whether the mod's features are active in the given level's dimension.
	 */
	public boolean isEnabledIn(Level level) {
		return this.disabledDimensions.isEmpty() || !this.disabledDimensions.contains(level.dimension().identifier());
	}

	/**
	 * Returns whether the player counts as invisible for this mod: has the invisible flag, is not a
	 * spectator (spectators are flagged invisible by vanilla), and is in an enabled dimension.
	 */
	public boolean isHiddenPlayer(Player player) {
		return player.isInvisible() && !player.isSpectator() && this.isEnabledIn(player.level());
	}

	public int retaliationForgetTicks() {
		return this.retaliationForgetSeconds * 20;
	}
}
