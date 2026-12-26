package com.paulo9z2.chamado_do_mar.util;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ChargedThrowManager {
   private static final Set<UUID> RMB_CHARGERS = new HashSet<>();
   private static final Map<UUID, ChargeSession> KEYBIND_CHARGES = new HashMap<>();

   private ChargedThrowManager() {
   }

   public static void startRmbCharge(ServerPlayer player) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!cfg.chargedThrow || !player.isAlive() || player.isSpectator()) {
         return;
      }

      if (player.isUsingItem() && ChargedThrowHelper.canChargeTrident(player.getUseItem(), player)) {
         RMB_CHARGERS.add(player.getUUID());
      }
   }

   public static boolean consumeRmbCharge(ServerPlayer player) {
      boolean removed = RMB_CHARGERS.remove(player.getUUID());
      return removed && ChamadoDoMarConfig.get().chargedThrow;
   }

   public static void startKeybindCharge(ServerPlayer player, InteractionHand hand) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!cfg.chargedThrow || !player.isAlive() || player.isSpectator() || player.isUsingItem()) {
         KEYBIND_CHARGES.remove(player.getUUID());
         return;
      }

      ItemStack stack = player.getItemInHand(hand);
      if (!ChargedThrowHelper.canChargeTrident(stack, player)) {
         KEYBIND_CHARGES.remove(player.getUUID());
         return;
      }

      RMB_CHARGERS.remove(player.getUUID());
      KEYBIND_CHARGES.put(
         player.getUUID(),
         new ChargeSession(player.level().dimension(), hand, player.getInventory().getSelectedSlot(), player.level().getGameTime())
      );
   }

   public static void releaseKeybindCharge(ServerPlayer player) {
      ChargeSession session = KEYBIND_CHARGES.remove(player.getUUID());
      if (session == null) {
         return;
      }

      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!cfg.chargedThrow || !player.isAlive() || player.isSpectator() || player.isUsingItem()) {
         return;
      }
      if (!player.level().dimension().equals(session.dimension())) {
         return;
      }
      if (session.hand() == InteractionHand.MAIN_HAND && player.getInventory().getSelectedSlot() != session.slot()) {
         return;
      }

      ItemStack stack = player.getItemInHand(session.hand());
      if (!ChargedThrowHelper.canChargeTrident(stack, player)) {
         return;
      }

      if (!(player.level() instanceof ServerLevel serverLevel)) {
         return;
      }

      long elapsed = Math.max(0L, serverLevel.getGameTime() - session.startGameTime());
      // Mesmo tempo minimo do arremesso vanilla: impede arremesso instantaneo por pacote repetido.
      if (elapsed < TridentItem.THROW_THRESHOLD_TIME) {
         return;
      }
      int chargeTicks = (int)Math.min(elapsed, Integer.MAX_VALUE);
      double charge = ChargedThrowHelper.computeCharge(chargeTicks, cfg);
      float velocity = ChargedThrowHelper.computeVelocity(charge, cfg);
      float inaccuracy = ChargedThrowHelper.computeInaccuracy(charge, cfg);

      Holder<SoundEvent> sound = EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND)
         .orElse(SoundEvents.TRIDENT_THROW);
      player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
      stack.hurtWithoutBreaking(1, player);
      ItemStack thrownStack = stack.consumeAndReturn(1, player);
      ThrownTrident trident = Projectile.spawnProjectileFromRotation(
         ThrownTrident::new, serverLevel, thrownStack, player, 0.0F, velocity, inaccuracy
      );
      if (player.hasInfiniteMaterials()) {
         trident.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
      }

      float pitch = 1.0F + 0.25F * (float)charge;
      serverLevel.playSound(null, trident, sound.value(), SoundSource.PLAYERS, 1.0F, pitch);
      if (charge >= 0.25) {
         spawnChargeBurst(serverLevel, player, charge);
      }
      TridentFlightManager.tryStartFlight(player, trident);
   }

   public static void cancel(UUID playerId) {
      RMB_CHARGERS.remove(playerId);
      KEYBIND_CHARGES.remove(playerId);
   }

   public static void spawnChargeBurst(ServerLevel level, LivingEntity owner, double charge) {
      Vec3 look = owner.getLookAngle();
      Vec3 origin = owner.getEyePosition().add(look.scale(0.8));
      int sparks = 4 + (int)Math.round(charge * 8.0);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z, sparks, 0.15, 0.15, 0.15, 0.08 + 0.08 * charge);
      level.sendParticles(ParticleTypes.BUBBLE_POP, origin.x, origin.y, origin.z, 3 + (int)Math.round(charge * 4.0), 0.15, 0.15, 0.15, 0.02);
   }

   public static void tickServer(MinecraftServer server) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (!RMB_CHARGERS.isEmpty()) {
         RMB_CHARGERS.removeIf(id -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            return player == null || !cfg.chargedThrow || !player.isAlive() || player.isSpectator() || !player.isUsingItem();
         });
      }

      if (KEYBIND_CHARGES.isEmpty()) {
         return;
      }

      Iterator<Map.Entry<UUID, ChargeSession>> it = KEYBIND_CHARGES.entrySet().iterator();
      while (it.hasNext()) {
         Map.Entry<UUID, ChargeSession> entry = it.next();
         ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
         ChargeSession session = entry.getValue();
         if (player == null
            || !cfg.chargedThrow
            || !player.isAlive()
            || player.isSpectator()
            || player.isUsingItem()
            || !player.level().dimension().equals(session.dimension())
            || (session.hand() == InteractionHand.MAIN_HAND && player.getInventory().getSelectedSlot() != session.slot())
            || !ChargedThrowHelper.canChargeTrident(player.getItemInHand(session.hand()), player)) {
            it.remove();
         }
      }
   }

   private record ChargeSession(ResourceKey<Level> dimension, InteractionHand hand, int slot, long startGameTime) {
   }
}
