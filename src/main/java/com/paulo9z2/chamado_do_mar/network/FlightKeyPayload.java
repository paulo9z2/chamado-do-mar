package com.paulo9z2.chamado_do_mar.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record FlightKeyPayload(boolean held) implements CustomPacketPayload {
   public static final Type<FlightKeyPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("chamado_do_mar", "flight_key"));
   public static final StreamCodec<RegistryFriendlyByteBuf, FlightKeyPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.held()),
      buf -> new FlightKeyPayload(buf.readBoolean())
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
