package com.insider.ars_extended_glyphs.item;

import com.hollingsworth.arsnouveau.common.items.curios.AbstractManaCurio;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Refined Magestone. Ported from item/RefinedMagestone.java of the 1.20.1 branch (1.9): values unchanged. */
public class RefinedMagestone extends AbstractManaCurio {
    @Override
    public int getMaxManaBoost(ItemStack i) {
        return 5 * i.getCount();
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 16;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.refined_magestone"));
        tooltip.add(Component.translatable("tooltip2.refined_magestone"));
    }
}
