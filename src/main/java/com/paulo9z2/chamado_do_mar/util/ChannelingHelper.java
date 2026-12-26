package com.paulo9z2.chamado_do_mar.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.Vec3;

public final class ChannelingHelper {
   private ChannelingHelper() {
   }

   public static boolean hasChanneling(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
         if (enchantments.isEmpty()) {
            return false;
         }

         for (Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (((Holder)entry.getKey()).is(Enchantments.CHANNELING) && entry.getIntValue() > 0) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void strike(ServerLevel level, Vec3 pos, ServerPlayer cause) {
      strike(level, pos, cause, false);
   }

   public static void strike(ServerLevel level, Vec3 pos, ServerPlayer cause, boolean visualOnly) {
      LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
      bolt.setPos(pos.x, pos.y, pos.z);
      bolt.setCause(cause);
      if (visualOnly) {
         bolt.setVisualOnly(true);
      }

      level.addFreshEntity(bolt);
      level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.TRIDENT_THUNDER, SoundSource.WEATHER, 5.0F, 1.0F);
   }

   // Raio player-safe: visual completo no alvo, dano (5.0F + fogo, via thunderHit) SÓ na entidade atingida.
   // O dono nao leva nada mesmo em cima do mob. Em 26.3 o dano de raio mora em Entity#thunderHit
   // (bytecode: LightningBolt.tick chama thunderHit em area; visualOnly=true pula o scan todo).
   public static void strikeEntity(ServerLevel level, Entity victim, ServerPlayer cause, boolean damaging) {
      if (victim == null || victim.isRemoved()) {
         return;
      } else {
         LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
         bolt.setPos(victim.getX(), victim.getY(), victim.getZ());
         bolt.setCause(cause);
         bolt.setVisualOnly(true);
         level.addFreshEntity(bolt);
         level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.TRIDENT_THUNDER, SoundSource.WEATHER, 5.0F, 1.0F);
         if (damaging && victim.isAlive()) {
            victim.thunderHit(level, bolt);
         }
      }
   }

   public static boolean canSeeSky(ServerLevel level, BlockPos pos) {
      return level.canSeeSky(pos);
   }
}
