package com.paulo9z2.chamado_do_mar.mixin;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.util.ChargedThrowHelper;
import com.paulo9z2.chamado_do_mar.util.ChargedThrowManager;
import com.paulo9z2.chamado_do_mar.util.TridentFlightManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TridentItem.class)
public class TridentItemMixin {
   @Redirect(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"))
   private boolean manualLoyalty$bucketRiptideOnUse(Player player) {
      return this.manualLoyalty$bucketRiptide(player);
   }

   @Redirect(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"))
   private boolean manualLoyalty$bucketRiptide(Player player) {
      if (player.isInWaterOrRain()) {
         return true;
      }

      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      return cfg.bucketRiptide && ml$holdsWaterBucket(player);
   }

   @Redirect(
      method = "releaseUsing",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectileFromRotation(Lnet/minecraft/world/entity/projectile/Projectile$ProjectileFactory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;FFF)Lnet/minecraft/world/entity/projectile/Projectile;"
      )
   )
   private <T extends Projectile> T manualLoyalty$chargedThrow(
      Projectile.ProjectileFactory<T> factory,
      ServerLevel serverLevel,
      ItemStack thrownStack,
      LivingEntity living,
      float z,
      float velocity,
      float inaccuracy,
      ItemStack originalStack,
      Level level,
      LivingEntity user,
      int timeLeft
   ) {
      double charge = 0.0;
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (living instanceof ServerPlayer player && ChargedThrowManager.consumeRmbCharge(player)) {
         int ticksHeld = ((TridentItem)(Object)this).getUseDuration(originalStack, user) - timeLeft;
         charge = ChargedThrowHelper.computeRmbCharge(ticksHeld, cfg);
         if (charge > 0.0) {
            velocity = ChargedThrowHelper.computeVelocity(charge, cfg);
            inaccuracy = ChargedThrowHelper.computeInaccuracy(charge, cfg);
         }
      }

      T projectile = Projectile.spawnProjectileFromRotation(factory, serverLevel, thrownStack, living, z, velocity, inaccuracy);
      if (charge >= 0.25) {
         ChargedThrowManager.spawnChargeBurst(serverLevel, living, charge);
      }
      if (living instanceof ServerPlayer player && projectile instanceof ThrownTrident trident) {
         TridentFlightManager.tryStartFlight(player, trident);
      }
      return projectile;
   }

   @Unique
   private static boolean ml$holdsWaterBucket(Player player) {
      return player.getMainHandItem().is(Items.WATER_BUCKET) || player.getOffhandItem().is(Items.WATER_BUCKET);
   }
}
