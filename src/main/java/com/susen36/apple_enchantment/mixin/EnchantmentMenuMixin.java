package com.susen36.apple_enchantment.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.susen36.apple_enchantment.Config;
import com.susen36.apple_enchantment.enchantment.AppleEnchanting;
import com.susen36.apple_enchantment.enchantment.AppleEnchantments;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin extends AbstractContainerMenu {
    private EnchantmentMenuMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("RETURN"))
    private void apple_enchantment$syncLimit(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        if (apple_enchantment$menu().getSlot(0) instanceof AppleEnchanting.TableInput input) {
            DataSlot limit = input.apple_enchantment$batchLimit();
            limit.set(Config.ENCHANT_ABSORPTION_MAX_LEVEL.get());
            this.addDataSlot(limit);
        }
    }

    @Unique private EnchantmentMenu apple_enchantment$menu() {
        return (EnchantmentMenu) (Object) this;
    }

    @Unique
    private boolean apple_enchantment$canRollAbsorption(ItemStack stack) {
        // 只有「附魔吸收」本身不占用附魔台机会；其他已写入的附魔按原版规则处理。
        ListTag stored = stack.getEnchantmentTags();
        return stack.getCount() <= AppleEnchanting.tableLimit(apple_enchantment$menu()) && stored.size() == 1
                && AppleEnchantments.ENCHANT_ABSORPTION.getId().equals(EnchantmentHelper.getEnchantmentId(stored.getCompound(0)));
    }

    @WrapOperation(method = "slotsChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEnchantable()Z"))
    private boolean apple_enchantment$allowAbsorption(ItemStack stack, Operation<Boolean> original) {
        if (AppleEnchanting.isAbsorptionApple(stack)) {
            if (!apple_enchantment$canRollAbsorption(stack)) {
                return false;
            }
            // 已确认只有「附魔吸收」：仅在判定副本上忽略它，不改槽内物品。
            ItemStack probe = stack.copy();
            probe.removeTagKey(ItemStack.TAG_ENCH);
            return original.call(probe);
        }
        return original.call(stack);
    }

    @WrapOperation(method = "getEnchantmentList", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;IZ)Ljava/util/List;"))
    private List<EnchantmentInstance> apple_enchantment$rollBook(RandomSource random, ItemStack stack, int power, boolean treasure, Operation<List<EnchantmentInstance>> original) {
        if (AppleEnchanting.isAbsorptionApple(stack)) {
            if (!apple_enchantment$canRollAbsorption(stack)) {
                return List.of();
            }
            List<EnchantmentInstance> roll = new ArrayList<>(original.call(random, new ItemStack(Items.BOOK), power, treasure));
            Collection<Enchantment> existing = EnchantmentHelper.getEnchantments(stack).keySet();
            roll.removeIf(entry -> !EnchantmentHelper.isEnchantmentCompatible(existing, entry.enchantment));
            return roll;
        }
        return original.call(random, stack, power, treasure);
    }

    @WrapOperation(method = "getEnchantmentList", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean apple_enchantment$trimLikeBook(ItemStack stack, Item book, Operation<Boolean> original) {
        return original.call(stack, book) || AppleEnchanting.isAbsorptionApple(stack);
    }

    // 原版用同一个费用值检查并扣除经验等级和青金石；书架决定的等级门槛另算。
    @ModifyVariable(method = "clickMenuButton", at = @At("STORE"), index = 5, require = 1)
    private int apple_enchantment$chargeBatch(int tier) {
        return AppleEnchanting.tableCost(apple_enchantment$menu(), tier);
    }

    @WrapOperation(method = "quickMoveStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copyWithCount(I)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack apple_enchantment$shiftIn(ItemStack stack, int count, Operation<ItemStack> original, @Share("moved") LocalIntRef moved) {
        if (AppleEnchanting.isAbsorptionApple(stack)) {
            count = Math.min(stack.getCount(), ((EnchantmentMenu) (Object) this).getSlot(0).getMaxStackSize(stack));
            moved.set(count);
        }
        return original.call(stack, count);
    }

    @WrapOperation(method = "quickMoveStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void apple_enchantment$shiftOut(ItemStack stack, int count, Operation<Void> original, @Share("moved") LocalIntRef moved) {
        original.call(stack, moved.get() > 0 ? moved.get() : count);
    }
}
