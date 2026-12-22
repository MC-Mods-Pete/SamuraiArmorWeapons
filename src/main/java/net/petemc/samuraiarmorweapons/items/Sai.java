package net.petemc.samuraiarmorweapons.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Sai: short, fast parrying weapon.
 *
 * Stats:
 *   Attack Damage : 5.0 (= 1 base + 3 tier bonus + 1 modifier)
 *   Attack Speed  : 2.0 (modifier = 2.0 - 4.0 = -2.0)
 *   Durability    : 300
 *   Sweep Attack  : disabled (short blade)
 *
 * Mechanic (parry, handled in SaiCombatEvents): right-click raises the sai for {@link #PARRY_WINDOW}
 * ticks. A melee hit from the front in that window is fully parried: no damage, the attacker is
 * pushed back and slowed. Afterwards the sai has a short cooldown, longer after a missed parry.
 */
public class Sai extends SwordItem {
    public static final int PARRY_WINDOW = 10;        // 0.5 s
    public static final int COOLDOWN_AFTER_PARRY = 10;
    public static final int COOLDOWN_AFTER_MISS = 30;

    public Sai() {
        super(new Tier() {
            @Override public int getUses()                { return 300; }
            @Override public float getSpeed()             { return 4.0F; }
            @Override public float getAttackDamageBonus() { return 3.0F; } // 1 + 3 + 1 = 5.0 total
            @Override public int getLevel()               { return 2; }
            @Override public int getEnchantmentValue()    { return 20; }
            @Override public @NotNull Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
        },
        1,      // attackDamageModifier → total = 1 + 3 + 1 = 5.0 damage
        -2.0F,  // attackSpeedModifier  → final = 4.0 - 2.0 = 2.0
        new Item.Properties().tab(SamuraiArmorWeapons.TAB).stacksTo(1));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return PARRY_WINDOW;
    }

    /** Window ran out without a parry. */
    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, COOLDOWN_AFTER_MISS);
        }
        return stack;
    }

    /** Released before the window ran out. */
    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, COOLDOWN_AFTER_MISS);
        }
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) {
        if (action == ToolActions.SWORD_SWEEP) return false;
        return super.canPerformAction(stack, action);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isRepairable(@NotNull ItemStack stack) { return false; }
}
