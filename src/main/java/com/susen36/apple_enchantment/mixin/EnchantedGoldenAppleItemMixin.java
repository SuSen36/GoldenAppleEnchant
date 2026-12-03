package com.susen36.apple_enchantment.mixin;

import net.minecraft.world.item.EnchantedGoldenAppleItem;
import net.minecraft.world.item.Vanishable;
import org.spongepowered.asm.mixin.Mixin;

/** 让原版的消失诅咒附魔类别识别附魔金苹果。 */
@Mixin(EnchantedGoldenAppleItem.class)
public abstract class EnchantedGoldenAppleItemMixin implements Vanishable {
}