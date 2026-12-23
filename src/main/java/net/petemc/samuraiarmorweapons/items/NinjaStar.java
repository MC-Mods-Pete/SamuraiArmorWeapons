package net.petemc.samuraiarmorweapons.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;
import net.petemc.samuraiarmorweapons.entity.ModEntities;
import net.petemc.samuraiarmorweapons.entity.NinjaStarEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ninja Star: stackable throwing weapon. Right-click throws one star instantly.
 *
 *   Damage   : ceil(speed × 1.8 base) = 5 (arrow formula, rounded up; speed starts at 2.5 → 4.5 → 5,
 *              stays 5 up to about 25 blocks, then 4. Not 2.0: 2.5 × 2.0 is exactly 5.0, and the
 *              throw inaccuracy or running forward would round it up to 6.)
 *   Effect   : Slowness I for 2 s
 *   Cooldown : 10 ticks (also the target's invulnerability time, faster throws would be wasted)
 *   Stack    : 16
 */
public class NinjaStar extends Item {
    public static final float VELOCITY = 2.5F;
    public static final double BASE_DAMAGE = 1.8D;
    public static final int COOLDOWN = 10;

    public NinjaStar() {
        super(new Item.Properties().tab(SamuraiArmorWeapons.TAB).stacksTo(16));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.5F, 1.6F + level.getRandom().nextFloat() * 0.3F);

        if (!level.isClientSide()) {
            NinjaStarEntity star = new NinjaStarEntity(ModEntities.NINJA_STAR.get(), player, level);
            star.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, VELOCITY, 1.0F);
            star.setBaseDamage(BASE_DAMAGE);
            star.pickup = player.getAbilities().instabuild ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
            level.addFreshEntity(star);
        }

        player.getCooldowns().addCooldown(this, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
