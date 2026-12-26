package com.paulo9z2.chamado_do_mar.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record TeleportToTridentPayload() implements CustomPacketPayload {
   public static final Type<TeleportToTridentPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("chamado_do_mar", "teleport_to_trident"));
   public static final StreamCodec<RegistryFriendlyByteBuf, TeleportToTridentPayload> CODEC = StreamCodec.unit(new TeleportToTridentPayload());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
