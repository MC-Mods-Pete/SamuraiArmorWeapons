package net.petemc.samuraiarmorweapons.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;

/**
 * Bleeding (applied by fully charged Katana hits).
 *
 * Deals {@link #DAMAGE_PER_TICK} damage once per second, ignoring armor (like Wither or Poison).
 * Does not stack: a new hit only refreshes the duration.
 */
public class BleedingEffect extends MobEffect {
    /**
     * data/samuraiarmorweapons/damage_type/bleeding.json, ignores armor via the tag minecraft:bypasses_armor.
     * Death message key: death.attack.samuraiarmorweapons.bleeding
     */
    public static final ResourceKey<DamageType> BLEEDING_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(SamuraiArmorWeapons.MOD_ID, "bleeding"));
    public static final float DAMAGE_PER_TICK = 1.0F;
    public static final int INTERVAL = 20;

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x8A0303);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.hurt(new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(BLEEDING_DAMAGE)), DAMAGE_PER_TICK);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % INTERVAL == 0;
    }
}
