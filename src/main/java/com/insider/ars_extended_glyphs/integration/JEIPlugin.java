package com.insider.ars_extended_glyphs.integration;

import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import com.insider.ars_extended_glyphs.registry.Registry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI integration: a description of the Ancient Tablet, as in integration/JEIPlugin.java of the 1.20.1 original.
 * The class is loaded only by JEI; without JEI nothing references it.
 */
@JeiPlugin
public class JEIPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ArsExtendedGlyphs.prefix("jeiplugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(Registry.BLANK_TABLET.get(), Component.translatable("jei.aeg.blank_tablet"));
    }
}
