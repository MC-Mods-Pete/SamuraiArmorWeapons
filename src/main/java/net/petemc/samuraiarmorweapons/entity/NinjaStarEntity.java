package net.petemc.samuraiarmorweapons.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.petemc.samuraiarmorweapons.items.ModItems;
import org.jetbrains.annotations.NotNull;

/**
 * Thrown ninja star. Flies like an arrow (damage = velocity × base damage), slows the target briefly.
 * A star that hits a target is used up; one that misses sticks in the ground and can be picked up again.
 */
public class NinjaStarEntity extends AbstractArrow implements ItemSupplier {
    public static final int SLOWNESS_TICKS = 40;

    public NinjaStarEntity(PlayMessages.SpawnEntity packet, Level level) {
        super(ModEntities.NINJA_STAR.get(), level);
    }

    public NinjaStarEntity(EntityType<? extends NinjaStarEntity> type, Level level) {
        super(type, level);
    }

    public NinjaStarEntity(EntityType<? extends NinjaStarEntity> type, LivingEntity shooter, Level level) {
        super(type, shooter, level);
    }

    @Override
    public @NotNull Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(ModItems.NINJA_STAR.get());
    }

    /** Item shown by the renderer (ThrownItemRenderer). */
    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(ModItems.NINJA_STAR.get());
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        // AbstractArrow counts every hit as a stuck arrow and renders vanilla arrows in the target's body
        int arrows = result.getEntity() instanceof LivingEntity living ? living.getArrowCount() : -1;
        super.onHitEntity(result);
        if (arrows >= 0 && !this.level.isClientSide()) {
            ((LivingEntity) result.getEntity()).setArrowCount(arrows);
        }
    }

    @Override
    protected void doPostHurtEffects(@NotNull LivingEntity target) {
        super.doPostHurtEffects(target);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOWNESS_TICKS, 0), this.getEffectSource());
    }
}
