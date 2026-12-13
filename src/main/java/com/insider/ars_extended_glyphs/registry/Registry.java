package com.insider.ars_extended_glyphs.registry;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.insider.ars_extended_glyphs.ArsExtendedGlyphs;
import com.insider.ars_extended_glyphs.glyphs.*;
import com.insider.ars_extended_glyphs.item.*;
import com.insider.ars_extended_glyphs.loot.AddItemModifier;
import com.insider.ars_extended_glyphs.ritual.RitualDifficultyIncrease;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;

import static com.insider.ars_extended_glyphs.ArsExtendedGlyphs.MODID;

/**
 * Single place of registration for the port (FR-02): own items, the data component, the creative tab and the
 * loot modifier codec through DeferredRegister; glyphs and the ritual through the Ars Nouveau registries.
 * All ids are the ids of the 1.20.1 original (ModRegistry / ArsNouveauRegistry / CTab).
 * Glyph items and the ritual tablet are registered by Ars Nouveau itself (ItemsRegistry.onItemRegistry).
 */
public class Registry {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SpellEssenceData>> SPELL_ESSENCE =
            DATA_COMPONENTS.register("spell_essence", () -> DataComponentType.<SpellEssenceData>builder()
                    .persistent(SpellEssenceData.CODEC)
                    .networkSynchronized(SpellEssenceData.STREAM)
                    .build());

    // ---- Items (same ids as the original ModRegistry) ----
    public static final DeferredHolder<Item, Item> MAGESTONE = ITEMS.register("magestone", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, RefinedMagestone> REFINED_MAGESTONE = ITEMS.register("refined_magestone", RefinedMagestone::new);
    // The original constant was named RING_OF_GREATER_DISCOUNT; the registered id is ring_of_greatest_discount.
    public static final DeferredHolder<Item, RingOfGreatestDiscount> RING_OF_GREATEST_DISCOUNT = ITEMS.register("ring_of_greatest_discount", RingOfGreatestDiscount::new);
    public static final DeferredHolder<Item, AmuletOfGreaterManaPower> AMULET_OF_GREATER_MANA_POWER = ITEMS.register("amulet_of_greater_mana_power", AmuletOfGreaterManaPower::new);
    public static final DeferredHolder<Item, PassiveCast> PASSIVE_CASTER = ITEMS.register("passive_caster",
            () -> new PassiveCast(new Item.Properties().durability(128)
                    .component(com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry.SPELL_CASTER, new com.hollingsworth.arsnouveau.api.spell.SpellCaster()), 200));

    public static final DeferredHolder<Item, Item> BLANK_TABLET = ITEMS.register("blank_tablet", UselessTablet::new);
    public static final DeferredHolder<Item, Tablet> AIR_TABLET = ITEMS.register("air_tablet", () -> new Tablet(SpellSchools.ELEMENTAL_AIR));
    public static final DeferredHolder<Item, Tablet> WATER_TABLET = ITEMS.register("water_tablet", () -> new Tablet(SpellSchools.ELEMENTAL_WATER));
    public static final DeferredHolder<Item, Tablet> FIRE_TABLET = ITEMS.register("fire_tablet", () -> new Tablet(SpellSchools.ELEMENTAL_FIRE));
    public static final DeferredHolder<Item, Tablet> EARTH_TABLET = ITEMS.register("earth_tablet", () -> new Tablet(SpellSchools.ELEMENTAL_EARTH));
    public static final DeferredHolder<Item, Tablet> CONJURATION_TABLET = ITEMS.register("conjuration_tablet", () -> new Tablet(SpellSchools.CONJURATION));
    public static final DeferredHolder<Item, Tablet> MANIPULATION_TABLET = ITEMS.register("manipulation_tablet", () -> new Tablet(SpellSchools.MANIPULATION));
    public static final DeferredHolder<Item, Tablet> ABJURATION_TABLET = ITEMS.register("abjuration_tablet", () -> new Tablet(SpellSchools.ABJURATION));

    public static final DeferredHolder<Item, Item> BLANK_TABLET_FRAG = ITEMS.register("blank_tablet_fragment", UselessTabletFragment::new);
    public static final DeferredHolder<Item, TabletFragment> AIR_TABLET_FRAG = ITEMS.register("air_tablet_fragment", () -> new TabletFragment(SpellSchools.ELEMENTAL_AIR));
    public static final DeferredHolder<Item, TabletFragment> FIRE_TABLET_FRAG = ITEMS.register("fire_tablet_fragment", () -> new TabletFragment(SpellSchools.ELEMENTAL_FIRE));
    public static final DeferredHolder<Item, TabletFragment> WATER_TABLET_FRAG = ITEMS.register("water_tablet_fragment", () -> new TabletFragment(SpellSchools.ELEMENTAL_WATER));
    public static final DeferredHolder<Item, TabletFragment> EARTH_TABLET_FRAG = ITEMS.register("earth_tablet_fragment", () -> new TabletFragment(SpellSchools.ELEMENTAL_EARTH));

    // ---- Creative tab ----
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARS_EXT_TAB = CREATIVE_TABS.register("ars_ext_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("creativemodetab.ars_ext_tab"))
            .icon(() -> new ItemStack(MAGESTONE.get()))
            .build());

    // ---- Global loot modifier ----
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemModifier>> ADD_ITEM =
            LOOT_MODIFIERS.register("include_tablet", () -> AddItemModifier.CODEC);

    /**
     * Rarity of tablets and fragments. The original created its own rarity "aeg_unique" (dark aqua);
     * 1.21.1 has no factory for rarities, so the nearest built-in one is used (PORT_IDS, Н-2).
     */
    public static final net.minecraft.world.item.Rarity UNIQUE_RARITY = net.minecraft.world.item.Rarity.RARE;

    /** Glyphs in the order of the original ArsNouveauRegistry.registerGlyphs. */
    public static final List<AbstractSpellPart> REGISTERED_SPELLS = new ArrayList<>();

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        DATA_COMPONENTS.register(bus);
        CREATIVE_TABS.register(bus);
        LOOT_MODIFIERS.register(bus);
    }

