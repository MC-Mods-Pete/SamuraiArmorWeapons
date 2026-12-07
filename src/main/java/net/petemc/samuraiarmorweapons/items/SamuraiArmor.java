package net.petemc.samuraiarmorweapons.items;

import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;
import net.petemc.samuraiarmorweapons.armor.ModArmorMaterials;
import net.petemc.samuraiarmorweapons.client.model.SamuraiArmorModels;
import org.jetbrains.annotations.NotNull;

public abstract class SamuraiArmor extends ArmorItem {
    private static final String ARMOR_TEXTURE = SamuraiArmorWeapons.MOD_ID + ":textures/entities/samurai_armor.png";

    public SamuraiArmor(EquipmentSlot slot, Properties properties) {
        super(ModArmorMaterials.SAMURAI, slot, properties);
    }

    // Only called on the client (Forge skips it on dedicated servers), so the client classes
    // referenced in here are never loaded server-side.
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
                return SamuraiArmorModels.get(slot, living, defaultModel);
            }
        });
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return ARMOR_TEXTURE;
    }

    public static class Helmet extends SamuraiArmor {
        public Helmet() {
            super(EquipmentSlot.HEAD, new Item.Properties().tab(SamuraiArmorWeapons.TAB));
        }
    }

    public static class Chestplate extends SamuraiArmor {
        public Chestplate() {
            super(EquipmentSlot.CHEST, new Item.Properties().tab(SamuraiArmorWeapons.TAB));
        }
    }

    public static class Leggings extends SamuraiArmor {
        public Leggings() {
            super(EquipmentSlot.LEGS, new Item.Properties().tab(SamuraiArmorWeapons.TAB));
        }
    }

    public static class Boots extends SamuraiArmor {
        public Boots() {
            super(EquipmentSlot.FEET, new Item.Properties().tab(SamuraiArmorWeapons.TAB));
        }
    }
}
