package net.petemc.samuraiarmorweapons.items;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SamuraiArmorWeapons.MOD_ID);

    public static final RegistryObject<Item> SAMURAI_HELMET = ITEMS.register("samurai_helmet", SamuraiArmor.Helmet::new);
    public static final RegistryObject<Item> SAMURAI_CHESTPLATE = ITEMS.register("samurai_chestplate", SamuraiArmor.Chestplate::new);
    public static final RegistryObject<Item> SAMURAI_LEGGINGS = ITEMS.register("samurai_leggings", SamuraiArmor.Leggings::new);
    public static final RegistryObject<Item> SAMURAI_BOOTS = ITEMS.register("samurai_boots", SamuraiArmor.Boots::new);

    public static final RegistryObject<Item> KATANA = ITEMS.register("katana", Katana::new);
    public static final RegistryObject<Item> SAI = ITEMS.register("sai", Sai::new);
    public static final RegistryObject<Item> NINJA_STAR = ITEMS.register("ninja_star", NinjaStar::new);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
