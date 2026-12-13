package com.insider.ars_extended_glyphs.item;

import com.hollingsworth.arsnouveau.api.ANFakePlayer;
import com.hollingsworth.arsnouveau.api.item.ICasterTool;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.IWrappedCaster;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.LivingCaster;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.PlayerCaster;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentDurationDown;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentExtendTime;
import com.hollingsworth.arsnouveau.common.spell.method.MethodSelf;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.insider.ars_extended_glyphs.PortConfig;
import com.insider.ars_extended_glyphs.PortLog;
import com.insider.ars_extended_glyphs.glyphs.Repair;
import com.insider.ars_extended_glyphs.registry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Spell Recursor (Spell Essence). Ported from item/PassiveCast.java of the 1.20.1 branch (1.9).
 * Differences required by the 1.21.1 API and TZ FR-05: NBT -> data component, scribing through
 * ICasterTool.scribeModifiedSpell, casting on the server only, an empty spell does nothing.
 */
public class PassiveCast extends Item implements ICasterTool {
    private final int speed;

    public PassiveCast(Properties properties, int spellSpeed) {
        super(properties);
        speed = spellSpeed;
    }

    private long getTickSpeed(ItemStack stack) {
        return (speed + Math.max(-9, SpellEssenceData.get(stack).tickSpeedModifier()) * 20L);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        // The port casts on the server only (FR-05); the original also ran a client branch here.
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        SpellEssenceData data = SpellEssenceData.get(stack);
        if (!data.enabled()) {
            return;
        }
        AbstractCaster<?> caster = getSpellCaster(stack);
        if (caster == null) {
            return;
        }
        Spell spell = caster.getSpell();
        if (spell == null || spell.mutable().recipe.isEmpty()) {
            // FR-05: an empty spell does nothing and logs nothing.
            return;
        }
        if (level.getGameTime() % getTickSpeed(stack) != 0 || stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return;
        }

        InteractionHand hand = InteractionHand.MAIN_HAND;
        IWrappedCaster wrappedCaster = living instanceof Player playerCaster ? new PlayerCaster(playerCaster) : new LivingCaster(living);
        Player player = living instanceof Player thisPlayer ? thisPlayer : ANFakePlayer.getPlayer((ServerLevel) level);
        SpellResolver resolver = caster.getSpellResolver(new SpellContext(level, spell, living, wrappedCaster, stack), level, player, hand);
        boolean success = resolver.onCastOnEntity(stack, living, hand);
        if (PortConfig.debugLogging()) {
            PortLog.essenceTick(stack, spell, success);
        }
        if (success) {
            // Same call as the original; the method is deprecated in 5.13.4 but its body is unchanged.
            caster.playSound(living.getOnPos(), level, living, caster.getCurrentSound(), SoundSource.PLAYERS);
            if (living instanceof ServerPlayer serverPlayer) {
                stack.hurtAndBreak(1, (ServerLevel) level, serverPlayer, broken -> {
                });
            }
        }
    }
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ItemsRegistry.SOURCE_GEM.get();
    }

    @Override
    public void scribeModifiedSpell(AbstractCaster<?> caster, Player player, InteractionHand hand, ItemStack stack, Spell.Mutable spell) {
        List<AbstractSpellPart> recipe = new ArrayList<>();
        recipe.add(MethodSelf.INSTANCE);
        int newSpeed = 0;
        boolean finishedFirst = false;
        for (AbstractSpellPart part : spell.recipe) {
            if (!finishedFirst && part == AugmentExtendTime.INSTANCE) {
                newSpeed++;
            } else if (!finishedFirst && part == AugmentDurationDown.INSTANCE) {
                newSpeed--;
            } else {
                finishedFirst = true;
                if (part != Repair.INSTANCE)
                    recipe.add(part);
            }
        }
        stack.set(Registry.SPELL_ESSENCE.get(), new SpellEssenceData(newSpeed, SpellEssenceData.get(stack).enabled(), player.getRandom().nextInt()));
        spell.setRecipe(recipe);
        spell.sound = caster.getSound(caster.getCurrentSlot());
        spell.color = caster.getColor(caster.getCurrentSlot());
        ICasterTool.super.scribeModifiedSpell(caster, player, hand, stack, spell);
    }

    @Override
    public boolean isScribedSpellValid(AbstractCaster<?> caster, Player player, InteractionHand hand, ItemStack stack, Spell spell) {
        return spell.mutable().recipe.stream().noneMatch(s -> s instanceof AbstractCastMethod);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        SpellEssenceData data = SpellEssenceData.get(stack);
        tooltip.add(Component.translatable("aeg.passive_caster.rate", getTickSpeed(stack) / 20).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable(data.enabled() ? "aeg.passive_caster.status.enabled" : "aeg.passive_caster.status.disabled").withStyle(ChatFormatting.GOLD));
        if (flag.hasShiftDown()) {
            tooltip.add(Component.translatable("aeg.passive_caster.desc"));
            tooltip.add(Component.translatable("aeg.passive_caster.desc2"));
        } else {
            tooltip.add(Component.translatable("tooltip.aeg.await"));
        }
        tooltip.add(Component.empty());
        getInformation(stack, context, tooltip, flag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(usedHand);
            SpellEssenceData data = SpellEssenceData.get(stack);
            boolean enabled = !data.enabled();
            stack.set(Registry.SPELL_ESSENCE.get(), data.withEnabled(enabled));
            PortUtil.sendMessageNoSpam(player, Component.translatable(enabled ? "aeg.passive_caster_on" : "aeg.passive_caster_off")
                    .withStyle(ChatFormatting.GOLD));
        }
        return InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }
}
