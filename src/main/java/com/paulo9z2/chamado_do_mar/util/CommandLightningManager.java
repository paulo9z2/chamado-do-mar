package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.block.state.BlockState;

public final class CommandLightningManager {
   private static final Map<UUID, Integer> ACTIVE = new ConcurrentHashMap<>();

   private CommandLightningManager() {
   }

   public static void start(ServerPlayer player) {
      if (ChamadoDoMarConfig.get().commandLightning) {
         ACTIVE.put(player.getUUID(), 0);
         strikeOwnedTridents(player);
      }
   }

   public static void stop(ServerPlayer player) {
      ACTIVE.remove(player.getUUID());
   }

   public static void stop(UUID uuid) {
      ACTIVE.remove(uuid);
   }

   public static void clearAll() {
      ACTIVE.clear();
   }

   public static void tickServer(MinecraftServer server) {
      if (!ACTIVE.isEmpty()) {
         ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
         if (!cfg.commandLightning) {
            ACTIVE.clear();
         } else {
            int interval = Math.max(1, cfg.commandLightningIntervalTicks);

            for (Entry<UUID, Integer> entry : ACTIVE.entrySet()) {
               ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
               if (player == null) {
                  ACTIVE.remove(entry.getKey());
               } else {
                  int elapsed = entry.getValue() + 1;
                  if (elapsed >= interval) {
                     entry.setValue(0);
                     strikeOwnedTridents(player);
                  } else {
                     entry.setValue(elapsed);
                  }
               }
            }
         }
      }
   }

   public static void strikeOwnedTridents(ServerPlayer player) {
      ServerLevel level = player.level();
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      boolean visualOnly = !cfg.commandLightningDamage;

      for (ThrownTrident trident : level.getEntities(EntityTypes.TRIDENT, e -> e.getOwner() == player)) {
         ChannelingHelper.strike(level, trident.position(), player, visualOnly);
         if (cfg.commandLightningDestruction) {
            destroyBlocksAround(level, trident, cfg.lightningDestructionRadius);
         }

         if (cfg.commandLightningDestructionPath) {
            destroyBlocksInPath(level, trident);
         }
      }
   }

   private static void destroyBlocksAround(ServerLevel level, ThrownTrident trident, int radius) {
      if (radius > 0) {
         BlockPos center = trident.blockPosition();
         BlockPos tridentBlock = trident.blockPosition();

         for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !state.liquid() && !(state.getDestroySpeed(level, pos) < 0.0F) && !pos.equals(tridentBlock)) {
               level.destroyBlock(pos, true, trident, 512);
            }
         }
      }
   }

   private static void destroyBlocksInPath(ServerLevel level, ThrownTrident trident) {
      BlockPos start = trident.blockPosition();
      MutableBlockPos cursor = start.mutable();

      for (int y = start.getY() + 1; y <= level.getMaxY(); y++) {
         cursor.setY(y);
         BlockState state = level.getBlockState(cursor);
         if (!state.isAir() && !state.liquid()) {
            if (state.getDestroySpeed(level, cursor) < 0.0F) {
               break;
            }

            level.destroyBlock(cursor, true, trident, 512);
         }
      }
   }
}
