package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.duck.ChamadoDoMarTrident;
import com.paulo9z2.chamado_do_mar.mixin.TridentAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.Vec3;

public final class TridentBoostManager {
   private static final Map<UUID, Integer> CLICKS = new HashMap<>();
   private static final Map<UUID, Long> LAST_CLICK = new HashMap<>();

   private TridentBoostManager() {
   }

   public static void boost(ServerPlayer player) {
      if (ChamadoDoMarConfig.get().tridentBoost) {
         ThrownTrident target = findFlyingTrident(player);
         if (target != null) {
            UUID id = target.getUUID();
            int clicks = Math.min(CLICKS.getOrDefault(id, 0) + 1, ChamadoDoMarConfig.get().boostMaxClicks);
            CLICKS.put(id, clicks);
            LAST_CLICK.put(id, player.level().getGameTime());
         }
      }
   }

   public static void tickBoost(ThrownTrident trident, ServerLevel level) {
      tickDecay(trident, level);
      UUID id = trident.getUUID();
      int clicks = CLICKS.getOrDefault(id, 0);
      if (clicks > 0) {
         Vec3 delta = trident.getDeltaMovement();
         double speed = delta.length();
         if (!(speed < 0.01)) {
            double target = targetSpeed(clicks);
            Entity owner = trident.getOwner();
            boolean returning = !((ChamadoDoMarTrident)trident).manualLoyalty$isWaiting() && ((TridentAccessor)trident).manualLoyalty$getDealtDamage();
            if (returning && owner != null && owner.level() == trident.level()) {
               double dist = trident.position().distanceTo(owner.getEyePosition());
               double ramp = Math.min(target, Math.max(0.15, dist * 0.5));
               trident.setDeltaMovement(delta.normalize().scale(ramp));
            } else if (!(target <= speed)) {
               trident.setDeltaMovement(delta.normalize().scale(target));
            }
         }
      }
   }

   private static void tickDecay(ThrownTrident trident, ServerLevel level) {
      UUID id = trident.getUUID();
      int clicks = CLICKS.getOrDefault(id, 0);
      if (clicks != 0) {
         long last = LAST_CLICK.getOrDefault(id, 0L);
         long elapsed = level.getGameTime() - last;
         if (elapsed >= 40L) {
            int lost = (int)(elapsed / 40L);
            int now = Math.max(0, clicks - lost);
            if (now == 0) {
               CLICKS.remove(id);
               LAST_CLICK.remove(id);
            } else {
               CLICKS.put(id, now);
               LAST_CLICK.put(id, last + lost * 40L);
            }
         }
      }
   }

   public static void forget(UUID tridentId) {
      CLICKS.remove(tridentId);
      LAST_CLICK.remove(tridentId);
   }

   private static ThrownTrident findFlyingTrident(ServerPlayer player) {
      ThrownTrident best = null;
      double bestDist = Double.MAX_VALUE;

      for (Entity entity : player.level().getAllEntities()) {
         if (entity instanceof ThrownTrident trident && trident.getOwner() == player && trident.getDeltaMovement().lengthSqr() > 0.02 && !trident.isRemoved()) {
            double dist = trident.distanceToSqr(player);
            if (dist < bestDist) {
               bestDist = dist;
               best = trident;
            }
         }
      }

      return best;
   }

   private static double multiplierOf(int clicks) {
      return clicks <= 0 ? 1.0 : Math.min(1.3 + (clicks - 1) * 0.35, 4.0);
   }

   private static double targetSpeed(int clicks) {
      return Math.min(0.9 + 0.35 * clicks, 3.0);
   }

   public static void clear() {
      CLICKS.clear();
      LAST_CLICK.clear();
   }
}
