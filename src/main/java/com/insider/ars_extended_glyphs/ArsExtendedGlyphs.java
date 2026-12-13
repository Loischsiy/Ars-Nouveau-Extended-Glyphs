package com.insider.ars_extended_glyphs;

import com.insider.ars_extended_glyphs.command.EgPortCommands;
import com.insider.ars_extended_glyphs.registry.Registry;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Entry point of the NeoForge 1.21.1 port of Ars Nouveau - Extended Glyphs.
 * Original mod for Forge 1.20.1 by teayettle; the mod id is unchanged.
 */
@Mod(ArsExtendedGlyphs.MODID)
public class ArsExtendedGlyphs {
    public static final String MODID = "ars_extended_glyphs";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArsExtendedGlyphs(IEventBus modEventBus, ModContainer modContainer) {
        // Server config with the three port keys (FR-09); the glyph configs are created by GlyphRegistry.registerSpell.
        PortConfig.register(modContainer);
        // Items, data component, creative tab, loot modifier codec (FR-02, FR-03).
        Registry.register(modEventBus);
        // Glyphs (FR-04) and the ritual; Ars Nouveau registers the glyph items and the ritual tablet itself.
        Registry.registerGlyphs();
        Registry.registerRituals();
        modEventBus.addListener(Registry::addCreative);
        NeoForge.EVENT_BUS.addListener(EgPortCommands::register);
        PortLog.info("loaded " + MODID + " " + modContainer.getModInfo().getVersion()
                + ": " + Registry.REGISTERED_SPELLS.size() + " glyphs, " + Registry.ITEMS.getEntries().size() + " items");
    }

    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
