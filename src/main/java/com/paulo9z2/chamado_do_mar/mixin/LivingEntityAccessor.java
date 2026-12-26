package com.paulo9z2.chamado_do_mar.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
   @Accessor("autoSpinAttackTicks")
   void chamadoDoMar$setAutoSpinAttackTicks(int ticks);

   @Accessor("autoSpinAttackDmg")
   void chamadoDoMar$setAutoSpinAttackDmg(float dmg);

   @Accessor("autoSpinAttackItemStack")
   void chamadoDoMar$setAutoSpinAttackItemStack(ItemStack stack);

   @Invoker("setLivingEntityFlag")
   void chamadoDoMar$setLivingEntityFlag(int flag, boolean value);
}
