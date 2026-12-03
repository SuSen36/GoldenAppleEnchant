package com.susen36.apple_enchantment.effects;

import com.susen36.apple_enchantment.enchantment.AppleEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class EnchantAbsorptionEffect extends MobEffect {

    public EnchantAbsorptionEffect() {
        super(MobEffectCategory.NEUTRAL, 0x8932B4);
        this.setFactorDataFactory(EnchantAbsorptionData::new);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide) {
            MobEffectInstance instance = entity.getEffect(this);
            if (instance != null && instance.getFactorData().orElse(null) instanceof EnchantAbsorptionData data) {
                Map<EquipmentSlot, Map<Enchantment, Integer>> bySlot = null;
                for (Map.Entry<Enchantment, Integer> entry : data.getEnchantments().entrySet()) {
                    Enchantment enchantment = entry.getKey();
                    int level = entry.getValue();
                    if (level > 0 && !AppleEnchantments.isAppleSpecific(enchantment)) {
                        EquipmentSlot carrier = findCarrier(entity, enchantment, level);
                        if (carrier != null) {
                            if (bySlot == null) {
                                bySlot = new EnumMap<>(EquipmentSlot.class);
                            }
                            bySlot.computeIfAbsent(carrier, slot -> new HashMap<>()).put(enchantment, level);
                        }
                    }
                }
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack stack = entity.getItemBySlot(slot);
                    if (!stack.isEmpty()) {
                        ((AbsorbedEquipment) (Object) stack).setAbsorptionView(entity, instance, slot, bySlot == null ? null : bySlot.get(slot));
                    }
                }
            }
        }
    }

    @Nullable
    private static EquipmentSlot findCarrier(LivingEntity entity, Enchantment enchantment, int absorbedLevel) {
        EquipmentSlot carrier = null;
        int highest = -1;
        for (Map.Entry<EquipmentSlot, ItemStack> candidate : enchantment.getSlotItems(entity).entrySet()) {
            ItemStack stack = candidate.getValue();
            if (!stack.isEmpty()) {
                // 读取物品自身提供的附魔等级，避免把上一刻的临时吸收加成算作基础等级。
                int stored = stack.getItem().getEnchantmentLevel(stack, enchantment);
                if (stored >= absorbedLevel) {
                    return null;
                }
                if (stored > highest) {
                    highest = stored;
                    carrier = candidate.getKey();
                }
            }
        }
        return carrier;
    }

    public static class EnchantAbsorptionData extends MobEffectInstance.FactorData {
        private final Map<Enchantment, Integer> enchantments = new HashMap<>();

        public EnchantAbsorptionData() {
            super(0);
        }

        public boolean mergeEnchantments(Map<Enchantment, Integer> incoming) {
            boolean changed = false;
            for (Map.Entry<Enchantment, Integer> entry : incoming.entrySet()) {
                changed |= mergeEnchantment(entry.getKey(), entry.getValue());
            }
            return changed;
        }

        private boolean mergeEnchantment(Enchantment enchantment, int level) {
            if (level > enchantments.getOrDefault(enchantment, 0) && !AppleEnchantments.isAppleSpecific(enchantment)) {
                enchantments.put(enchantment, level);
                return true;
            }
            return false;
        }

        public void writeEnchantments(CompoundTag tag) {
            ListTag list = new ListTag();
            enchantments.forEach((enchantment, level) -> {
                CompoundTag entry = new CompoundTag();
                entry.putString("id", BuiltInRegistries.ENCHANTMENT.getKey(enchantment).toString());
                entry.putInt("lvl", level);
                list.add(entry);
            });
            tag.put("Enchantments", list);
        }

        public static EnchantAbsorptionData readEnchantments(CompoundTag tag) {
            EnchantAbsorptionData data = new EnchantAbsorptionData();
            ListTag list = tag.getList("Enchantments", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                ResourceLocation id = ResourceLocation.tryParse(entry.getString("id"));
                int level = entry.contains("lvl") ? entry.getInt("lvl") : 1;
                if (id != null) {
                    BuiltInRegistries.ENCHANTMENT.getOptional(id).ifPresent(ench -> data.mergeEnchantment(ench, level));
                }
            }
            return data;
        }

        public Map<Enchantment, Integer> getEnchantments() {
            return enchantments;
        }
    }
}