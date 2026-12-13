package com.insider.ars_extended_glyphs.item;

import com.insider.ars_extended_glyphs.registry.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Dull Bauble. Ported from item/UselessTabletFragment.java of the 1.20.1 branch (1.9): values unchanged. */
public class UselessTabletFragment extends Item {
    public UselessTabletFragment() {
        super(new Properties().stacksTo(64));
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
        tooltip.add(Component.translatable("tooltip.aeg.blank_tablet_f"));
    }
}
