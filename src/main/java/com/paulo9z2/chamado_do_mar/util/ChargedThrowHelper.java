package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class ChargedThrowHelper {
   public static final int CHARGE_LEVELS = 4;

   private ChargedThrowHelper() {
   }

   public static double computeRmbCharge(int ticksHeld, ChamadoDoMarConfig cfg) {
      return computeCharge(ticksHeld - TridentItem.THROW_THRESHOLD_TIME, cfg);
   }

   public static double computeCharge(int chargeTicks, ChamadoDoMarConfig cfg) {
      if (!cfg.chargedThrow || chargeTicks <= 0 || cfg.chargedThrowMaxChargeTicks <= 0) {
         return 0.0;
      }

      double scaled = chargeTicks * cfg.chargedThrowChargeSpeed;
      return Math.clamp(scaled / cfg.chargedThrowMaxChargeTicks, 0.0, 1.0);
   }

   public static float computeVelocity(double charge, ChamadoDoMarConfig cfg) {
      double c = Math.clamp(charge, 0.0, 1.0);
      double multiplier = 1.0 + (cfg.chargedThrowMaxForceMultiplier - 1.0) * c;
      return (float)(TridentItem.PROJECTILE_SHOOT_POWER * multiplier);
   }

   public static float computeInaccuracy(double charge, ChamadoDoMarConfig cfg) {
      double c = Math.clamp(charge, 0.0, 1.0);
      double chargeLevel = c * CHARGE_LEVELS;
      return (float)Math.max(0.0, 1.0 - chargeLevel * cfg.chargedThrowSpreadReduction);
   }

   public static boolean canChargeTrident(ItemStack stack, Player player) {
      return !stack.isEmpty()
         && stack.is(Items.TRIDENT)
         && !player.isPassenger()
         && !stack.nextDamageWillBreak()
         && EnchantmentHelper.getTridentSpinAttackStrength(stack, player) <= 0.0F;
   }

   public static InteractionHand findThrowableTridentHand(Player player) {
      if (canChargeTrident(player.getMainHandItem(), player)) {
         return InteractionHand.MAIN_HAND;
      }
      if (canChargeTrident(player.getOffhandItem(), player)) {
         return InteractionHand.OFF_HAND;
      }
      return null;
   }
}
