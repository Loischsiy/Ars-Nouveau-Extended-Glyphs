package com.insider.ars_extended_glyphs;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Diagnostic output of the port. Every gameplay line starts with "[EG-PORT] " and is written only while
 * egPortDebugLogging is true (TZ PORT v1.0, section "Diagnostics"), so the log stays clean by default.
 */
public final class PortLog {
    public static final String PREFIX = "[EG-PORT] ";
    public static final Logger LOGGER = LoggerFactory.getLogger("EG-PORT");

    private PortLog() {
    }

    /** True if the diagnostic lines are enabled by the server config. */
    public static boolean debug() {
        return PortConfig.debugLogging();
    }

    /** A line that is always written (startup and errors), prefixed like the diagnostic lines. */
    public static void info(String message) {
        LOGGER.info(PREFIX + message);
    }

    public static void warn(String message) {
        LOGGER.warn(PREFIX + message);
    }

    public static void error(String message) {
        LOGGER.error(PREFIX + message);
    }

    /** "[EG-PORT] Glyph cast: <glyph_id> by <player> mana=<n> tier=<n>" */
    public static void glyphCast(AbstractSpellPart glyph, LivingEntity caster) {
        if (!debug()) {
            return;
        }
        String player = caster != null ? caster.getName().getString() : "none";
        LOGGER.info(PREFIX + "Glyph cast: {} by {} mana={} tier={}",
                glyph.getRegistryName(), player, glyph.getCastingCost(), glyph.getConfigTier().value);
    }

    /** "[EG-PORT] Essence tick: <item> spell=<spell> success=<true/false>" */
    public static void essenceTick(ItemStack essence, Spell spell, boolean success) {
        if (!debug()) {
            return;
        }
        LOGGER.info(PREFIX + "Essence tick: {} spell={} success={}",
                itemId(essence), spellText(spell), success);
    }

    /** "[EG-PORT] Ring equip: <ring> discount=<n>" */
    public static void ringEquip(ItemStack stack, int discount) {
        if (!debug()) {
            return;
        }
        LOGGER.info(PREFIX + "Ring equip: {} discount={}", itemId(stack), discount);
    }

    /** Registry id of the stack's item, for example ars_extended_glyphs:passive_caster. */
    private static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** The recipe of a spell as a readable list, for example [ars_nouveau:glyph_self, ars_extended_glyphs:glyph_saturate]. */
    public static String spellText(Spell spell) {
        if (spell == null) {
            return "[]";
        }
        return StreamSupport.stream(spell.recipe().spliterator(), false)
                .map(part -> part.getRegistryName().toString())
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
