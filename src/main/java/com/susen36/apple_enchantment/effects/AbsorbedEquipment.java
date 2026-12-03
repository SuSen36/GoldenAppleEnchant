package com.susen36.apple_enchantment.effects;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.Map;

public interface AbsorbedEquipment {
    void setAbsorptionView(LivingEntity entity, MobEffectInstance effect, EquipmentSlot slot, @Nullable Map<Enchantment, Integer> levels);

    record View(WeakReference<LivingEntity> wearer, WeakReference<MobEffectInstance> effect, EquipmentSlot slot,
                Map<Enchantment, Integer> levels) {
        public boolean appliesTo(ItemStack stack) {
            LivingEntity entity = wearer.get();
            MobEffectInstance instance = effect.get();
            return entity != null && !entity.isRemoved() && instance != null
                    && entity.getEffect(AppleMobEffects.ENCHANT_ABSORPTION.get()) == instance
                    && !stack.isEmpty() && entity.getItemBySlot(slot) == stack;
        }
    }
}