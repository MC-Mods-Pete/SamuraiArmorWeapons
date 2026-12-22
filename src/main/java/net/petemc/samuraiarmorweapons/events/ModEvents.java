package net.petemc.samuraiarmorweapons.events;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.petemc.samuraiarmorweapons.entity.ModEntities;

@EventBusSubscriber(bus = Bus.MOD, value = {Dist.CLIENT})
public class ModEvents {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Flat sprite facing the camera, like snowballs; fine for a small star
        event.registerEntityRenderer(ModEntities.NINJA_STAR.get(), ThrownItemRenderer::new);
    }
}
