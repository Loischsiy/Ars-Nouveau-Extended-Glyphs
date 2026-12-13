package com.insider.ars_extended_glyphs.glyphs;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAmplify;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentDampen;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentSensitive;
import com.hollingsworth.arsnouveau.setup.registry.ModPotions;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import com.insider.ars_extended_glyphs.PortConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.Set;

/**
 * Summon Hostile. Ported from glyphs/SummonHostile.java of the 1.20.1 branch (1.9): values and logic unchanged.
 */
public class SummonHostile extends PortEffect {

    public static SummonHostile INSTANCE = new SummonHostile(ArsExtendedGlyphs.prefix("glyph_summonhostile"), "Summon Hostile");

    public SummonHostile(ResourceLocation tag, String description) {
        super(tag, description);
    }

    @Override
    public int getDefaultManaCost() {
        return 350;
    }

    private final EntityType<?>[] entities = {
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.CREEPER,
            EntityType.SPIDER,
            EntityType.CAVE_SPIDER,
            EntityType.ENDERMAN,
            EntityType.BAT,
            EntityType.SLIME,
            EntityType.WITCH,
    };

    @Override
    public void onResolve(HitResult rayTraceResult, Level world, @Nonnull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        if (!canSummon(shooter))
            return;

        if (shooter instanceof Player && world instanceof ServerLevel serverLevel) {
            Vec3 vector3d = safelyGetHitPos(rayTraceResult);
            BlockPos pos = new BlockPos(new Vec3i((int) vector3d.x, (int) vector3d.y, (int) vector3d.z));

            for (int i = 0; i < (3 + spellStats.getAmpMultiplier()); i++) {
                BlockPos blockpos = pos.offset(-2 + shooter.getRandom().nextInt(5), 1, -2 + shooter.getRandom().nextInt(5));

                int c = entities.length;
                if (spellStats.getBuffCount(AugmentSensitive.INSTANCE) > 0) {
                    c -= 5;
                }
                EntityType<?> type = spellStats.getBuffCount(AugmentExtreme.INSTANCE) > 0 ? EntityType.CREEPER : entities[
                        shooter.getRandom().nextInt(c)];

                type.spawn(serverLevel, shooter.getItemInHand(InteractionHand.MAIN_HAND), (Player) shooter, blockpos, MobSpawnType.MOB_SUMMONED, false, false);
            }
            world.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.NEUTRAL, 1.0f, 0.8f);
        }

        shooter.addEffect(new MobEffectInstance(ModPotions.SUMMONING_SICKNESS_EFFECT, (int) (800 + 200 * spellStats.getAmpMultiplier())));
    }

    @Nonnull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentAmplify.INSTANCE, AugmentDampen.INSTANCE, AugmentExtreme.INSTANCE, AugmentSensitive.INSTANCE);
    }

    /** Limits of 1.9: two Amplify or Dampen, one of anything else (Extreme, Sensitive). With strict balance off the "augment_limits" entry applies. */
    @Override
    public int getAugmentLimit(ResourceLocation augmentTag) {
        return PortConfig.strictBalance()
                ? (augmentTag.equals(AugmentAmplify.INSTANCE.getRegistryName()) || augmentTag.equals(AugmentDampen.INSTANCE.getRegistryName()) ? 2 : 1)
                : super.getAugmentLimit(augmentTag);
    }

    @Override
    protected void addDefaultAugmentLimits(Map<ResourceLocation, Integer> defaults) {
        defaults.put(AugmentAmplify.INSTANCE.getRegistryName(), 2);
        defaults.put(AugmentDampen.INSTANCE.getRegistryName(), 2);
        defaults.put(AugmentExtreme.INSTANCE.getRegistryName(), 1);
        defaults.put(AugmentSensitive.INSTANCE.getRegistryName(), 1);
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
}
