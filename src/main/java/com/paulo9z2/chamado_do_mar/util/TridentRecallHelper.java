package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.duck.ChamadoDoMarTrident;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;

public class TridentRecallHelper {
   private static final Set<Relative> NOTHING_RELATIVE = Set.of();

   public static void recallPlayerTridents(ServerPlayer player) {
      ServerLevel current = player.level();
      recallInLevel(player, current);
      if (ChamadoDoMarConfig.get().crossDimensionalRecall) {
         for (ServerLevel level : current.getServer().getAllLevels()) {
            if (level != current) {
               recallInLevel(player, level);
            }
         }
      }
   }

   public static boolean hasWaitingTridents(ServerPlayer player) {
      for (Entity entity : player.level().getAllEntities()) {
         if (entity instanceof ThrownTrident trident && trident.getOwner() == player && ((ChamadoDoMarTrident)trident).manualLoyalty$isWaiting()) {
            return true;
         }
      }

      return false;
   }

   private static void recallInLevel(ServerPlayer player, ServerLevel level) {
      boolean crossDimension = level != player.level();
      List<ThrownTrident> owned = new ArrayList<>();

      for (Entity entity : level.getAllEntities()) {
         if (entity instanceof ThrownTrident trident && trident.getOwner() == player) {
            owned.add(trident);
         }
      }

      for (ThrownTrident trident : owned) {
         if (crossDimension) {
            teleportToPlayer(player, trident);
         }

         ((ChamadoDoMarTrident)trident).manualLoyalty$recall();
         if (ChamadoDoMarConfig.get().recallLightning) {
            ChannelingHelper.strike((ServerLevel)trident.level(), trident.position(), player, !ChamadoDoMarConfig.get().recallLightningDamage);
         }

         ((ServerLevel)trident.level())
            .sendParticles(ParticleTypes.ELECTRIC_SPARK, trident.getX(), trident.getY() + 0.3, trident.getZ(), 24, 0.35, 0.35, 0.35, 0.15);
         ((ServerLevel)trident.level()).sendParticles(ParticleTypes.END_ROD, trident.getX(), trident.getY() + 0.5, trident.getZ(), 6, 0.25, 0.25, 0.25, 0.02);
      }
   }

   private static void teleportToPlayer(ServerPlayer player, ThrownTrident trident) {
      BlockPos feet = player.blockPosition();

      for (int rise = 1; rise <= 4; rise++) {
         BlockPos candidate = feet.above(rise);
         if (player.level().getBlockState(candidate).getCollisionShape(player.level(), candidate).isEmpty()
            && player.level().getBlockState(candidate.above()).getCollisionShape(player.level(), candidate.above()).isEmpty()) {
            feet = candidate;
            break;
         }
      }

      trident.teleportTo(player.level(), feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, NOTHING_RELATIVE, trident.getYRot(), trident.getXRot(), true);
   }
}
