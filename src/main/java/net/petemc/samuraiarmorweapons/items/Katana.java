package net.petemc.samuraiarmorweapons.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;
import net.petemc.samuraiarmorweapons.effect.ModEffects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Katana: fast, sharp sword.
 *
 * Stats:
 *   Attack Damage : 7.0 (= 1 base + 5 tier bonus + 1 modifier)
 *   Attack Speed  : 1.8 (modifier = 1.8 - 4.0 = -2.2)
 *   Durability    : 400
 *
 * Mechanic: fully charged hits make the target bleed (Bleeding, 1 damage per second
 * for 3 seconds, ignores armor, refreshes instead of stacking).
 * Targets in the entity tag {@link #NO_BLEEDING} (skeletons, golems, armor stands) do not bleed.
 */
public class Katana extends SwordItem {
    /** 70 ticks: the effect ticks at 60, 40 and 20 (first tick after the hit's invulnerability frames). */
    public static final int BLEEDING_DURATION = 70;

    /** Entities without blood: data/samuraiarmorweapons/tags/entity_types/no_bleeding.json */
    @SuppressWarnings("removal") // new ResourceLocation(...) keeps older Forge builds supported
    public static final TagKey<EntityType<?>> NO_BLEEDING =
            TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(SamuraiArmorWeapons.MOD_ID, "no_bleeding"));

    public Katana() {
        super(new Tier() {
            @Override public int getUses()                { return 400; }
            @Override public float getSpeed()             { return 4.0F; }
            @Override public float getAttackDamageBonus() { return 5.0F; } // 1 + 5 + 1 = 7.0 total
            @Override public int getLevel()               { return 2; }
            @Override public int getEnchantmentValue()    { return 25; }
            @Override public @NotNull Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
        },
        1,      // attackDamageModifier → total = 1 + 5 + 1 = 7.0 damage
        -2.2F,  // attackSpeedModifier  → final = 4.0 - 2.2 = 1.8
        new Item.Properties().tab(SamuraiArmorWeapons.TAB).stacksTo(1));
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (!attacker.level.isClientSide() && attacker instanceof Player player
                && WeaponAbilities.wasFullyCharged(player) && !target.getType().is(NO_BLEEDING) && target.isAlive()) {
            target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), BLEEDING_DURATION, 0), player);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isRepairable(@NotNull ItemStack stack) { return false; }
}
