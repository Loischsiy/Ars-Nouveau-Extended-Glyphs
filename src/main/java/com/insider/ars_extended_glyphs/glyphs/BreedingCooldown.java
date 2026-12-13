package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.common.ModConfigSpec;

import javax.annotation.Nonnull;
import java.util.Set;

/**
 * Fertility. Ported from glyphs/BreedingCooldown.java of the 1.20.1 branch (1.9): values and logic unchanged.
 * Registry id stays "glyph_fertility", display name stays "Fertility".
 */
public class BreedingCooldown extends PortEffect {

    public static BreedingCooldown INSTANCE = new BreedingCooldown(ArsExtendedGlyphs.prefix("glyph_fertility"), "Fertility");

    public BreedingCooldown(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 300;
    }

    @Override
    public void onResolveEntity(EntityHitResult rayTraceResult, Level world, @Nonnull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        super.onResolveEntity(rayTraceResult, world, shooter, spellStats, spellContext, resolver);

        if (rayTraceResult.getEntity() instanceof Animal entity) {
            if (entity.isRemoved() || entity.getHealth() <= 0)
                return;

            if (entity.isBaby()) {
                entity.setAge((int) (entity.getAge() / 1.25));
            } else {
                entity.setAge(0);
            }

            world.playSound(null, entity.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 1.0f, 1.0f);
        }
    }

    @Nonnull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf();
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.THREE;
    }

    @Nonnull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.ELEMENTAL_EARTH);
    }

    @Override
    public void buildConfig(ModConfigSpec.Builder builder) {
        super.buildConfig(builder);
    }
}
