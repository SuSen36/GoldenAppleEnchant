package com.susen36.apple_enchantment.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.util.Pair;
import com.susen36.apple_enchantment.AppleEnchantment;
import com.susen36.apple_enchantment.effects.AppleMobEffects;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect.EnchantAbsorptionData;
import com.susen36.apple_enchantment.enchantment.AppleEnchantments;
import net.minecraft.advancements.Advancement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.extensions.IForgeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(value = Item.class)
public abstract class ItemMixin implements IForgeItem {

    @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true)
    private void onInventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected, CallbackInfo ci) {
        if (!level.isClientSide) {
            Container container = null;

            if (entity instanceof Player player) {
                container = player.getInventory();
            } else if (entity instanceof Container entityContainer) {
                container = entityContainer;
            }

            if (container != null && stack.getItem() == Items.GOLDEN_APPLE
                    && stack.getEnchantmentLevel(AppleEnchantments.INFUSING.get()) > 0) {

                ItemStack itemStack = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, stack.getCount());

                // 转化时保留除「注魔」以外的附魔。
                if (stack.hasTag() && stack.getTag() != null && stack.getTag().contains("Enchantments", 9)) {
                    String infusingId = EnchantmentHelper.getEnchantmentId(AppleEnchantments.INFUSING.get()).toString();
                    ListTag filteredList = stack.getTag().getList("Enchantments", 10).stream()
                            .map(nbt -> (CompoundTag) nbt)
                            .filter(tag -> !tag.getString("id").equals(infusingId))
                            .collect(ListTag::new, ListTag::add, ListTag::addAll);
                    if (!filteredList.isEmpty()) {
                        itemStack.getOrCreateTag().put("Enchantments", filteredList);
                    }
                }

                if (stack.hasCustomHoverName()) {
                    itemStack.setHoverName(stack.getHoverName());
                }
                container.setItem(slotId, itemStack);

                if (entity instanceof ServerPlayer player) {
                    ResourceLocation advId = ResourceLocation.fromNamespaceAndPath(AppleEnchantment.MODID, "aura_of_gold");
                    Advancement advancement = player.getServer().getAdvancements().getAdvancement(advId);

                    if (advancement != null) {
                        player.getAdvancements().award(advancement, "requirement");
                    }
                }

                ci.cancel();
            }
        }
    }

    @ModifyReturnValue(method = "isEnchantable", at = @At("RETURN"))
    private boolean apple_enchantment$allowApples(boolean original, ItemStack stack) {
        return original || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
    }

    @ModifyReturnValue(method = "getEnchantmentValue", at = @At("RETURN"))
    private int apple_enchantment$defaultAppleValue(int original) {
        Item item = (Item) (Object) this;
        return original == 0 && (item == Items.GOLDEN_APPLE || item == Items.ENCHANTED_GOLDEN_APPLE) ? 8 : original;
    }

    @Override
    @Nullable
    public FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
        FoodProperties original = IForgeItem.super.getFoodProperties(stack, entity);
        if (original == null) return null;

        int bountifulLevel = stack.getEnchantmentLevel(AppleEnchantments.BOUNTIFUL.get());
        int energeticLevel = stack.getEnchantmentLevel(AppleEnchantments.ENERGETIC.get());
        int glintLevel = stack.getEnchantmentLevel(AppleEnchantments.GLINT.get());
        int baneOfEdenLevel = stack.getEnchantmentLevel(AppleEnchantments.BANE_OF_EDEN.get());
        int ampLevel = stack.getEnchantmentLevel(AppleEnchantments.AMPLIFICATION.get());
        int infusingLevel = stack.getEnchantmentLevel(AppleEnchantments.INFUSING.get());
        int absorptionLevel = stack.getEnchantmentLevel(AppleEnchantments.ENCHANT_ABSORPTION.get());

        if (bountifulLevel <= 0 && energeticLevel <= 0 && glintLevel <= 0 && baneOfEdenLevel <= 0 && ampLevel <= 0 && infusingLevel <= 0 && absorptionLevel <= 0) {
            return original;
        }

        int finalNutrition = original.getNutrition();
        float finalSaturation = original.getSaturationModifier();

        // 丰食：营养值增加 3 + 2 × 附魔等级；饱和度系数单独计算，最高为 1。
        if (bountifulLevel > 0) {
            finalNutrition += 3 + bountifulLevel * 2;
            finalSaturation = Math.min(1.0F, finalSaturation + (0.3F + bountifulLevel * 0.2F));
        }

        List<Pair<MobEffectInstance, Float>> effects = new ArrayList<>(original.getEffects());

        // 精力充沛：力量的显示等级等于附魔等级；速度和急迫均为 I 级。
        if (energeticLevel > 0) {
            effects.add(Pair.of(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 6000, energeticLevel-1), 1.0F));
            effects.add(Pair.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 500, 0), 1.0F));
            effects.add(Pair.of(new MobEffectInstance(MobEffects.DIG_SPEED, 4000, 0), 1.0F));
        }

        // 金闪闪：夜视以 5 分钟为基数，每级延长基数的 25%；发光的基础时长为 460 刻。
        if (glintLevel > 0) {
            int nvDuration = (int) (6000 * (1.0 + 0.25 * glintLevel));
            effects.add(Pair.of(new MobEffectInstance(MobEffects.NIGHT_VISION, nvDuration, 0), 1.0F));
            effects.add(Pair.of(new MobEffectInstance(MobEffects.GLOWING, 460, glintLevel - 1), 1.0F));
        }

        // 伊甸园之殇 负面诅咒，附加饥饿和反胃效果
        if (baneOfEdenLevel > 0) {
            effects.add(Pair.of(new MobEffectInstance(MobEffects.HUNGER, 460, baneOfEdenLevel + 1), 1.0F));
            effects.add(Pair.of(new MobEffectInstance(MobEffects.CONFUSION, 260, 0), 1.0F));
        }

        // 充分吸收：此时已有的食用效果每级延长基础时长的 20%，每两级提高一级强度；不影响随后添加的附魔吸收效果。
        if (ampLevel > 0) {
            effects = effects.stream()
                    .map(pair -> {
                        MobEffectInstance effect = pair.getFirst();
                        int newDuration = (int) (effect.getDuration() * (1.0 + 0.2 * ampLevel));
                        int newAmplifier = (int) Math.min(255, effect.getAmplifier() + ampLevel * 0.5F);
                        MobEffectInstance enhanced = new MobEffectInstance(
                                effect.getEffect(), newDuration, newAmplifier,
                                effect.isAmbient(), effect.isVisible()
                        );
                        return Pair.of(enhanced, pair.getSecond());
                    })
                    .collect(java.util.stream.Collectors.toList());
        }

        if (absorptionLevel > 0) {
            Map<Enchantment, Integer> allEnchantments = EnchantmentHelper.getEnchantments(stack);
            if (!allEnchantments.isEmpty()) {
                MobEffectInstance absorption = new MobEffectInstance(
                        AppleMobEffects.ENCHANT_ABSORPTION.get(),
                        6000,
                        absorptionLevel - 1
                );
                if (absorption.getFactorData().orElse(null) instanceof EnchantAbsorptionData data) {
                    data.mergeEnchantments(allEnchantments);
                }
                effects.add(Pair.of(absorption, 1.0F));
            }
        }
        return new FoodProperties(
                finalNutrition,
                finalSaturation,
                original.isMeat(),
                original.canAlwaysEat(),
                original.isFastFood(),
                effects
        );
    }
}
