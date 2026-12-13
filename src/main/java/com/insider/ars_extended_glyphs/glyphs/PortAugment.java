package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.insider.ars_extended_glyphs.PortConfig;
import net.minecraft.resources.ResourceLocation;

/**
 * Base class of the augment ported from 1.9 (Extreme). Pins the 1.9 cost and tier while egPortStrictBalance is on.
 */
public abstract class PortAugment extends AbstractAugment {

    public PortAugment(ResourceLocation tag, String description) {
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
}
