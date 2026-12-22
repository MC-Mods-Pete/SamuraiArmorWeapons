package net.petemc.samuraiarmorweapons.effect;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Bleeding (applied by fully charged Katana hits).
 *
 * Deals {@link #DAMAGE_PER_TICK} damage once per second, ignoring armor (like Wither or Poison).
 * Does not stack: a new hit only refreshes the duration.
 */
public class BleedingEffect extends MobEffect {
    /** Death message key: death.attack.samuraiarmorweapons.bleeding */
    public static final DamageSource BLEEDING_DAMAGE = new DamageSource("samuraiarmorweapons.bleeding").bypassArmor();
    public static final float DAMAGE_PER_TICK = 1.0F;
    public static final int INTERVAL = 20;

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x8A0303);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.hurt(BLEEDING_DAMAGE, DAMAGE_PER_TICK);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % INTERVAL == 0;
    }
}
