package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Set;

/**
 * Above. Ported from glyphs/BlockPosMod.java of the 1.20.1 branch (1.9): values and logic unchanged.
 * It redirects the rest of the spell one block above the resolved position.
 */
public class BlockPosMod extends PortEffect {

    public static BlockPosMod INSTANCE = new BlockPosMod(ArsExtendedGlyphs.prefix("glyph_above"), "Above");

    public BlockPosMod(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public void onResolveBlock(BlockHitResult rayTraceResult, Level world, @NotNull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        spellContext.setCanceled(true);
        SpellContext newContext = resolver.spellContext.clone().withSpell(spellContext.getRemainingSpell());
        BlockPos pos = rayTraceResult.getBlockPos();
        resolver.getNewResolver(newContext.clone()).onResolveEffect(world, new BlockHitResult(new Vec3(pos.getX(), pos.getY() + 1, pos.getZ()), Direction.UP, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ()), false));
    }

    @Override
    public void onResolveEntity(EntityHitResult rayTraceResult, Level world, @NotNull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        spellContext.setCanceled(true);
        SpellContext newContext = resolver.spellContext.clone().withSpell(spellContext.getRemainingSpell());
        BlockPos pos = rayTraceResult.getEntity().getOnPos();
        resolver.getNewResolver(newContext.clone()).onResolveEffect(world, new BlockHitResult(new Vec3(pos.getX(), pos.getY() + 1, pos.getZ()), Direction.UP, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ()), false));
    }

    @Override
    public int getDefaultManaCost() {
        return 0;
    }

    @Nonnull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.MANIPULATION);
    }

    @Nonnull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf();
    }
}
