package com.paulo9z2.chamado_do_mar.mixin.client;

import com.paulo9z2.chamado_do_mar.client.ChamadoDoMarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IsUsingItem.class)
public class IsUsingItemMixin {
   @Inject(method = "get", at = @At("HEAD"), cancellable = true)
   private void chamadoDoMar$customChargeThrowingModel(
      ItemStack stack,
      ClientLevel level,
      LivingEntity entity,
      int seed,
      ItemDisplayContext displayContext,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (entity == null
         || entity != Minecraft.getInstance().player
         || !(entity instanceof Player player)
         || !ChamadoDoMarClient.isCustomCharging()
         || player.isUsingItem()
         || stack.isEmpty()
         || !stack.is(Items.TRIDENT)) {
         return;
      }

      boolean rightContext = displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
         || displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
      boolean leftContext = displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
         || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
      if (!rightContext && !leftContext) {
         return;
      }

      InteractionHand hand = ChamadoDoMarClient.getCustomChargeHand();
      HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
      if ((arm == HumanoidArm.RIGHT) != rightContext) {
         return;
      }

      ItemStack charged = player.getItemInHand(hand);
      if (!charged.isEmpty() && ItemStack.isSameItemSameComponents(stack, charged)) {
         cir.setReturnValue(true);
      }
   }
}
