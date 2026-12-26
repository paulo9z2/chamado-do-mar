package com.paulo9z2.chamado_do_mar.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record CommandLightningPayload(boolean active) implements CustomPacketPayload {
   public static final Type<CommandLightningPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("chamado_do_mar", "command_lightning"));
   public static final StreamCodec<RegistryFriendlyByteBuf, CommandLightningPayload> CODEC = StreamCodec.of(
      (buf, payload) -> buf.writeBoolean(payload.active()), buf -> new CommandLightningPayload(buf.readBoolean())
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
