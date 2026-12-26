package com.paulo9z2.chamado_do_mar.mixin;

import com.paulo9z2.chamado_do_mar.util.TridentFlightManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @Inject(method = "checkAutoSpinAttack", at = @At("HEAD"), cancellable = true)
   private void chamadoDoMar$skipSpinCollisionDuringFlight(AABB oldBox, AABB newBox, CallbackInfo ci) {
      if ((Object)this instanceof ServerPlayer player && TridentFlightManager.isFlying(player)) {
         ci.cancel();
      }
   }

   @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
   private void chamadoDoMar$cancelFlightFallDamage(double fallDistance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof ServerPlayer player && TridentFlightManager.shouldCancelFallDamage(player)) {
         cir.setReturnValue(false);
      }
   }
}
