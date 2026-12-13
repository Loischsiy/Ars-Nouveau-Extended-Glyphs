package com.insider.ars_extended_glyphs.item;

import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.insider.ars_extended_glyphs.registry.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Bauble of <school>. Ported from item/TabletFragment.java of the 1.20.1 branch (1.9): values unchanged.
 * The original also implemented a capability provider that always returned null; that dead code is not ported.
 */
public class TabletFragment extends Item {
    private final SpellSchool school;

    public TabletFragment(SpellSchool sch) {
        super(new Properties().stacksTo(1));
        school = sch;
    }

    public SpellSchool getSchool() {
        return school;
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
        tooltip.add(Component.translatable("tooltip.aeg.tablet_f." + school.getId()));
    }
}
