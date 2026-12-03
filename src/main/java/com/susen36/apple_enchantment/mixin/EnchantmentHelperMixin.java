package com.susen36.apple_enchantment.mixin;

import com.susen36.apple_enchantment.effects.AppleMobEffects;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect;
import com.susen36.apple_enchantment.enchantment.AppleEnchantments;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(method = "getEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/entity/LivingEntity;)I", at = @At("RETURN"), cancellable = true)
    private static void onGetEnchantmentLevel(Enchantment enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        MobEffectInstance instance = entity.getEffect(AppleMobEffects.ENCHANT_ABSORPTION.get());
        if (instance != null && instance.getFactorData().orElse(null) instanceof EnchantAbsorptionEffect.EnchantAbsorptionData data) {
            Integer level = data.getEnchantments().get(enchantment);
            if (level != null && !AppleEnchantments.isAppleSpecific(enchantment)) {
                cir.setReturnValue(Math.max(cir.getReturnValue(), level));
            }
        }
    }
}
