package com.insider.ars_extended_glyphs.item;

import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.common.items.curios.AbstractManaCurio;
import com.insider.ars_extended_glyphs.registry.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Tablet of <school>. Ported from item/Tablet.java of the 1.20.1 branch (1.9): values unchanged. */
public class Tablet extends AbstractManaCurio {
    private final SpellSchool school;

    public Tablet(SpellSchool sch) {
        school = sch;
    }

    public SpellSchool getSchool() {
        return school;
    }

    @Override
    public int getManaRegenBonus(ItemStack i) {
        return 3;
    }

    @Override
    public int getMaxManaBoost(ItemStack i) {
        return 100;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = new ItemStack(this);
        stack.set(net.minecraft.core.component.DataComponents.RARITY, Registry.UNIQUE_RARITY);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.aeg.tablet"));
    }
}
