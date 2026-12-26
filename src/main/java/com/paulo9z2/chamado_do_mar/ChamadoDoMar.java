package com.paulo9z2.chamado_do_mar;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.network.BoostTridentPayload;
import com.paulo9z2.chamado_do_mar.network.ChargedThrowPayload;
import com.paulo9z2.chamado_do_mar.network.CommandLightningPayload;
import com.paulo9z2.chamado_do_mar.network.FlightKeyPayload;
import com.paulo9z2.chamado_do_mar.network.RecallTridentPayload;
import com.paulo9z2.chamado_do_mar.network.TeleportToTridentPayload;
import com.paulo9z2.chamado_do_mar.util.ChargedThrowManager;
import com.paulo9z2.chamado_do_mar.util.CommandLightningManager;
import com.paulo9z2.chamado_do_mar.util.SentinelManager;
import com.paulo9z2.chamado_do_mar.util.TeleportToTridentHelper;
import com.paulo9z2.chamado_do_mar.util.TridentBoostManager;
import com.paulo9z2.chamado_do_mar.util.TridentFlightManager;
import com.paulo9z2.chamado_do_mar.util.TridentRecallHelper;
import com.paulo9z2.chamado_do_mar.util.TridentTickets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChamadoDoMar implements ModInitializer {
   public static final String MOD_ID = "chamado_do_mar";
   public static final Logger LOGGER = LoggerFactory.getLogger("chamado_do_mar");

   public void onInitialize() {
      ChamadoDoMarConfig.load();
      TridentTickets.initialize();
      PayloadTypeRegistry.serverboundPlay().register(RecallTridentPayload.TYPE, RecallTridentPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(RecallTridentPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> {
            if (!TridentRecallHelper.hasWaitingTridents(player)) {
               TridentBoostManager.boost(player);
            } else {
               TridentRecallHelper.recallPlayerTridents(player);
            }
         });
      });
      PayloadTypeRegistry.serverboundPlay().register(CommandLightningPayload.TYPE, CommandLightningPayload.CODEC);
      PayloadTypeRegistry.serverboundPlay().register(BoostTridentPayload.TYPE, BoostTridentPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(BoostTridentPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> TridentBoostManager.boost(player));
      });
      ServerPlayNetworking.registerGlobalReceiver(CommandLightningPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> {
            if (payload.active()) {
               CommandLightningManager.start(player);
            } else {
               CommandLightningManager.stop(player);
            }
         });
      });
      ServerTickEvents.END_SERVER_TICK.register(CommandLightningManager::tickServer);
      ServerTickEvents.END_SERVER_TICK.register(SentinelManager::tickServer);
      ServerTickEvents.END_SERVER_TICK.register(ChargedThrowManager::tickServer);
      ServerTickEvents.END_SERVER_TICK.register(TridentFlightManager::tickServer);
      PayloadTypeRegistry.serverboundPlay().register(FlightKeyPayload.TYPE, FlightKeyPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(FlightKeyPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> TridentFlightManager.setFlightKeyHeld(player, payload.held()));
      });
      PayloadTypeRegistry.serverboundPlay().register(ChargedThrowPayload.TYPE, ChargedThrowPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(ChargedThrowPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> {
            switch (payload.action()) {
               case RMB_START -> ChargedThrowManager.startRmbCharge(player);
               case KEYBIND_START -> ChargedThrowManager.startKeybindCharge(
                  player, payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND
               );
               case KEYBIND_RELEASE -> ChargedThrowManager.releaseKeybindCharge(player);
               case CANCEL -> ChargedThrowManager.cancel(player.getUUID());
            }
         });
      });
      PayloadTypeRegistry.serverboundPlay().register(TeleportToTridentPayload.TYPE, TeleportToTridentPayload.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(TeleportToTridentPayload.TYPE, (payload, context) -> {
         ServerPlayer player = context.player();
         context.server().execute(() -> {
            if (ChamadoDoMarConfig.get().teleportToTrident) {
               TeleportToTridentHelper.teleportToNearestTrident(player);
            }
         });
      });
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, server) -> {
         CommandLightningManager.stop(handler.player.getUUID());
         ChargedThrowManager.cancel(handler.player.getUUID());
         TridentFlightManager.onDisconnect(handler.player.getUUID());
      });
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      LOGGER.info(
         "Chamado do Mar inicializado — loyaltyManual={} channelingTodosClimas={} chunkLoading={} riptideBalde={} raioSobComando={} teleporteTridente={} arremessoCarregado={}",
         new Object[]{
            cfg.manualLoyalty, cfg.allWeatherChanneling, cfg.chunkLoading, cfg.bucketRiptide, cfg.commandLightning, cfg.teleportToTrident, cfg.chargedThrow
         }
      );
   }
}