    public static void registerGlyphs() {
        register(Saturate.INSTANCE);
        register(SummonWildlife.INSTANCE);
        register(Shield.INSTANCE);
        register(Absorption.INSTANCE);
        register(Transmute.INSTANCE);
        register(Burrow.INSTANCE);
        register(SummonHostile.INSTANCE);
        register(AugmentExtreme.INSTANCE);
        register(Repair.INSTANCE);
        register(ReturnHome.INSTANCE);
        register(SetHome.INSTANCE);
        register(ConjureLava.INSTANCE);
        register(Atrophy.INSTANCE);
        register(BreedingCooldown.INSTANCE);
        register(BlockPosMod.INSTANCE);
        register(MethodClosestPlayer.INSTANCE);
        register(Herobrine.INSTANCE);
    }

    public static void register(AbstractSpellPart spellPart) {
        GlyphRegistry.registerSpell(spellPart);
        REGISTERED_SPELLS.add(spellPart);
    }

    public static void registerRituals() {
        RitualRegistry.registerRitual(new RitualDifficultyIncrease());
    }

    /** Contents and order follow Main.addCreative of the original. */
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == ARS_EXT_TAB.get()) {
            event.accept(new ItemStack(MAGESTONE.get()));
            event.accept(new ItemStack(REFINED_MAGESTONE.get()));
            event.accept(new ItemStack(AMULET_OF_GREATER_MANA_POWER.get()));
            event.accept(new ItemStack(RING_OF_GREATEST_DISCOUNT.get()));

            event.accept(new ItemStack(BLANK_TABLET.get()));
            event.accept(new ItemStack(AIR_TABLET.get()));
            event.accept(new ItemStack(FIRE_TABLET.get()));
            event.accept(new ItemStack(WATER_TABLET.get()));
            event.accept(new ItemStack(EARTH_TABLET.get()));
            event.accept(new ItemStack(MANIPULATION_TABLET.get()));
            event.accept(new ItemStack(CONJURATION_TABLET.get()));
            event.accept(new ItemStack(ABJURATION_TABLET.get()));

            event.accept(new ItemStack(BLANK_TABLET_FRAG.get()));
            event.accept(new ItemStack(AIR_TABLET_FRAG.get()));
            event.accept(new ItemStack(FIRE_TABLET_FRAG.get()));
            event.accept(new ItemStack(WATER_TABLET_FRAG.get()));
            event.accept(new ItemStack(EARTH_TABLET_FRAG.get()));

            event.accept(new ItemStack(PASSIVE_CASTER.get()));
        }
    }

    /** id helper kept for the glyph classes. */
    public static net.minecraft.resources.ResourceLocation prefix(String path) {
        return ArsExtendedGlyphs.prefix(path);
    }
}
