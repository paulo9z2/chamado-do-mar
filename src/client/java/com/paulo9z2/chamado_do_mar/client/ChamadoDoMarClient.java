package com.paulo9z2.chamado_do_mar.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.paulo9z2.chamado_do_mar.ChamadoDoMar;
import com.paulo9z2.chamado_do_mar.client.config.ChamadoDoMarConfigScreen;
import com.paulo9z2.chamado_do_mar.client.config.MLItemModelToggle;
import com.paulo9z2.chamado_do_mar.client.render.LoyalTridentModel;
import com.paulo9z2.chamado_do_mar.client.render.LoyalTridentRenderer;
import com.paulo9z2.chamado_do_mar.client.render.MjolnirModel;
import com.paulo9z2.chamado_do_mar.client.render.PercyTridentModel;
import com.paulo9z2.chamado_do_mar.client.render.StormbreakerModel;
import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.network.ChargedThrowPayload;
import com.paulo9z2.chamado_do_mar.network.CommandLightningPayload;
import com.paulo9z2.chamado_do_mar.network.FlightKeyPayload;
import com.paulo9z2.chamado_do_mar.network.RecallTridentPayload;
import com.paulo9z2.chamado_do_mar.network.TeleportToTridentPayload;
import com.paulo9z2.chamado_do_mar.util.ChargedThrowHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;

public class ChamadoDoMarClient implements ClientModInitializer {
   public static final int DEFAULT_RECALL_SCANCODE = 21;
   public static final int DEFAULT_CONFIG_SCANCODE = 24;
   public static final int DEFAULT_LIGHTNING_SCANCODE = 65;
   public static final int DEFAULT_TELEPORT_SCANCODE = 66;
   public static KeyMapping RECALL_KEY;
   public static KeyMapping CONFIG_KEY;
   public static KeyMapping LIGHTNING_KEY;
   public static KeyMapping TELEPORT_KEY;
   public static KeyMapping CHARGE_KEY;
   public static KeyMapping FLIGHT_KEY;
   private static boolean lightningHeld = false;
   private static boolean flightKeyHeld = false;
   private static boolean rmbCharging = false;
   private static boolean customCharging = false;
   private static int customChargeTicks = 0;
   private static InteractionHand customChargeHand = InteractionHand.MAIN_HAND;
   private static int customChargeSlot = 0;
   private static double chargeProgress = 0.0;
   private static boolean chargeHudVisible = false;
   private static boolean playedMaxChime = false;

