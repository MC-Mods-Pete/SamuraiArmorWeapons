package net.petemc.samuraiarmorweapons.items;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Remembers whether a player's melee attack was fully charged (same approach as VikingArmorWeapons).
 *
 * Vanilla resets the attack cooldown before {@code hurtEnemy} runs, so the charge is captured at the
 * very start of the attack ({@link #captureAttack}, called from {@code AttackEntityEvent}) and read in
 * {@code hurtEnemy}, which only runs when the main hit actually did damage.
 */
public final class WeaponAbilities {
    private record AttackState(int tick, boolean fullyCharged) {
    }

    // Server thread only (captureAttack ignores the client side)
    private static final Map<Player, AttackState> ATTACKS = new WeakHashMap<>();

    private WeaponAbilities() {
    }

    /** Called before vanilla handles a player's melee attack. Same condition as Player.attack. */
    public static void captureAttack(Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        ATTACKS.put(player, new AttackState(player.tickCount, player.getAttackStrengthScale(0.5F) > 0.9F));
    }

    /** True if the attack this tick was fully charged. */
    public static boolean wasFullyCharged(Player player) {
        AttackState state = ATTACKS.get(player);
        return state != null && state.tick() == player.tickCount && state.fullyCharged();
    }
}
