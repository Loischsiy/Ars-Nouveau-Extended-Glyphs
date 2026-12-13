package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

import javax.annotation.Nonnull;
import java.util.Set;

/**
 * Return to Spawn. Ported from glyphs/ReturnHome.java of the 1.20.1 branch (1.9): values and logic unchanged.
 */
public class ReturnHome extends PortEffect {

    public static ReturnHome INSTANCE = new ReturnHome(ArsExtendedGlyphs.prefix("glyph_returnhome"), "Return to Spawn");

    public ReturnHome(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 200;
    }

    @Override
    public void onResolveEntity(EntityHitResult rayTraceResult, Level world, @Nonnull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        super.onResolveEntity(rayTraceResult, world, shooter, spellStats, spellContext, resolver);

        if (rayTraceResult.getEntity() instanceof ServerPlayer player && world instanceof ServerLevel serverLevel) {
            BlockPos homePos = player.getRespawnPosition();
            float homeYaw = player.getRespawnAngle();
            ServerLevel homeDim = serverLevel.getServer().getLevel(player.getRespawnDimension());
            if (homeDim != null && homePos != null) {
                BlockPos prevPos = player.blockPosition();
                player.teleportTo(homeDim, homePos.getX() + .5, homePos.getY() + .6D, homePos.getZ() + .5, homeYaw, 0f);
                world.playSound(null, prevPos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.3F, 1.0F);
            }
        }
    }

    @Nonnull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf();
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.TWO;
    }

    @Nonnull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.MANIPULATION);
    }
}
