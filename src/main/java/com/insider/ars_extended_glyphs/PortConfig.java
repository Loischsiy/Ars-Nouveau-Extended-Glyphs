package com.insider.ars_extended_glyphs;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config of the port. It holds exactly the three keys required by TZ PORT v1.0 (FR-09);
 * with their default values the behaviour is the one of the original 1.9.
 *
 * The per-glyph settings of the original (cost, tier, amplify, base_saturate, base_shield, base_absorption,
 * base_weakness, herobrine_glyph, ...) are not stored here: Ars Nouveau builds one config file per glyph from
 * the glyph's buildConfig() and registers it for this mod, so their keys are unchanged.
 */
public final class PortConfig {
    /** File name inside the world's serverconfig directory. */
    public static final String FILE_NAME = "ars_extended_glyphs-port.toml";

    public static final ModConfigSpec SPEC;
    /** egPortDebugLogging: enables the [EG-PORT] log lines for glyphs and Spell Essences. Default false. */
    public static final ModConfigSpec.BooleanValue DEBUG_LOGGING;
    /** egPortStrictBalance: true = balance strictly as in 1.9, config tweaks of glyphs are ignored. Default true. */
    public static final ModConfigSpec.BooleanValue STRICT_BALANCE;
    /** egPortAllowExperimentalGlyphs: reserved for the future; in this port it changes nothing. Default false. */
    public static final ModConfigSpec.BooleanValue ALLOW_EXPERIMENTAL_GLYPHS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment(
                "Ars Nouveau - Extended Glyphs, NeoForge 1.21.1 port of the 1.9 balance.",
                "With the default values the mod behaves exactly like the original 1.9."
        );
        DEBUG_LOGGING = builder
                .comment("Enables the [EG-PORT] diagnostic log for glyphs and Spell Essences.",
                        "Lines: 'Glyph cast: <glyph> by <player> mana=<n> tier=<n>', 'Essence tick: <item> spell=<spell> success=<true|false>',",
                        "'Ring equip: <ring> discount=<n>'.")
                .define("egPortDebugLogging", false);
        STRICT_BALANCE = builder
                .comment("If true, the balance is strictly the one of 1.9: glyph costs, tiers, effect strength and augment limits",
                        "always use the 1.9 values and any attempt to raise damage or lower mana through a glyph config is ignored.",
                        "If false, local tweaks are allowed, but only through the per-glyph configs of Ars Nouveau.",
                        "It also selects how the tablet baubles recognise the damage type (see README_PORT.md).")
                .define("egPortStrictBalance", true);
        ALLOW_EXPERIMENTAL_GLYPHS = builder
                .comment("Reserved for future versions. In this port every glyph is already enabled, so this key changes nothing.")
                .define("egPortAllowExperimentalGlyphs", false);
        SPEC = builder.build();
    }

    private PortConfig() {
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, FILE_NAME);
    }

    /** True when the server config of the current world has been loaded; before that the defaults are used. */
    public static boolean isLoaded() {
        return SPEC.isLoaded();
    }

    public static boolean debugLogging() {
        return SPEC.isLoaded() && DEBUG_LOGGING.get();
    }

    public static boolean strictBalance() {
        return !SPEC.isLoaded() || STRICT_BALANCE.get();
    }

    public static boolean allowExperimentalGlyphs() {
        return SPEC.isLoaded() && ALLOW_EXPERIMENTAL_GLYPHS.get();
    }
}
