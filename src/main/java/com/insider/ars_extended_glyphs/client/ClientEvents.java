package com.insider.ars_extended_glyphs.client;

import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import com.insider.ars_extended_glyphs.item.SpellEssenceData;
import com.insider.ars_extended_glyphs.registry.Registry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * Client only: the colour of the first layer of the Spell Recursor comes from the data component
 * (the original read the NBT key "color"). Ported from client/ClientEvents.java of the 1.20.1 original.
 */
@EventBusSubscriber(modid = ArsExtendedGlyphs.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void registerColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> {
            if (index == 0) {
                int color = SpellEssenceData.get(stack).color();
                return color == 0 ? 0xF587FF : color;
            }
            return -1;
        }, Registry.PASSIVE_CASTER.get());
    }
}
