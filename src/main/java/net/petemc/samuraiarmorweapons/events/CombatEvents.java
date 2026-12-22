package net.petemc.samuraiarmorweapons.events;

import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.petemc.samuraiarmorweapons.SamuraiArmorWeapons;
import net.petemc.samuraiarmorweapons.items.WeaponAbilities;

/** Game-bus events shared by the weapons. */
@Mod.EventBusSubscriber(modid = SamuraiArmorWeapons.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CombatEvents {
    // Fired at the start of Player.attack, before the attack cooldown is reset
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        WeaponAbilities.captureAttack(event.getEntity());
    }
}