   public void onInitializeClient() {
      Category category = Category.register(Identifier.fromNamespaceAndPath("chamado_do_mar", "main"));
      RECALL_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.chamado_do_mar.recall", Type.KEYBOARD, 21, category));
      CONFIG_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.chamado_do_mar.config", Type.KEYBOARD, 24, category));
      LIGHTNING_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.chamado_do_mar.lightning", Type.KEYBOARD, 65, category));
      TELEPORT_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.chamado_do_mar.teleport", Type.KEYBOARD, 66, category));
      CHARGE_KEY = KeyMappingHelper.registerKeyMapping(
         new KeyMapping("key.chamado_do_mar.charge", Type.MOUSE, InputConstants.MOUSE_BUTTON_RIGHT, category)
      );
      FLIGHT_KEY = KeyMappingHelper.registerKeyMapping(
         new KeyMapping("key.chamado_do_mar.flight", Type.KEYBOARD, InputConstants.KEY_G, category)
      );
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         while (RECALL_KEY.consumeClick()) {
            sendRecall(client);
         }

         while (TELEPORT_KEY.consumeClick()) {
            sendTeleport(client);
         }

         while (CONFIG_KEY.consumeClick()) {
            openConfig(client, null);
         }

         tickCommandLightning(client);
         tickFlightKey(client);
         tickChargedThrow(client);
         ChamadoDoMarConfig.autosave();
      });
      this.registerClientCommands();
      ModelLayerRegistry.registerModelLayer(LoyalTridentModel.LAYER, LoyalTridentModel::createLayer);
      ModelLayerRegistry.registerModelLayer(LoyalTridentModel.GLOW_LAYER, LoyalTridentModel::createGlowLayer);
      ModelLayerRegistry.registerModelLayer(MjolnirModel.LAYER, MjolnirModel::createLayer);
      ModelLayerRegistry.registerModelLayer(StormbreakerModel.LAYER, StormbreakerModel::createLayer);
      ModelLayerRegistry.registerModelLayer(PercyTridentModel.LAYER, PercyTridentModel::createLayer);
      ModelLayerRegistry.registerModelLayer(PercyTridentModel.GLOW_LAYER, PercyTridentModel::createGlowLayer);
      EntityRendererRegistry.register(EntityTypes.TRIDENT, LoyalTridentRenderer::new);
      ModelLoadingPlugin.register(new MLItemModelToggle());
      HudElementRegistry.attachElementAfter(
         VanillaHudElements.CROSSHAIR,
         Identifier.fromNamespaceAndPath("chamado_do_mar", "charge_bar"),
         ChargedThrowHud::render
      );
      ChamadoDoMar.LOGGER
         .info(
            "Chamado do Mar client pronto — teclas: recall={} menu={} raio={} teleporte={} carga={} voo={}",
            new Object[]{
               RECALL_KEY.getTranslatedKeyMessage().getString(),
               CONFIG_KEY.getTranslatedKeyMessage().getString(),
               LIGHTNING_KEY.getTranslatedKeyMessage().getString(),
               TELEPORT_KEY.getTranslatedKeyMessage().getString(),
               CHARGE_KEY.getTranslatedKeyMessage().getString(),
               FLIGHT_KEY.getTranslatedKeyMessage().getString()
            }
         );
   }

   private static void tickCommandLightning(Minecraft client) {
      boolean pressed = false;

      while (LIGHTNING_KEY.consumeClick()) {
         pressed = true;
      }

      if (client.gui.screen() == null && client.player != null && client.getConnection() != null) {
         if (pressed) {
            lightningHeld = true;
            sendCommandLightning(true);
         } else if (lightningHeld && !LIGHTNING_KEY.isDown()) {
            lightningHeld = false;
            sendCommandLightning(false);
         }
      } else {
         if (lightningHeld) {
            lightningHeld = false;
            sendCommandLightning(false);
         }
      }
   }

   private static void tickFlightKey(Minecraft client) {
      while (FLIGHT_KEY.consumeClick()) {
      }

      boolean nowHeld = ChamadoDoMarConfig.get().tridentFlight
         && client.gui.screen() == null
         && client.player != null
         && client.getConnection() != null
         && client.player.isAlive()
         && !client.player.isSpectator()
         && !FLIGHT_KEY.isUnbound()
         && FLIGHT_KEY.isDown();

      if (nowHeld != flightKeyHeld) {
         flightKeyHeld = nowHeld;
         if (client.getConnection() != null && ClientPlayNetworking.canSend(FlightKeyPayload.TYPE)) {
            ClientPlayNetworking.send(new FlightKeyPayload(nowHeld));
         }
      }
   }

   public static boolean isCustomCharging() {
      return customCharging;
   }

   public static int getCustomChargeTicks() {
      return customChargeTicks;
   }

   public static InteractionHand getCustomChargeHand() {
      return customChargeHand;
   }

   private static void tickChargedThrow(Minecraft client) {
      boolean chargePressed = false;
      while (CHARGE_KEY.consumeClick()) {
         chargePressed = true;
      }

      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!cfg.chargedThrow || client.player == null || client.getConnection() == null || CHARGE_KEY.isUnbound()) {
         cancelClientCharge(true);
         return;
      }

      boolean sameAsUse = CHARGE_KEY.same(client.options.keyUse);
      if (sameAsUse) {
         if (customCharging) {
            cancelClientCharge(true);
         }

         if (client.gui.screen() == null
            && client.player.isAlive()
            && !client.player.isSpectator()
            && client.player.isUsingItem()
            && CHARGE_KEY.isDown()
            && ChargedThrowHelper.canChargeTrident(client.player.getUseItem(), client.player)) {
            if (!rmbCharging) {
               rmbCharging = true;
               playedMaxChime = false;
               sendChargedThrow(ChargedThrowPayload.Action.RMB_START, true);
            }

            chargeProgress = ChargedThrowHelper.computeRmbCharge(client.player.getTicksUsingItem(), cfg);
            chargeHudVisible = chargeProgress > 0.0;
            maybePlayMaxChargeChime(client);
         } else if (rmbCharging) {
            cancelClientCharge(true);
         } else {
            chargeProgress = 0.0;
            chargeHudVisible = false;
            playedMaxChime = false;
         }
         return;
      }

      if (rmbCharging) {
         cancelClientCharge(true);
      }

      if (customCharging) {
         boolean valid = client.gui.screen() == null
            && client.player.isAlive()
            && !client.player.isSpectator()
            && !client.player.isUsingItem()
            && (customChargeHand != InteractionHand.MAIN_HAND || client.player.getInventory().getSelectedSlot() == customChargeSlot)
            && ChargedThrowHelper.canChargeTrident(client.player.getItemInHand(customChargeHand), client.player);

         if (!valid) {
            cancelClientCharge(true);
         } else if (CHARGE_KEY.isDown()) {
            customChargeTicks++;
            chargeProgress = ChargedThrowHelper.computeCharge(customChargeTicks, cfg);
            chargeHudVisible = true;
            maybePlayMaxChargeChime(client);
         } else {
            sendChargedThrow(ChargedThrowPayload.Action.KEYBIND_RELEASE, customChargeHand == InteractionHand.MAIN_HAND);
            cancelClientCharge(false);
         }
      } else if (chargePressed
         && client.gui.screen() == null
         && client.player.isAlive()
         && !client.player.isSpectator()
         && !client.player.isUsingItem()) {
         InteractionHand hand = ChargedThrowHelper.findThrowableTridentHand(client.player);
         if (hand != null) {
            customCharging = true;
            customChargeTicks = 0;
            customChargeHand = hand;
            customChargeSlot = client.player.getInventory().getSelectedSlot();
            chargeProgress = 0.0;
            chargeHudVisible = true;
            playedMaxChime = false;
            sendChargedThrow(ChargedThrowPayload.Action.KEYBIND_START, hand == InteractionHand.MAIN_HAND);
         }
      }
   }

   private static void maybePlayMaxChargeChime(Minecraft client) {
      if (chargeProgress >= 1.0 && !playedMaxChime && client.player != null) {
         playedMaxChime = true;
         client.player.playSound(SoundEvents.TRIDENT_RETURN, 0.35F, 1.55F);
      }
   }

   private static void cancelClientCharge(boolean sendPacket) {
      boolean wasActive = rmbCharging || customCharging;
      rmbCharging = false;
      customCharging = false;
      customChargeTicks = 0;
      chargeProgress = 0.0;
      chargeHudVisible = false;
      playedMaxChime = false;
      if (sendPacket && wasActive) {
         sendChargedThrow(ChargedThrowPayload.Action.CANCEL, true);
      }
   }

   private static void sendChargedThrow(ChargedThrowPayload.Action action, boolean mainHand) {
      if (ClientPlayNetworking.canSend(ChargedThrowPayload.TYPE)) {
         ClientPlayNetworking.send(new ChargedThrowPayload(action, mainHand));
      }
   }

   public static double getChargeProgress() {
      return chargeProgress;
   }

   public static boolean isChargeHudVisible() {
      return chargeHudVisible;
   }

   public static void sendCommandLightning(boolean active) {
      if (!active || ChamadoDoMarConfig.get().commandLightning) {
         if (ClientPlayNetworking.canSend(CommandLightningPayload.TYPE)) {
            ClientPlayNetworking.send(new CommandLightningPayload(active));
         }
      }
   }

   public static void sendRecall(Minecraft client) {
      if (client.player != null && client.getConnection() != null) {
         ClientPlayNetworking.send(new RecallTridentPayload());
      }
   }

   public static void sendTeleport(Minecraft client) {
      if (client.player != null && client.getConnection() != null) {
         if (ChamadoDoMarConfig.get().teleportToTrident) {
            if (ClientPlayNetworking.canSend(TeleportToTridentPayload.TYPE)) {
               ClientPlayNetworking.send(new TeleportToTridentPayload());
            }
         }
      }
   }

   public static void openConfig(Minecraft client, Screen parent) {
      if (!FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
         if (client.player != null) {
            client.player.sendSystemMessage(Component.translatable("chamado_do_mar.config.missing_yacl"));
         }
      } else {
         client.setScreenAndShow(ChamadoDoMarConfigScreen.create(parent));
      }
   }

   private void registerClientCommands() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal("cmdm")
                        .then(ClientCommands.literal("config").executes(context -> {
                           openConfig(Minecraft.getInstance(), null);
                           return 1;
                        })))
                     .then(ClientCommands.literal("recall").executes(context -> {
                        sendRecall(Minecraft.getInstance());
                        return 1;
                     })))
                  .then(ClientCommands.literal("tp").executes(context -> {
                     sendTeleport(Minecraft.getInstance());
                     return 1;
                  }))
            )
         );
   }
}
