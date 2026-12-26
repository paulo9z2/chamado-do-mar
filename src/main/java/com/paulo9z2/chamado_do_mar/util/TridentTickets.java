package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.ChamadoDoMar;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

public final class TridentTickets {
   public static final int REFRESH_TICKS = 20;
   private static final long TIMEOUT_TICKS = 40L;
   public static final TicketType TRIDENT = (TicketType)Registry.register(
      BuiltInRegistries.TICKET_TYPE, Identifier.fromNamespaceAndPath("chamado_do_mar", "trident"), new TicketType(40L, 14)
   );

   private TridentTickets() {
   }

   public static void initialize() {
      ChamadoDoMar.LOGGER.info("[tickets] ticket type registrado: {}", TRIDENT);
   }

   public static void add(ServerLevel level, ChunkPos pos, int radius) {
      ServerChunkCache cache = level.getChunkSource();
      cache.addTicketWithRadius(TRIDENT, pos, radius);
   }

   public static void remove(ServerLevel level, ChunkPos pos, int radius) {
      ServerChunkCache cache = level.getChunkSource();
      cache.removeTicketWithRadius(TRIDENT, pos, radius);
   }
}
