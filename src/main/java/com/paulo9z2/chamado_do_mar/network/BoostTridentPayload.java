package com.paulo9z2.chamado_do_mar.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record BoostTridentPayload() implements CustomPacketPayload {
   public static final Type<BoostTridentPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("chamado_do_mar", "boost_trident"));
   public static final StreamCodec<RegistryFriendlyByteBuf, BoostTridentPayload> CODEC = StreamCodec.unit(new BoostTridentPayload());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
