package net.petemc.samuraiarmorweapons.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SamuraiArmorWeapons.MOD_ID);

    public static final RegistryObject<EntityType<NinjaStarEntity>> NINJA_STAR = ENTITIES.register("ninja_star",
            () -> EntityType.Builder.<NinjaStarEntity>of(NinjaStarEntity::new, MobCategory.MISC)
                    .setCustomClientFactory(NinjaStarEntity::new)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(20)   // same as vanilla arrows
                    .build("ninja_star"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
