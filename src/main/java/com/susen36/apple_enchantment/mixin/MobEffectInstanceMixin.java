package com.susen36.apple_enchantment.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.susen36.apple_enchantment.effects.AppleMobEffects;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Optional;

@Mixin(MobEffectInstance.class)
public abstract class MobEffectInstanceMixin {

    @Inject(method = "writeDetailsTo", at = @At("TAIL"))
    private void appleEnchantment$writeEnchantments(CompoundTag tag, CallbackInfo ci) {
        MobEffectInstance self = (MobEffectInstance) (Object) this;
        if (self.getEffect() != AppleMobEffects.ENCHANT_ABSORPTION.get()) {
            return;
        }
        Optional<?> fd = self.getFactorData();
        if (fd.isPresent() && fd.get() instanceof EnchantAbsorptionEffect.EnchantAbsorptionData data && !data.getEnchantments().isEmpty()) {
            if (!tag.contains("FactorCalculationData", 10)) {
                return;
            }
            CompoundTag factorTag = tag.getCompound("FactorCalculationData");
            ListTag list = new ListTag();
            for (Map.Entry<Enchantment, Integer> entry : data.getEnchantments().entrySet()) {
                CompoundTag entryTag = new CompoundTag();
                entryTag.putString("id", EnchantmentHelper.getEnchantmentId(entry.getKey()).toString());
                entryTag.putInt("lvl", entry.getValue());
                list.add(entryTag);
            }
            factorTag.put("Enchantments", list);
        }
    }

    @ModifyExpressionValue(
            method = "loadSpecifiedEffect",
            at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/DataResult;resultOrPartial(Ljava/util/function/Consumer;)Ljava/util/Optional;", remap = false)
    )
    private static Optional<MobEffectInstance.FactorData> appleEnchantment$restoreEnchantments(
            Optional<MobEffectInstance.FactorData> optional,
            MobEffect effect,
            CompoundTag tag
    ) {
        if (effect != AppleMobEffects.ENCHANT_ABSORPTION.get()) {
            return optional;
        }
        if (!tag.contains("FactorCalculationData", 10)) {
            return optional;
        }
        CompoundTag factorTag = tag.getCompound("FactorCalculationData");
        if (!factorTag.contains("Enchantments", 9)) {
            return optional;
        }
        EnchantAbsorptionEffect.EnchantAbsorptionData data = new EnchantAbsorptionEffect.EnchantAbsorptionData();
        ListTag list = factorTag.getList("Enchantments", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(entryTag.getString("id"));
            if (id != null) {
                Enchantment ench = BuiltInRegistries.ENCHANTMENT.get(id);
                if (ench != null) {
                    int level = entryTag.contains("lvl") ? entryTag.getInt("lvl") : 1;
                    data.addEnchantment(ench, level);
                }
            }
        }
        if (data.getEnchantments().isEmpty()) {
            return optional;
        }
        return Optional.of(data);
    }

    @WrapOperation(
        method = "<init>(Lnet/minecraft/world/effect/MobEffectInstance;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;createFactorData()Ljava/util/Optional;")
    )
    private Optional<MobEffectInstance.FactorData> appleEnchantment$preserveFactorData(MobEffect effect, Operation<Optional<MobEffectInstance.FactorData>> operation, MobEffectInstance original) {
        return effect == AppleMobEffects.ENCHANT_ABSORPTION.get() ? original.getFactorData() : operation.call(effect);
    }
}
