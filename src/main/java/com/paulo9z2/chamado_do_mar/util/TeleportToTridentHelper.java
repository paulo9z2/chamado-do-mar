package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TeleportToTridentHelper {
   private static final Set<Relative> NOTHING_RELATIVE = Set.of();
   private static final int MAX_RISE = 4;

   private TeleportToTridentHelper() {
   }

   public static void teleportToNearestTrident(ServerPlayer player) {
      ThrownTrident target = findTrident(player);
      if (target == null) {
         msg(player, "chamado_do_mar.msg.tp.no_trident");
      } else {
         ServerLevel destination = (ServerLevel)target.level();
         boolean crossDimension = destination != player.level();
         if (crossDimension && isInsideNetherPortal(destination, target) && !ChamadoDoMarConfig.get().teleportInNetherPortal) {
            msg(player, "chamado_do_mar.msg.tp.portal_blocked");
         } else {
            String distance = formatDistance(Math.sqrt(target.distanceToSqr(player)));
            String dimension = destination.dimension().identifier().toString();
            BlockPos feet = freeSpotAbove(destination, target.blockPosition());
            boolean ok = player.teleportTo(
               destination, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, NOTHING_RELATIVE, player.getYRot(), player.getXRot(), true
            );
            if (!ok) {
               msg(player, "chamado_do_mar.msg.tp.failed");
            } else {
               msg(player, "chamado_do_mar.msg.tp.done", distance, dimension);
            }
         }
      }
   }

   private static ThrownTrident findTrident(ServerPlayer player) {
      ServerLevel origin = player.level();
      ThrownTrident best = null;
      boolean bestSameDimension = false;
      double bestDistanceSq = Double.MAX_VALUE;

      for (ServerLevel level : origin.getServer().getAllLevels()) {
         for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ThrownTrident trident && trident.getOwner() == player) {
               boolean sameDimension = level == origin;
               double distanceSq = trident.distanceToSqr(player);
               boolean better = best == null || sameDimension && !bestSameDimension || sameDimension == bestSameDimension && distanceSq < bestDistanceSq;
               if (better) {
                  best = trident;
                  bestSameDimension = sameDimension;
                  bestDistanceSq = distanceSq;
               }
            }
         }
      }

      return best;
   }

   private static boolean isInsideNetherPortal(ServerLevel level, Entity entity) {
      BlockState state = level.getBlockState(entity.blockPosition());
      return state.getBlock() == Blocks.NETHER_PORTAL;
   }

   private static BlockPos freeSpotAbove(ServerLevel level, BlockPos tridentPos) {
      for (int rise = 0; rise <= 4; rise++) {
         BlockPos candidate = tridentPos.above(rise);
         if (isFree(level, candidate) && isFree(level, candidate.above())) {
            return candidate;
         }
      }

      return tridentPos.above();
   }

   private static boolean isFree(ServerLevel level, BlockPos pos) {
      VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
      return shape.isEmpty();
   }

   private static String formatDistance(double blocks) {
      return blocks >= 1000.0 ? String.format(Locale.ROOT, "%.1fkm", blocks / 1000.0) : String.format(Locale.ROOT, "%.0fm", blocks);
   }

   private static void msg(ServerPlayer player, String key, Object... args) {
      player.sendSystemMessage(Component.translatable(key, args));
   }
}
