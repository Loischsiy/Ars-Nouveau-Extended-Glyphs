package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.resources.ResourceLocation;

/**
 * Extreme. Ported from glyphs/AugmentExtreme.java of the 1.20.1 branch (1.9): values and logic unchanged.
 * It has no logic of its own; Transmute and Summon Hostile read its presence through SpellStats.getBuffCount().
 */
public class AugmentExtreme extends PortAugment {

    public static AugmentExtreme INSTANCE = new AugmentExtreme(ArsExtendedGlyphs.prefix("glyph_extreme"), "Extreme");

    public AugmentExtreme(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 100;
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.THREE;
    }
}
