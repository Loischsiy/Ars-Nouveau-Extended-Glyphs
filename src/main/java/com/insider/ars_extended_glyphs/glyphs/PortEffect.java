package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.insider.ars_extended_glyphs.PortConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Map;

/**
 * Base class of the effects ported from 1.9.
 *
 * The effects themselves are the original classes with the 1.9 values. What this base class adds:
 * the strict-balance switch of the port (egPortStrictBalance) and the augment descriptions that
 * Ars Nouveau 5.x needs for the spell book.
 */
public abstract class PortEffect extends AbstractEffect {

    public PortEffect(ResourceLocation tag, String description) {
        super(tag, description);
    }

    /**
     * Mana cost. With egPortStrictBalance=true (default) it is always the 1.9 cost from getDefaultManaCost();
     * lowering "general.cost" in the glyph config has no effect. With strict balance off the glyph config applies.
     */
    @Override
    public int getCastingCost() {
        return PortConfig.strictBalance() ? getDefaultManaCost() : super.getCastingCost();
    }

    /** Tier. With egPortStrictBalance=true it is always the 1.9 tier from defaultTier(). */
    @Override
    public SpellTier getConfigTier() {
        return PortConfig.strictBalance() ? defaultTier() : super.getConfigTier();
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        AugmentDescriptions.addAll(this, getCompatibleAugments(), map);
    }

    /** Value of an integer config entry (addGenericInt): the 1.9 value while strict balance is on. */
    protected static int baseValue(ModConfigSpec.IntValue config, int original) {
        return useOriginal(config) ? original : config.get();
    }

    /** Value of a double config entry (addGenericDouble, addAmpConfig): the 1.9 value while strict balance is on. */
    protected static double baseValue(ModConfigSpec.DoubleValue config, double original) {
        return useOriginal(config) ? original : config.get();
    }

    private static boolean useOriginal(ModConfigSpec.ConfigValue<?> config) {
        // Before the server config of the world is loaded the entry has no value, so the 1.9 value is used as well.
        return PortConfig.strictBalance() || config == null;
    }
}
