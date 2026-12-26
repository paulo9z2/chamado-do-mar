package com.paulo9z2.chamado_do_mar.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record RecallTridentPayload() implements CustomPacketPayload {
   public static final Type<RecallTridentPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("chamado_do_mar", "recall_trident"));
   public static final StreamCodec<RegistryFriendlyByteBuf, RecallTridentPayload> CODEC = StreamCodec.unit(new RecallTridentPayload());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
