package com.susen36.apple_enchantment.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect.EnchantAbsorptionData;
import com.susen36.apple_enchantment.enchantment.AppleEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.*;

@Mixin(EffectRenderingInventoryScreen.class)
public abstract class AbsorptionEffectTooltipMixin {
    @Shadow protected abstract Component getEffectName(MobEffectInstance effect);

    @ModifyExpressionValue(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;", remap = false))
    private List<Component> appleEnchantment$compactDetails(List<Component> original, @Local MobEffectInstance hovered) {
        return appleEnchantment$appendDetails(original, hovered);
    }

    @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/EffectRenderingInventoryScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;IILjava/lang/Iterable;)V"))
    private void appleEnchantment$wideDetails(EffectRenderingInventoryScreen<?> screen, GuiGraphics graphics, int x, int step,
            Iterable<MobEffectInstance> effects, Operation<Void> original, GuiGraphics frame, int mouseX, int mouseY) {
        original.call(screen, graphics, x, step, effects);
        if (mouseX >= x && mouseX < x + 120) {
            int y = screen.getGuiTop();
            MobEffectInstance hovered = null;
            for (MobEffectInstance effect : effects) {
                if (mouseY >= y && mouseY < y + 32) {
                    hovered = effect;
                }
                y += step;
            }
            if (hovered != null && hovered.getFactorData().orElse(null) instanceof EnchantAbsorptionData) {
                List<Component> base = List.of(getEffectName(hovered), MobEffectUtil.formatDuration(hovered, 1.0F));
                graphics.renderTooltip(Minecraft.getInstance().font, appleEnchantment$appendDetails(base, hovered), Optional.empty(), mouseX, mouseY);
            }
        }
    }

    @Unique
    private static List<Component> appleEnchantment$appendDetails(List<Component> base, MobEffectInstance effect) {
        if (effect.getFactorData().orElse(null) instanceof EnchantAbsorptionData data) {
            List<Component> lines = new ArrayList<>(base);
            data.getEnchantments().entrySet().stream()
                    .filter(entry -> entry.getValue() > 0 && !AppleEnchantments.isAppleSpecific(entry.getKey()))
                    .sorted(Map.Entry.comparingByKey(Comparator.comparing(BuiltInRegistries.ENCHANTMENT::getKey)))
                    .forEach(entry -> {
                        Enchantment enchantment = entry.getKey();
                        int level = entry.getValue();
                        Component name = enchantment.getFullname(level);
                        if (level == 1 && enchantment.getMaxLevel() == 1) {
                            name = name.copy().append(CommonComponents.SPACE).append(Component.translatable("enchantment.level.1"));
                        }
                        lines.add(name);
                    });
            return lines;
        }
        return base;
    }
}