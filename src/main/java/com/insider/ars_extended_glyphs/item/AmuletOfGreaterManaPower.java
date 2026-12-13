package com.insider.ars_extended_glyphs.item;

import com.hollingsworth.arsnouveau.api.mana.IManaDiscountEquipment;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.common.items.curios.AbstractManaCurio;
import com.insider.ars_extended_glyphs.PortConfig;
import com.insider.ars_extended_glyphs.PortLog;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * Amulet of Greater Mana Power (anonymous AbstractManaCurio of the 1.20.1 original):
 * +20 mana regeneration per tick, +150 max mana, a discount of 20 mana.
 * Ars Nouveau 5.x reads discounts through IManaDiscountEquipment, so the port implements it explicitly.
 */
public class AmuletOfGreaterManaPower extends AbstractManaCurio implements IManaDiscountEquipment {

    @Override
    public int getManaRegenBonus(ItemStack i) {
        return 20;
    }

    @Override
    public int getMaxManaBoost(ItemStack i) {
        return 150;
    }

    @Override
    public int getManaDiscount(ItemStack i, Spell spell) {
        return 20;
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
        if (PortConfig.debugLogging()) {
            PortLog.ringEquip(newStack, getManaDiscount(newStack));
        }
    }
}
