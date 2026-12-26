package com.paulo9z2.chamado_do_mar.mixin;

import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ThrownTrident.class)
public interface TridentAccessor {
   @Accessor("dealtDamage")
   void manualLoyalty$setDealtDamage(boolean var1);

   @Accessor("dealtDamage")
   boolean manualLoyalty$getDealtDamage();

   @Invoker("onHitEntity")
   void manualLoyalty$invokeOnHitEntity(EntityHitResult var1);
}
