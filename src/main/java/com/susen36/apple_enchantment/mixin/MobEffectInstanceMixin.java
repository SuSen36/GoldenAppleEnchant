package com.susen36.apple_enchantment.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect.EnchantAbsorptionData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(MobEffectInstance.class)
public abstract class MobEffectInstanceMixin {

    @ModifyReturnValue(method = "update", at = @At("RETURN"))
    private boolean appleEnchantment$mergeAbsorption(boolean updated, MobEffectInstance incoming) {
        MobEffectInstance current = (MobEffectInstance) (Object) this;
        if (current.getEffect() == incoming.getEffect() && current.getEffect() instanceof EnchantAbsorptionEffect
                && current.getFactorData().orElse(null) instanceof EnchantAbsorptionData data
                && incoming.getFactorData().orElse(null) instanceof EnchantAbsorptionData added) {
            // 即使原版已刷新时长，也要合并附魔；仅附魔列表变化时同样需要同步。
            return data.mergeEnchantments(added.getEnchantments()) || updated;
        }
        return updated;
    }

    @Inject(method = "writeDetailsTo", at = @At("TAIL"))
    private void appleEnchantment$writeEnchantments(CompoundTag tag, CallbackInfo ci) {
        MobEffectInstance self = (MobEffectInstance) (Object) this;
        if (self.getFactorData().orElse(null) instanceof EnchantAbsorptionData data) {
            data.writeEnchantments(tag.getCompound("FactorCalculationData"));
        }
    }

    @ModifyExpressionValue(method = "loadSpecifiedEffect", at = {
            @At(value = "INVOKE", target = "Lcom/mojang/serialization/DataResult;resultOrPartial(Ljava/util/function/Consumer;)Ljava/util/Optional;", remap = false),
            @At(value = "INVOKE", target = "Ljava/util/Optional;empty()Ljava/util/Optional;", remap = false)
    })
    private static Optional<MobEffectInstance.FactorData> appleEnchantment$loadAbsorption(Optional<MobEffectInstance.FactorData> original, MobEffect effect, CompoundTag tag) {
        return effect instanceof EnchantAbsorptionEffect ? Optional.of(EnchantAbsorptionData.readEnchantments(tag.getCompound("FactorCalculationData"))) : original;
    }

    @WrapOperation(
        method = "<init>(Lnet/minecraft/world/effect/MobEffectInstance;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;createFactorData()Ljava/util/Optional;")
    )
    private Optional<MobEffectInstance.FactorData> appleEnchantment$preserveFactorData(MobEffect effect, Operation<Optional<MobEffectInstance.FactorData>> operation, MobEffectInstance original) {
        Optional<MobEffectInstance.FactorData> copy = operation.call(effect);
        if (copy.orElse(null) instanceof EnchantAbsorptionData target && original.getFactorData().orElse(null) instanceof EnchantAbsorptionData source) {
            target.mergeEnchantments(source.getEnchantments());
        }
        return copy;
    }
}
