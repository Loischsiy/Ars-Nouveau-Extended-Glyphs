package com.insider.ars_extended_glyphs.command;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import java.util.Locale;
import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.stream.Stream;

/**
 * Diagnostics of the port (TZ, section "Diagnostics"):
 * /egport check — versions and the number of glyphs, items and recipes;
 * /egport glyph <id> — gives a glyph of the port, creative players only.
 */
public final class EgPortCommands {
    private static final String MODID = "ars_extended_glyphs";

    private static final SuggestionProvider<CommandSourceStack> GLYPH_IDS = (context, builder) ->
            suggestIds(builder);

    private EgPortCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("egport")
                .then(Commands.literal("check").executes(context -> check(context.getSource())))
                .then(Commands.literal("glyph")
                        .then(Commands.argument("glyph", StringArgumentType.greedyString())
                                .suggests(GLYPH_IDS)
                                .executes(context -> giveGlyph(context.getSource(), StringArgumentType.getString(context, "glyph"))))));
    }

    private static Stream<ResourceLocation> portGlyphs() {
        return GlyphRegistry.getSpellpartMap().keySet().stream()
                .filter(id -> id.getNamespace().equals(MODID))
                .sorted();
    }

    private static String version(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse(Component.translatable("egport.check.not_loaded").getString());
    }

    private static int check(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable("egport.check.version", MODID, version(MODID)), false);
        source.sendSuccess(() -> Component.translatable("egport.check.ars_nouveau", version("ars_nouveau")), false);
        source.sendSuccess(() -> Component.translatable("egport.check.glyphs", portGlyphs().count()), false);

        long portItems = com.insider.ars_extended_glyphs.registry.Registry.ITEMS.getEntries().size();
        long allItems = BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals(MODID)).count();
        source.sendSuccess(() -> Component.translatable("egport.check.items", portItems, allItems), false);

        long recipes = source.getServer() == null ? -1 : source.getServer().getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.id().getNamespace().equals(MODID)).count();
        source.sendSuccess(() -> Component.translatable("egport.check.recipes", recipes), false);

        String mods = "curios=" + ModList.get().isLoaded("curios")
                + ", geckolib=" + ModList.get().isLoaded("geckolib")
                + ", jei=" + ModList.get().isLoaded("jei")
                + ", patchouli=" + ModList.get().isLoaded("patchouli");
        source.sendSuccess(() -> Component.translatable("egport.check.mods", mods), false);
        return 1;
    }

    private static int giveGlyph(CommandSourceStack source, String id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (!player.getAbilities().instabuild) {
            source.sendFailure(Component.translatable("egport.glyph.creative_only"));
            return 0;
        }
        ResourceLocation key = ResourceLocation.tryParse(id.trim());
        AbstractSpellPart part = key == null ? null : GlyphRegistry.getSpellPart(key);
        if (part == null || !part.getRegistryName().getNamespace().equals(MODID)) {
            source.sendFailure(Component.translatable("egport.glyph.unknown", id));
            return 0;
        }
        player.getInventory().add(new ItemStack(part.getGlyph()));
        source.sendSuccess(() -> Component.translatable("egport.glyph.given", part.getRegistryName().toString()), false);
        return 1;
    }


    /** Ids of the port glyphs for tab completion; uses only the brigadier builder API. */
    private static CompletableFuture<Suggestions> suggestIds(SuggestionsBuilder builder) {
        String remaining = builder.getRemainingLowerCase();
        portGlyphs().map(ResourceLocation::toString)
                .filter(id -> id.toLowerCase(Locale.ROOT).startsWith(remaining))
                .forEach(id -> builder.suggest(id));
        return builder.buildFuture();
    }
}
