package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.duck.ChamadoDoMarTrident;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class SentinelManager {
   private SentinelManager() {
   }

   public static void tickServer(MinecraftServer server) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (cfg.sentinelMode) {
         for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
               tickPlayer(player, cfg);
            }
         }
      }
   }

   private static void tickPlayer(ServerPlayer player, ChamadoDoMarConfig cfg) {
      ServerLevel level = player.level();
      if (cfg.sentinelAnchorMode) {
         tickPlayerAnchors(player, cfg, level);
      } else {
         Mob target = findNearestEnemy(level, player, cfg.sentinelRange);
         if (target != null) {
            int engaged = 0;

            for (Entity entity : level.getEntities(EntityTypes.TRIDENT, e -> e.getOwner() == player)) {
               if (engaged >= cfg.maxSentinelsPerPlayer) {
                  return;
               }

               if (entity instanceof ThrownTrident trident) {
                  ChamadoDoMarTrident ml = (ChamadoDoMarTrident)trident;
                  if (ml.manualLoyalty$canEngageSentinel()) {
                     ml.manualLoyalty$launchSentinelAttack(target);
                     engaged++;
                  }
               }
            }
         }
      }
   }

   private static void tickPlayerAnchors(ServerPlayer player, ChamadoDoMarConfig cfg, ServerLevel level) {
      int engaged = 0;

      for (Entity entity : level.getEntities(EntityTypes.TRIDENT, e -> e.getOwner() == player)) {
         if (engaged >= cfg.maxSentinelsPerPlayer) {
            return;
         }

         if (entity instanceof ThrownTrident trident) {
            ChamadoDoMarTrident ml = (ChamadoDoMarTrident)trident;
            if (ml.manualLoyalty$canEngageSentinel()) {
               Mob near = findNearestEnemy(level, player, trident.position(), cfg.sentinelAnchorRadius);
               if (near != null) {
                  ml.manualLoyalty$launchSentinelAttack(near);
                  engaged++;
               }
            }
         }
      }
   }

   public static Mob findNearestEnemy(ServerLevel level, Player player, int range) {
      return findNearestEnemy(level, player, player.position(), range);
   }

   public static Mob findNearestEnemy(ServerLevel level, Player player, Vec3 center, int range) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      Mob best = null;
      double bestDistSq = Double.MAX_VALUE;
      AABB scan = player.getBoundingBox().inflate(range).move(center.subtract(player.position()));

      for (Mob mob : level.getEntitiesOfClass(Mob.class, scan, e -> isEligibleTarget(cfg, e))) {
         double distSq = mob.distanceToSqr(center.x, center.y, center.z);
         if (distSq < bestDistSq && hasLineOfSight(level, player, mob)) {
            bestDistSq = distSq;
            best = mob;
         }
      }

      return best;
   }

   public static boolean isEligibleTarget(ChamadoDoMarConfig cfg, Mob mob) {
      return mob instanceof Enemy && mob.isAlive() && !mob.isRemoved() && ml$passesFilter(cfg, mob);
   }

   private static boolean ml$passesFilter(ChamadoDoMarConfig cfg, Mob mob) {
      if (cfg.autoKillMobFilter != null && !cfg.autoKillMobFilter.isEmpty()) {
         String id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
         return cfg.autoKillMobFilter.contains(id);
      } else {
         return true;
      }
   }

   private static boolean hasLineOfSight(ServerLevel level, Player player, Mob mob) {
      Vec3 from = player.getEyePosition();
      Vec3 to = mob.position().add(0.0, mob.getBbHeight() * 0.5, 0.0);
      ClipContext ctx = new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, player);
      return level.clip(ctx).getType() == Type.MISS;
   }
}
