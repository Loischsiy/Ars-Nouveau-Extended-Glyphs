package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nonnull;
import java.util.Set;

/**
 * Set Spawn. Ported from glyphs/SetHome.java of the 1.20.1 branch (1.9): values and logic unchanged.
 */
public class SetHome extends PortEffect {

    public static SetHome INSTANCE = new SetHome(ArsExtendedGlyphs.prefix("glyph_sethome"), "Set Spawn");

    public SetHome(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 150;
    }

    @Override
    public void onResolve(HitResult context, Level world, @Nonnull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        super.onResolve(context, world, shooter, spellStats, spellContext, resolver);

        if (shooter instanceof ServerPlayer player) {
            player.setRespawnPosition(world.dimension(), player.blockPosition(), 0.0F, true, true);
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
        return setOf(SpellSchools.MANIPULATION);
    }
}
