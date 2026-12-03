package com.susen36.apple_enchantment.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.susen36.apple_enchantment.enchantment.AppleEnchanting;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantingPriceMixin {
    @ModifyVariable(method = "render", at = @At("STORE"), index = 11, require = 1)
    private int apple_enchantment$tooltipCost(int tier) {
        return AppleEnchanting.tableCost(((EnchantmentScreen) (Object) this).getMenu(), tier);
    }

    @WrapOperation(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/EnchantmentMenu;getGoldCount()I"), require = 1)
    private int apple_enchantment$affordableTier(EnchantmentMenu menu, Operation<Integer> original) {
        int fuel = original.call(menu);
        ItemStack stack = menu.getSlot(0).getItem();
        if (AppleEnchanting.isAbsorptionApple(stack)) {
            // 原版绘制按钮时用这个值与档位（1 至 3）比较，因此返回现有青金石能支付的最高档位。
            int limit = AppleEnchanting.tableLimit(menu);
            int tier = menu.costs.length;
            while (tier > 0 && AppleEnchanting.tableCost(tier, stack.getCount(), limit) > fuel) {
                --tier;
            }
            return tier;
        }
        return fuel;
    }
}
