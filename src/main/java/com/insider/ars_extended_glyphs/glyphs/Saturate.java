package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAmplify;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.common.ModConfigSpec;

import javax.annotation.Nonnull;
import java.util.Set;

/**
 * Saturate. Ported from glyphs/Saturate.java of the 1.20.1 branch (1.9): values and logic unchanged.
 */
public class Saturate extends PortEffect {

    public static Saturate INSTANCE = new Saturate(ArsExtendedGlyphs.prefix("glyph_saturate"), "Saturate");

    public Saturate(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 150;
    }

    @Override
    public void onResolveEntity(EntityHitResult rayTraceResult, Level world, @Nonnull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        super.onResolveEntity(rayTraceResult, world, shooter, spellStats, spellContext, resolver);

        if (rayTraceResult.getEntity() instanceof LivingEntity entity) {
            if (entity.isRemoved() || entity.getHealth() <= 0)
                return;

            float healVal = (float) (baseValue(GENERIC_DOUBLE, 3.0) + baseValue(AMP_VALUE, 3.0) * spellStats.getAmpMultiplier());
            if (entity instanceof Player player) {
                var foodData = player.getFoodData();

                int maxSat = 10;
                float curr = foodData.getSaturationLevel();
                float toSet = curr + healVal;
                if (toSet > maxSat) {
                    toSet = Math.max(curr, maxSat);
                }
                foodData.setSaturation(toSet);

                world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 1.0f, 1.0f);
            }
        }
    }

    @Nonnull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentAmplify.INSTANCE);
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.TWO;
    }

    @Nonnull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.ABJURATION);
    }

    @Override
    public void buildConfig(ModConfigSpec.Builder builder) {
        super.buildConfig(builder);
        addGenericDouble(builder, 3.0, "Base saturate amount", "base_saturate");
        addAmpConfig(builder, 3.0);
    }
}
