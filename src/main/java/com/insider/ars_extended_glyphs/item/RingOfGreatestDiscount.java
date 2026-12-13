package com.insider.ars_extended_glyphs.item;

import com.hollingsworth.arsnouveau.common.items.curios.DiscountRing;
import com.insider.ars_extended_glyphs.PortConfig;
import com.insider.ars_extended_glyphs.PortLog;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Ring of Greatest Discount: a 50 mana discount on every spell (anonymous DiscountRing of the 1.20.1 original).
 * Ring of Lesser / Greater Discount are Ars Nouveau items and are not registered by the port.
 */
public class RingOfGreatestDiscount extends DiscountRing implements ICurioItem {

    @Override
    public int getManaDiscount() {
        return 50;
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
        if (PortConfig.debugLogging()) {
            PortLog.ringEquip(newStack, getManaDiscount());
        }
    }
}
