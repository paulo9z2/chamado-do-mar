package com.paulo9z2.chamado_do_mar.mixin.client;

import com.paulo9z2.chamado_do_mar.client.ChamadoDoMarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItems.class)
public class FirstPersonHandsAndItemsMixin {
   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void chamadoDoMar$customChargeWindUpFirstPerson(
      LocalPlayer player, float partialTick, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci
   ) {
      if (player != Minecraft.getInstance().player
         || !ChamadoDoMarClient.isCustomCharging()
         || player.isUsingItem()) {
         return;
      }

      InteractionHand hand = ChamadoDoMarClient.getCustomChargeHand();
      ItemStack stack = hand == InteractionHand.MAIN_HAND ? state.mainHandItem : state.offHandItem;
      if (stack == null || stack.isEmpty() || !stack.is(Items.TRIDENT)) {
         return;
      }

      int duration = Math.max(1, stack.getUseDuration(player));
      state.useItemRemainingTicks = Math.max(1, duration - ChamadoDoMarClient.getCustomChargeTicks());
   }
}
