package com.paulo9z2.chamado_do_mar.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record ChargedThrowPayload(Action action, boolean mainHand) implements CustomPacketPayload {
   public static final Type<ChargedThrowPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("chamado_do_mar", "charged_throw"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ChargedThrowPayload> CODEC = StreamCodec.of(
      (buf, payload) -> {
         buf.writeByte(payload.action().ordinal());
         buf.writeBoolean(payload.mainHand());
      },
      buf -> {
         int raw = buf.readByte() & 0xFF;
         Action[] values = Action.values();
         Action action = raw < values.length ? values[raw] : Action.CANCEL;
         boolean mainHand = buf.readBoolean();
         return new ChargedThrowPayload(action, mainHand);
      }
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public enum Action {
      RMB_START,
      KEYBIND_START,
      KEYBIND_RELEASE,
      CANCEL
   }
}
