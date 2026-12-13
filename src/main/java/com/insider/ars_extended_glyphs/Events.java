package com.insider.ars_extended_glyphs;

import com.hollingsworth.arsnouveau.api.event.EffectResolveEvent;
import com.hollingsworth.arsnouveau.api.event.SpellCastEvent;
import com.hollingsworth.arsnouveau.api.event.SpellCostCalcEvent;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.util.CuriosUtil;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import com.insider.ars_extended_glyphs.item.Tablet;
import com.insider.ars_extended_glyphs.registry.Registry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.util.stream.IntStream;

/**
 * Ported from Events.java of the 1.20.1 branch (1.9): the tablet discount and the protection of the four baubles.
 * Adds the TZ diagnostics line "[EG-PORT] Glyph cast: ..." for the glyphs of the port.
 */
@EventBusSubscriber(modid = ArsExtendedGlyphs.MODID)
public class Events {

    private static boolean hasCurio(Player player, Item curio) {
        IItemHandlerModifiable items = CuriosUtil.getAllWornItems(player);
        if (items == null) {
            return false;
        }
        return IntStream.range(0, items.getSlots()).anyMatch(i -> items.getStackInSlot(i).getItem() == curio);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void discountGlyph(SpellCostCalcEvent ev) {
        // Ars Nouveau posts either the base event or its Pre / Post subclasses. The discount must be applied once.
        if (ev.getClass() != SpellCostCalcEvent.class && !(ev instanceof SpellCostCalcEvent.Pre)) {
            return;
        }
        LivingEntity entity = ev.context.getUnwrappedCaster();
        Level level = entity.level();
        if (!level.isClientSide() && entity instanceof Player) {
            IItemHandlerModifiable items = CuriosUtil.getAllWornItems(entity);
            if (items != null) {
                IntStream.range(0, items.getSlots()).forEach(i -> {
                    if (items.getStackInSlot(i).getItem() instanceof Tablet tab
                            && ev.context.getSpell().mutable().recipe.stream().anyMatch(tab.getSchool()::isPartOfSchool)) {
                        ev.currentCost -= 50;
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void fallDamage(LivingFallEvent ev) {
        if (ev.getEntity() instanceof Player player && !player.getCommandSenderWorld().isClientSide()) {
            if (hasCurio(player, Registry.AIR_TABLET_FRAG.get())) {
                int dist = (int) ev.getDistance() * 3;
                var mana = CapabilityRegistry.getMana(player);
                if (mana != null && mana.getCurrentMana() > dist) {
                    mana.removeMana(dist);
                    ev.setDamageMultiplier(0);
                }
            }
        }
    }

    @SubscribeEvent
    public static void incomingDamage(LivingIncomingDamageEvent ev) {
        if (!(ev.getEntity() instanceof Player player) || player.getCommandSenderWorld().isClientSide()) {
            return;
        }
        DamageSources srcTbl = player.damageSources();
        DamageSource src = ev.getSource();
        boolean fire;
        boolean earth;
        boolean water;
        if (PortConfig.strictBalance()) {
            // Behaviour of 1.9: the damage source objects are compared by reference (PORT_IDS, Н-3).
            fire = src == srcTbl.onFire() || src == srcTbl.inFire() || src == srcTbl.lava();
            earth = src == srcTbl.inWall() || src == srcTbl.flyIntoWall() || src == srcTbl.hotFloor();
            water = src == srcTbl.drown() || src == srcTbl.dragonBreath();
        } else {
            // Optional fix, enabled only when egPortStrictBalance=false: the source is recognised by its type.
            fire = src.is(DamageTypes.ON_FIRE) || src.is(DamageTypes.IN_FIRE) || src.is(DamageTypes.LAVA);
            earth = src.is(DamageTypes.IN_WALL) || src.is(DamageTypes.FLY_INTO_WALL) || src.is(DamageTypes.HOT_FLOOR);
            water = src.is(DamageTypes.DROWN) || src.is(DamageTypes.DRAGON_BREATH);
        }
        cancelIfPowered(player, ev, fire && hasCurio(player, Registry.FIRE_TABLET_FRAG.get()), (int) ev.getAmount() * 25);
        cancelIfPowered(player, ev, earth && hasCurio(player, Registry.EARTH_TABLET_FRAG.get()), (int) ev.getAmount() * 20);
        cancelIfPowered(player, ev, water && hasCurio(player, Registry.WATER_TABLET_FRAG.get()), 45);
    }

    /** Removes the mana cost from the player and cancels the damage, as the three handlers of the original do. */
    private static void cancelIfPowered(Player player, LivingIncomingDamageEvent ev, boolean protectedByBauble, int cost) {
        if (!protectedByBauble) {
            return;
        }
        var mana = CapabilityRegistry.getMana(player);
        if (mana != null && mana.getCurrentMana() > cost) {
            mana.removeMana(cost);
            ev.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEffectResolve(EffectResolveEvent.Pre ev) {
        if (PortConfig.debugLogging() && ev.resolveEffect.getRegistryName().getNamespace().equals(ArsExtendedGlyphs.MODID)) {
            PortLog.glyphCast(ev.resolveEffect, ev.shooter);
        }
    }

    @SubscribeEvent
    public static void onSpellCast(SpellCastEvent ev) {
        if (!PortConfig.debugLogging()) {
            return;
        }
        for (AbstractSpellPart part : ev.spell.recipe()) {
            // Effects are logged when they resolve; forms and augments are logged at the cast.
            if (part.getRegistryName().getNamespace().equals(ArsExtendedGlyphs.MODID) && !(part instanceof AbstractEffect)) {
                PortLog.glyphCast(part, ev.getEntity());
            }
        }
    }


    /** Test hook: -Degport.test=check runs "/egport check" from the console right after start and stops the server. Inactive without the property. */
    @SubscribeEvent
    public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent ev) {
        if ("check".equals(System.getProperty("egport.test"))) {
            ev.getServer().getCommands().performPrefixedCommand(ev.getServer().createCommandSourceStack(), "egport check");
            ev.getServer().halt(false);
        }
    }
}
