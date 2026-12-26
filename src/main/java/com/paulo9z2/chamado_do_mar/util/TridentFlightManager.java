package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.duck.ChamadoDoMarTrident;
import com.paulo9z2.chamado_do_mar.mixin.AbstractArrowAccessor;
import com.paulo9z2.chamado_do_mar.mixin.LivingEntityAccessor;
import com.paulo9z2.chamado_do_mar.mixin.TridentAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class TridentFlightManager {
   private static final int SPIN_ATTACK_FLAG = 4;
   // Ganho do seguimento: fracao do erro de posicao corrigida por tick (abaixo de 1 = sem overshoot).
   private static final double FOLLOW_GAIN = 0.35;
   // Compensa a gravidade que o cliente aplica entre dois ticks do servidor.
   private static final double GRAVITY_COMPENSATION = 0.08;
   private static final double MAX_FOLLOW_SPEED = 6.0;
   // Ticks preso numa parede antes de encerrar o voo (evita jogador empurrando bloco).
   private static final int STALL_TICKS_LIMIT = 10;
   // Validade da imunidade de queda do primeiro pouso (em ticks de jogo).
   private static final int FALL_IMMUNITY_TICKS = 200;

   private static final Set<UUID> FLIGHT_KEY_HELD = new HashSet<>();
   private static final Map<UUID, FlightSession> ACTIVE_FLIGHTS = new HashMap<>();
   private static final Map<UUID, UUID> TRIDENT_TO_PLAYER = new HashMap<>();
   private static final Map<UUID, FallImmunity> PENDING_FALL_IMMUNITY = new HashMap<>();

   private TridentFlightManager() {
   }

   public static void setFlightKeyHeld(ServerPlayer player, boolean held) {
      if (held && ChamadoDoMarConfig.get().tridentFlight && player.isAlive() && !player.isSpectator()) {
         FLIGHT_KEY_HELD.add(player.getUUID());
      } else {
         FLIGHT_KEY_HELD.remove(player.getUUID());
      }
   }

   public static boolean isFlying(Entity entity) {
      return ACTIVE_FLIGHTS.containsKey(entity.getUUID());
   }

   public static boolean isActiveFlightTrident(ThrownTrident trident) {
      if (trident == null) {
         return false;
      }
      UUID playerId = TRIDENT_TO_PLAYER.get(trident.getUUID());
      return playerId != null && ACTIVE_FLIGHTS.containsKey(playerId);
   }

   public static void tryStartFlight(ServerPlayer player, ThrownTrident trident) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!cfg.tridentFlight || !FLIGHT_KEY_HELD.contains(player.getUUID())) {
         return;
      }
      if (!player.isAlive()
         || player.isSpectator()
         || player.isPassenger()
         || player.isFallFlying()
         || player.getAbilities().flying) {
         return;
      }
      if (trident == null
         || trident.isRemoved()
         || !trident.isAlive()
         || trident.level() != player.level()
         || trident.getOwner() != player) {
         return;
      }

      if (ACTIVE_FLIGHTS.containsKey(player.getUUID())) {
         endFlight(player, false);
      }

      PENDING_FALL_IMMUNITY.remove(player.getUUID());
      FlightSession session = new FlightSession(
         trident.getUUID(),
         player.level().dimension(),
         cfg.tridentFlightMaxDurationTicks,
         cfg.tridentFlightFollowDistance,
         player.position()
      );
      ACTIVE_FLIGHTS.put(player.getUUID(), session);
      TRIDENT_TO_PLAYER.put(trident.getUUID(), player.getUUID());

      player.resetFallDistance();
      player.startAutoSpinAttack(session.maxDurationTicks, 0.0F, ItemStack.EMPTY);
      player.connection.resetFlyingTicks();

      Vec3 initialVel = trident.getDeltaMovement();
      if (initialVel.lengthSqr() > 1.0e-4) {
         applyVelocity(player, initialVel);
      }
   }

   public static boolean shouldCancelFallDamage(LivingEntity entity) {
      UUID id = entity.getUUID();
      if (ACTIVE_FLIGHTS.containsKey(id)) {
         entity.resetFallDistance();
         return true;
      }

      FallImmunity immunity = PENDING_FALL_IMMUNITY.get(id);
      if (immunity == null) {
         return false;
      }
      if (!(entity.level() instanceof ServerLevel level)
         || !level.dimension().equals(immunity.dimension())
         || level.getGameTime() > immunity.expiresAtGameTime()) {
         PENDING_FALL_IMMUNITY.remove(id);
         return false;
      }

      PENDING_FALL_IMMUNITY.remove(id);
      entity.resetFallDistance();
      return true;
   }

   public static void endFlightByTrident(ThrownTrident trident) {
      if (trident == null || !(trident.level() instanceof ServerLevel level)) {
         return;
      }
      UUID playerId = TRIDENT_TO_PLAYER.get(trident.getUUID());
      if (playerId == null) {
         return;
      }
      ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerId);
      if (player != null) {
         endFlight(player, true);
      } else {
         ACTIVE_FLIGHTS.remove(playerId);
         TRIDENT_TO_PLAYER.remove(trident.getUUID());
         PENDING_FALL_IMMUNITY.remove(playerId);
      }
   }

   public static void endFlight(ServerPlayer player, boolean grantLandingImmunity) {
      UUID playerId = player.getUUID();
      FlightSession session = ACTIVE_FLIGHTS.remove(playerId);
      if (session == null) {
         return;
      }

      TRIDENT_TO_PLAYER.remove(session.tridentId);
      clearSpinAnimation(player);
      player.resetFallDistance();
      player.connection.resetFlyingTicks();

      if (grantLandingImmunity
         && player.level().dimension().equals(session.dimension)
         && player.isAlive()
         && !player.isSpectator()
         && !player.onGround()
         && !player.isInWater()
         && !player.onClimbable()
         && !player.getAbilities().flying
         && !player.isFallFlying()) {
         PENDING_FALL_IMMUNITY.put(
            playerId,
            new FallImmunity(player.level().dimension(), player.level().getGameTime() + FALL_IMMUNITY_TICKS)
         );
      } else {
         PENDING_FALL_IMMUNITY.remove(playerId);
      }
   }

   public static void onDisconnect(UUID playerId) {
      FLIGHT_KEY_HELD.remove(playerId);
      PENDING_FALL_IMMUNITY.remove(playerId);
      FlightSession session = ACTIVE_FLIGHTS.remove(playerId);
      if (session != null) {
         TRIDENT_TO_PLAYER.remove(session.tridentId);
      }
   }

   public static void tickServer(MinecraftServer server) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!FLIGHT_KEY_HELD.isEmpty()) {
         FLIGHT_KEY_HELD.removeIf(id -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            return player == null || !player.isAlive() || player.isSpectator() || !cfg.tridentFlight;
         });
      }

      if (!ACTIVE_FLIGHTS.isEmpty()) {
         List<UUID> playerIds = new ArrayList<>(ACTIVE_FLIGHTS.keySet());
         for (UUID playerId : playerIds) {
            FlightSession session = ACTIVE_FLIGHTS.get(playerId);
            if (session == null) {
               continue;
            }

            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null) {
               ACTIVE_FLIGHTS.remove(playerId);
               TRIDENT_TO_PLAYER.remove(session.tridentId);
               PENDING_FALL_IMMUNITY.remove(playerId);
               continue;
            }

            boolean sameDim = player.level().dimension().equals(session.dimension);
            if (!sameDim || !player.isAlive() || player.isSpectator() || player.isPassenger()) {
               endFlight(player, false);
               continue;
            }

            if (!cfg.tridentFlight) {
               endFlight(player, true);
               continue;
            }

            if (player.isFallFlying() || player.getAbilities().flying) {
               endFlight(player, false);
               continue;
            }

            session.ticksElapsed++;
            if (session.ticksElapsed > session.maxDurationTicks) {
               endFlight(player, true);
               continue;
            }

            if (!(player.level() instanceof ServerLevel serverLevel)) {
               endFlight(player, false);
               continue;
            }

            Entity entity = serverLevel.getEntity(session.tridentId);
            if (!(entity instanceof ThrownTrident trident) || trident.isRemoved() || !trident.isAlive() || trident.level() != serverLevel) {
               endFlight(player, true);
               continue;
            }

            if (((AbstractArrowAccessor)trident).manualLoyalty$isInGround()
               || ((TridentAccessor)trident).manualLoyalty$getDealtDamage()
               || !((ChamadoDoMarTrident)trident).manualLoyalty$isWaiting()) {
               endFlight(player, true);
               continue;
            }

            double distance = player.position().distanceTo(trident.position());
            if (distance > Math.max(session.followDistance + 8.0, 10.0)) {
               endFlight(player, true);
               continue;
            }

            if (player.horizontalCollision && distance > session.followDistance + 3.0) {
               endFlight(player, true);
               continue;
            }

            player.resetFallDistance();
            player.connection.resetFlyingTicks();

            Vec3 tridentPos = trident.position();
            Vec3 tridentVel = trident.getDeltaMovement();
            double tridentSpeed = tridentVel.length();
            Vec3 dir = tridentVel.lengthSqr() > 1.0e-4 ? tridentVel.normalize() : player.getLookAngle();
            Vec3 target = tridentPos.subtract(dir.scale(session.followDistance)).add(0.0, -player.getBbHeight() * 0.5, 0.0);

            Vec3 desiredVel = tridentVel.add(target.subtract(player.position()).scale(FOLLOW_GAIN));
            if (!player.onGround()) {
               desiredVel = desiredVel.add(0.0, GRAVITY_COMPENSATION, 0.0);
            }
            // Teto/bloco acima: nao empurrar para cima contra a colisao (evita trepidacao vertical).
            if (player.verticalCollision && !player.onGround() && desiredVel.y > 0.0) {
               desiredVel = new Vec3(desiredVel.x, 0.0, desiredVel.z);
            }

            double maxSpeed = Math.min(MAX_FOLLOW_SPEED, Math.max(tridentSpeed * 1.35 + 0.35, 0.9));
            if (desiredVel.lengthSqr() > maxSpeed * maxSpeed) {
               desiredVel = desiredVel.normalize().scale(maxSpeed);
            }

            // Encostado numa parede sem conseguir avancar: encerra em vez de ficar empurrando.
            Vec3 moved = player.position().subtract(session.lastPos);
            double desiredHoriz = Math.hypot(desiredVel.x, desiredVel.z);
            double movedHoriz = Math.hypot(moved.x, moved.z);
            if (player.horizontalCollision && desiredHoriz > 0.25 && movedHoriz < desiredHoriz * 0.35) {
               session.stalledTicks++;
               if (session.stalledTicks > STALL_TICKS_LIMIT) {
                  endFlight(player, true);
                  continue;
               }
            } else {
               session.stalledTicks = 0;
            }
            session.lastPos = player.position();

            applyVelocity(player, desiredVel);
         }
      }

      if (!PENDING_FALL_IMMUNITY.isEmpty()) {
         Iterator<Map.Entry<UUID, FallImmunity>> it = PENDING_FALL_IMMUNITY.entrySet().iterator();
         while (it.hasNext()) {
            Map.Entry<UUID, FallImmunity> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (shouldClearFallImmunity(player, entry.getValue())) {
               if (player != null && player.isAlive()) {
                  player.resetFallDistance();
               }
               it.remove();
            }
         }
      }
   }

   private static boolean shouldClearFallImmunity(ServerPlayer player, FallImmunity immunity) {
      if (player == null || !player.isAlive() || player.isSpectator()) {
         return true;
      }
      if (!(player.level() instanceof ServerLevel level)
         || !level.dimension().equals(immunity.dimension())
         || level.getGameTime() > immunity.expiresAtGameTime()) {
         return true;
      }
      return player.onGround()
         || player.isInWater()
         || player.onClimbable()
         || player.getAbilities().flying
         || player.isFallFlying();
   }

   private static void applyVelocity(ServerPlayer player, Vec3 velocity) {
      player.setDeltaMovement(velocity);
      player.needsSync = true;
      player.connection.send(new ClientboundSetEntityMotionPacket(player.getId(), velocity));
   }

   private static void clearSpinAnimation(ServerPlayer player) {
      LivingEntityAccessor accessor = (LivingEntityAccessor)player;
      accessor.chamadoDoMar$setAutoSpinAttackTicks(0);
      accessor.chamadoDoMar$setAutoSpinAttackDmg(0.0F);
      accessor.chamadoDoMar$setAutoSpinAttackItemStack(null);
      accessor.chamadoDoMar$setLivingEntityFlag(SPIN_ATTACK_FLAG, false);
   }

   private record FallImmunity(ResourceKey<Level> dimension, long expiresAtGameTime) {
   }

   private static final class FlightSession {
      final UUID tridentId;
      final ResourceKey<Level> dimension;
      final int maxDurationTicks;
      final double followDistance;
      int ticksElapsed = 0;
      int stalledTicks = 0;
      Vec3 lastPos;

      FlightSession(UUID tridentId, ResourceKey<Level> dimension, int maxDurationTicks, double followDistance, Vec3 startPos) {
         this.tridentId = tridentId;
         this.dimension = dimension;
         this.maxDurationTicks = maxDurationTicks;
         this.followDistance = followDistance;
         this.lastPos = startPos;
      }
   }
}
