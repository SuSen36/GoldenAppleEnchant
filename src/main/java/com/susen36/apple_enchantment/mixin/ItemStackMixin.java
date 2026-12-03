package com.susen36.apple_enchantment.mixin;

import com.google.common.collect.HashMultiset;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.susen36.apple_enchantment.effects.AbsorbedEquipment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.extensions.IForgeItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IForgeItemStack, AbsorbedEquipment {

    @Unique @Nullable
    private AbsorbedEquipment.View apple_enchantment$absorptionView;

    @Override
    public void setAbsorptionView(LivingEntity entity, MobEffectInstance effect, EquipmentSlot slot, @Nullable Map<Enchantment, Integer> levels) {
        AbsorbedEquipment.View view = this.apple_enchantment$absorptionView;
        if (levels == null) {
            this.apple_enchantment$absorptionView = null;
        } else if (view == null || view.wearer().get() != entity || view.effect().get() != effect
                || view.slot() != slot || !view.levels().equals(levels)) {
            this.apple_enchantment$absorptionView = new AbsorbedEquipment.View(new WeakReference<>(entity), new WeakReference<>(effect), slot, levels);
        }
    }

    @Override
    public int getEnchantmentLevel(Enchantment enchantment) {
        ItemStack stack = (ItemStack) (Object) this;
        int level = stack.getItem().getEnchantmentLevel(stack, enchantment);
        AbsorbedEquipment.View view = this.apple_enchantment$absorptionView;
        if (view != null && view.appliesTo(stack)) {
            level = Math.max(level, view.levels().getOrDefault(enchantment, 0));
        }
        return level;
    }

    @Override
    public Map<Enchantment, Integer> getAllEnchantments() {
        ItemStack stack = (ItemStack) (Object) this;
        Map<Enchantment, Integer> levels = stack.getItem().getAllEnchantments(stack);
        AbsorbedEquipment.View view = this.apple_enchantment$absorptionView;
        if (view != null && view.appliesTo(stack)) {
            levels = new LinkedHashMap<>(levels);
            for (Map.Entry<Enchantment, Integer> entry : view.levels().entrySet()) {
                levels.merge(entry.getKey(), entry.getValue(), Math::max);
            }
        }
        return levels;
    }

    @WrapOperation(method = "tagMatches", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;equals(Ljava/lang/Object;)Z", remap = false))
    private static boolean apple_enchantment$compareStackTags(CompoundTag left, Object right, Operation<Boolean> original, ItemStack first, ItemStack second) {
        return apple_enchantment$compareAppleTags(left, right, original, first, second);
    }

    @WrapOperation(method = "matches(Lnet/minecraft/world/item/ItemStack;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;equals(Ljava/lang/Object;)Z", remap = false))
    private boolean apple_enchantment$compareMatchingStacks(CompoundTag left, Object right, Operation<Boolean> original, ItemStack second) {
        return apple_enchantment$compareAppleTags(left, right, original, (ItemStack) (Object) this, second);
    }

    @Unique
    private static boolean apple_enchantment$compareAppleTags(CompoundTag left, Object right, Operation<Boolean> original, ItemStack first, ItemStack second) {
        if (first.is(Items.ENCHANTED_GOLDEN_APPLE) && second.is(Items.ENCHANTED_GOLDEN_APPLE) && right instanceof CompoundTag b) {
            right = apple_enchantment$alignEnchantmentOrder(left, b);
        }
        return original.call(left, right);
    }

    @Unique
    private static CompoundTag apple_enchantment$alignEnchantmentOrder(CompoundTag left, CompoundTag right) {
        if (left.get(ItemStack.TAG_ENCH) instanceof ListTag a && right.get(ItemStack.TAG_ENCH) instanceof ListTag b
                && a.size() > 1 && a.size() == b.size() && a.getElementType() == Tag.TAG_COMPOUND
                && !a.equals(b) && HashMultiset.create(a).equals(HashMultiset.create(b))) {
            // 只对齐顺序，保留重复条数和完整标签；后续仍由 Forge 检查物品能力。
            CompoundTag aligned = right.copy();
            aligned.put(ItemStack.TAG_ENCH, a.copy());
            return aligned;
        }
        return right;
    }
}
