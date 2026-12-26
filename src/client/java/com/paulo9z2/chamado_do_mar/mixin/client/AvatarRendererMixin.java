package com.paulo9z2.chamado_do_mar.mixin.client;

import com.paulo9z2.chamado_do_mar.client.ChamadoDoMarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
      at = @At("TAIL")
   )
   private void chamadoDoMar$customChargeWindUpThirdPerson(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
      if (entity != Minecraft.getInstance().player
         || !ChamadoDoMarClient.isCustomCharging()
         || entity.isUsingItem()) {
         return;
      }

      InteractionHand hand = ChamadoDoMarClient.getCustomChargeHand();
      ItemStack stack = entity.getItemInHand(hand);
      if (stack.isEmpty() || !stack.is(Items.TRIDENT)) {
         return;
      }

      state.isUsingItem = true;
      state.useItemHand = hand;
      state.ticksUsingItem = ChamadoDoMarClient.getCustomChargeTicks() + partialTick;

      HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
      if (arm == HumanoidArm.RIGHT) {
         state.rightArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
      } else {
         state.leftArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
      }
   }
}
