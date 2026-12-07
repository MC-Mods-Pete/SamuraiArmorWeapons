package net.petemc.samuraiarmorweapons.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Client-only cache of the Samurai armor models (one HumanoidModel per armor slot), like VikingArmorModels.
 * <p>
 * Sharing one instance is safe: Forge copies the current pose and part visibility onto the returned model right
 * before rendering it (ForgeHooksClient.copyModelProperties), just like vanilla shares its armor models.
 * That copy also overwrites the pivot of each part with the vanilla one (head/body 0, arms +-5, legs +-1.9),
 * so the root parts of Modelsamurai_armor use exactly these pivots.
 * <p>
 * Only referenced from client code paths (IClientItemExtensions), never loaded on a dedicated server.
 */
public final class SamuraiArmorModels {
    private static final String[] HUMANOID_PARTS = {"head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"};
    private static final Map<EquipmentSlot, HumanoidModel<LivingEntity>> CACHE = new EnumMap<>(EquipmentSlot.class);

    private SamuraiArmorModels() {
    }

    public static HumanoidModel<LivingEntity> get(EquipmentSlot slot, LivingEntity living, HumanoidModel<?> defaultModel) {
        HumanoidModel<LivingEntity> model = CACHE.computeIfAbsent(slot, SamuraiArmorModels::create);
        model.crouching = living.isShiftKeyDown();
        model.riding = defaultModel.riding;
        model.young = living.isBaby();
        return model;
    }

    private static HumanoidModel<LivingEntity> create(EquipmentSlot slot) {
        // Every slot bakes its own copy, so no ModelPart is ever shared between two models
        Modelsamurai_armor<LivingEntity> samurai = new Modelsamurai_armor<>(
                Minecraft.getInstance().getEntityModels().bakeLayer(Modelsamurai_armor.LAYER_LOCATION));

        Map<String, ModelPart> parts = new HashMap<>();
        switch (slot) {
            case HEAD -> parts.put("head", samurai.helmet);
            case CHEST -> {
                parts.put("body", samurai.chestplate);
                parts.put("left_arm", samurai.left_arm);
                parts.put("right_arm", samurai.right_arm);
            }
            case LEGS -> {
                // Hip plates: leggins hangs on the right leg (-x), leggins2 on the left leg (+x)
                parts.put("right_leg", samurai.leggins);
                parts.put("left_leg", samurai.leggins2);
            }
            case FEET -> {
                parts.put("right_leg", samurai.right_leg);
                parts.put("left_leg", samurai.left_leg);
            }
            default -> {
            }
        }
        // HumanoidModel requires all humanoid parts to exist; unused ones stay empty
        for (String name : HUMANOID_PARTS) {
            parts.putIfAbsent(name, new ModelPart(Collections.emptyList(), Collections.emptyMap()));
        }
        return new HumanoidModel<>(new ModelPart(Collections.emptyList(), parts));
    }
}
