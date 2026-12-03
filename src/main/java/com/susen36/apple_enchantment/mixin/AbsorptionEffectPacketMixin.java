package com.susen36.apple_enchantment.mixin;

import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect;
import com.susen36.apple_enchantment.effects.EnchantAbsorptionEffect.EnchantAbsorptionData;
import io.netty.handler.codec.EncoderException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.world.effect.MobEffectInstance.FactorData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientboundUpdateMobEffectPacket.class)
public abstract class AbsorptionEffectPacketMixin {
    @ModifyArg(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeNullable(Ljava/lang/Object;Lnet/minecraft/network/FriendlyByteBuf$Writer;)V"), index = 1)
    private FriendlyByteBuf.Writer<FactorData> appleEnchantment$writeDetails(FriendlyByteBuf.Writer<FactorData> original) {
        if (((ClientboundUpdateMobEffectPacket) (Object) this).getEffect() instanceof EnchantAbsorptionEffect) {
            return (buffer, factor) -> {
                if (factor instanceof EnchantAbsorptionData data) {
                    CompoundTag tag = (CompoundTag) FactorData.CODEC.encodeStart(NbtOps.INSTANCE, factor)
                            .getOrThrow(false, message -> {
                                throw new EncoderException(message);
                            });
                    data.writeEnchantments(tag);
                    buffer.writeNbt(tag);
                } else {
                    original.accept(buffer, factor);
                }
            };
        }
        return original;
    }

    @ModifyArg(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;readNullable(Lnet/minecraft/network/FriendlyByteBuf$Reader;)Ljava/lang/Object;"), index = 0)
    private FriendlyByteBuf.Reader<FactorData> appleEnchantment$readDetails(FriendlyByteBuf.Reader<FactorData> original) {
        if (((ClientboundUpdateMobEffectPacket) (Object) this).getEffect() instanceof EnchantAbsorptionEffect) {
            return buffer -> EnchantAbsorptionData.readEnchantments(buffer.readWithCodec(CompoundTag.CODEC));
        }
        return original;
    }
}