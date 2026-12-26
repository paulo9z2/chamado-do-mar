package com.paulo9z2.chamado_do_mar.mixin;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
   @Inject(method = "getTridentSpinAttackStrength", at = @At("RETURN"), cancellable = true)
   private static void manualLoyalty$riptidePower(ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Float> cir) {
      double multiplier = ChamadoDoMarConfig.get().riptidePowerMultiplier;
      if (multiplier != 1.0) {
         cir.setReturnValue((float)(cir.getReturnValueF() * multiplier));
      }
   }
}
