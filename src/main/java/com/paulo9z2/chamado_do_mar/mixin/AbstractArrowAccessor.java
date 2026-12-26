package com.paulo9z2.chamado_do_mar.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
   @Invoker("isInGround")
   boolean manualLoyalty$isInGround();

   @Invoker("setInGround")
   void manualLoyalty$setInGround(boolean var1);

   @Accessor("inGroundTime")
   int manualLoyalty$getInGroundTime();

   @Accessor("inGroundTime")
   void manualLoyalty$setInGroundTime(int var1);

   @Invoker("tryPickup")
   boolean manualLoyalty$tryPickup(Player var1);
}
