package net.petemc.samuraiarmorweapons.events;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;
import net.petemc.samuraiarmorweapons.items.Sai;

/**
 * Sai parry.
 *
 * While the sai is raised (right-click, {@link Sai#PARRY_WINDOW} ticks), the first melee hit
 * from the front is parried:
 *   - the hit is cancelled (no damage, no knockback),
 *   - the attacker is pushed back and gets Slowness II for 1.5 s,
 *   - the sai loses 1 durability and goes on a short cooldown.
 * Projectiles, explosions and other indirect damage are not parried.
 */
@Mod.EventBusSubscriber(modid = SamuraiArmorWeapons.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SaiCombatEvents {
    private static final double PUSH_BACK = 0.6D;
    private static final int STAGGER_TICKS = 30;

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity defender = event.getEntity();
        if (defender.level().isClientSide() || !defender.isUsingItem()) return;

        ItemStack sai = defender.getUseItem();
        if (!(sai.getItem() instanceof Sai saiItem)) return;

        // Only direct melee hits: the attacker is the entity that hit us
        DamageSource source = event.getSource();
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof LivingEntity attacker) || direct != source.getEntity()
                || source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION)) return;

        // Only from the front (same 180° arc as a shield)
        Vec3 toAttacker = attacker.position().subtract(defender.position()).multiply(1.0D, 0.0D, 1.0D);
        Vec3 look = defender.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
        if (toAttacker.lengthSqr() > 1.0E-6D && toAttacker.normalize().dot(look.normalize()) < 0.0D) return;

        event.setCanceled(true);

        attacker.knockback(PUSH_BACK, defender.getX() - attacker.getX(), defender.getZ() - attacker.getZ());
        attacker.hurtMarked = true; // send the push to player clients
        attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, STAGGER_TICKS, 1), defender);

        defender.level().playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.4F, 1.8F);

        sai.hurtAndBreak(1, defender, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
        defender.stopUsingItem();
        if (defender instanceof Player player) {
            player.getCooldowns().addCooldown(saiItem, Sai.COOLDOWN_AFTER_PARRY); // item, not stack: it may just have broken
        }
    }
}
