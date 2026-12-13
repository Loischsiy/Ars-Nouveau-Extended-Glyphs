package com.insider.ars_extended_glyphs.item;

import com.insider.ars_extended_glyphs.registry.Registry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * Data component of the Spell Recursor (Spell Essence). Replaces the item NBT of 1.9
 * ("invTickSpeed", "canTick", "color"); the spell itself lives in the Ars Nouveau component "spell_caster".
 */
public record SpellEssenceData(int tickSpeedModifier, boolean enabled, int color) {

    public static final SpellEssenceData DEFAULT = new SpellEssenceData(0, false, 0);

    public static final Codec<SpellEssenceData> CODEC = buildCodec();

    public static final StreamCodec<ByteBuf, SpellEssenceData> STREAM = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SpellEssenceData::tickSpeedModifier,
            ByteBufCodecs.BOOL, SpellEssenceData::enabled,
            ByteBufCodecs.VAR_INT, SpellEssenceData::color,
            SpellEssenceData::new);

    private static Codec<SpellEssenceData> buildCodec() {
        return RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.optionalFieldOf("tick_speed_modifier", 0).forGetter(d -> d.tickSpeedModifier()),
                Codec.BOOL.optionalFieldOf("enabled", false).forGetter(d -> d.enabled()),
                Codec.INT.optionalFieldOf("color", 0).forGetter(d -> d.color())
        ).apply(inst, SpellEssenceData::new));
    }

    public SpellEssenceData withEnabled(boolean value) {
        return new SpellEssenceData(tickSpeedModifier, value, color);
    }

    /** Reading never modifies the stack. */
    public static SpellEssenceData get(ItemStack stack) {
        SpellEssenceData data = stack.get(Registry.SPELL_ESSENCE.get());
        return data == null ? DEFAULT : data;
    }
}
