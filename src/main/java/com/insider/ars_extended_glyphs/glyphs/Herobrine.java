package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAmplify;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Set;

/**
 * Herobrine. Ported from glyphs/Herobrine.java of the 1.20.1 branch (1.9): values and logic unchanged.
 * As in the original, the config key "herobrine_glyph" is defined but never read, so the glyph always kicks the caster.
 */
public class Herobrine extends PortEffect {

    public static Herobrine INSTANCE = new Herobrine(ArsExtendedGlyphs.prefix("glyph_herobrine"), "Herobrine");
    private boolean doStuff = true;

    public Herobrine(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 250;
    }

    @Override
    public void onResolve(HitResult rayTraceResult, Level world, @NotNull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        super.onResolve(rayTraceResult, world, shooter, spellStats, spellContext, resolver);
        if (!world.isClientSide() && doStuff && (shooter instanceof ServerPlayer ent)) {
            if (ent.isRemoved() || ent.getHealth() <= 0)
                return;

            // hello!! please note that this is SPECIFICALLY targeting the SHOOTER, not the rayTraceResult!! this glyph literally just kicks the caster
            ent.connection.disconnect(Component.translatable("aeg.message.herobrine"));
        }
    }

    @Nonnull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentAmplify.INSTANCE);
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.THREE;
    }

    @Nonnull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.CONJURATION);
    }

    @Override
    public void buildConfig(ModConfigSpec.Builder builder) {
        super.buildConfig(builder);
        builder.comment("Should this glyph kick players? (aka. should it do anything)").define("herobrine_glyph", doStuff);
    }
}
