package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractCastMethod;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.insider.ars_extended_glyphs.PortConfig;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Base class of the cast form ported from 1.9 ("Closest Player"). Pins the 1.9 cost and tier while
 * egPortStrictBalance is on and registers the augment descriptions for the spell book.
 */
public abstract class PortCastMethod extends AbstractCastMethod {

    public PortCastMethod(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getCastingCost() {
        return PortConfig.strictBalance() ? getDefaultManaCost() : super.getCastingCost();
    }

    @Override
    public SpellTier getConfigTier() {
        return PortConfig.strictBalance() ? defaultTier() : super.getConfigTier();
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        AugmentDescriptions.addAll(this, getCompatibleAugments(), map);
    }
}
