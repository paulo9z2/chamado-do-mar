package com.paulo9z2.chamado_do_mar.mixin;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.duck.ChamadoDoMarTrident;
import com.paulo9z2.chamado_do_mar.util.ChannelingHelper;
import com.paulo9z2.chamado_do_mar.util.SentinelManager;
import com.paulo9z2.chamado_do_mar.util.TridentBoostManager;
import com.paulo9z2.chamado_do_mar.util.TridentFlightManager;
import com.paulo9z2.chamado_do_mar.util.TridentTickets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin implements ChamadoDoMarTrident {
   @Unique
   private static final EntityDataAccessor<Boolean> MANUAL_WAITING = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BOOLEAN);
   @Unique
   private static final EntityDataAccessor<Boolean> SENTINEL_ACTIVE = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BOOLEAN);
   @Shadow
   private boolean dealtDamage;
   @Unique
   private int ml$sentinelCooldown = 0;
   @Unique
   private int ml$sentinelFlightTicks = 0;
   @Unique
   private UUID ml$combatTarget;
   private Vec3 ml$combatOrigin;
   @Unique
   private int ml$combatTicks = 0;
   @Unique
   private int ml$sinceLastStrike = 0;
   @Unique
   private Vec3 ml$anchorPos = null;
   @Unique
   private int ml$ticketChunkX = Integer.MIN_VALUE;
   @Unique
   private int ml$ticketChunkZ = Integer.MIN_VALUE;
   @Unique
   private int ml$ticketRadius = -1;
   @Unique
   private int ml$ticketTimer = 0;
   @Unique
   private ResourceKey<Level> ml$ticketDim = null;
   @Unique
   private static final Logger ml$LOG = LoggerFactory.getLogger("chamado-do-mar/sentinel");

   @Inject(method = "defineSynchedData", at = @At("TAIL"))
   private void manualLoyalty$defineData(Builder builder, CallbackInfo ci) {
      builder.define(MANUAL_WAITING, true);
      builder.define(SENTINEL_ACTIVE, false);
   }

   // Persistencia dos estados customizados (auditoria v3.1.2 ALTO):
   // SynchedEntityData e campos @Unique nao sobrevivem a save/load — um tridente
   // em retorno (MANUAL_WAITING=false) voltava a true apos recarregar de chunk.
   @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
   private void manualLoyalty$saveCustomState(ValueOutput output, CallbackInfo ci) {
      output.putBoolean("ChamadoDoMar$Waiting", this.manualLoyalty$isWaiting());
      output.putBoolean("ChamadoDoMar$Sentinel", this.manualLoyalty$isSentinel());
      output.putInt("ChamadoDoMar$SentinelCooldown", this.ml$sentinelCooldown);
      if (this.ml$combatTarget != null) {
         output.putString("ChamadoDoMar$CombatTarget", this.ml$combatTarget.toString());
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
   private void manualLoyalty$loadCustomState(ValueInput input, CallbackInfo ci) {
      boolean sentinel = input.getBooleanOr("ChamadoDoMar$Sentinel", false);
      String targetId = input.getStringOr("ChamadoDoMar$CombatTarget", "");
      UUID target = null;
      if (sentinel && !targetId.isEmpty()) {
         try {
            target = UUID.fromString(targetId);
         } catch (IllegalArgumentException e) {
            ml$LOG.warn("[sentinel] alvo persistido invalido no NBT: {} — sentinela volta a aguardar", targetId);
            sentinel = false;
         }
      }

      if (!sentinel) {
         // sem alvo valido para retomar combate: volta ao estado de espera (validacao pedida na auditoria)
         this.ml$combatTarget = null;
         this.ml$combatTicks = 0;
      } else {
         this.ml$combatTarget = target;
      }

      this.ml$sentinelCooldown = input.getIntOr("ChamadoDoMar$SentinelCooldown", 0);
      ((Entity)(Object)this).getEntityData().set(MANUAL_WAITING, input.getBooleanOr("ChamadoDoMar$Waiting", true));
      ((Entity)(Object)this).getEntityData().set(SENTINEL_ACTIVE, sentinel);
   }

   @ModifyVariable(
      method = "tick",
      at = @At("STORE"),
      slice = @Slice(
         from = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;ID_LOYALTY:Lnet/minecraft/network/syncher/EntityDataAccessor;"
         ),
         to = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;isAcceptibleReturnOwner()Z")
      )
   )
   private int manualLoyalty$preventAutoReturn(int loyaltyLevel) {
      return loyaltyLevel > 0 && ChamadoDoMarConfig.get().manualLoyalty && this.manualLoyalty$isWaiting() ? 0 : loyaltyLevel;
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void manualLoyalty$serverTick(CallbackInfo ci) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      if (self.level() instanceof ServerLevel level) {
         ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
         if (!cfg.manualLoyalty && this.manualLoyalty$isWaiting()) {
            ((Entity)(Object)this).getEntityData().set(MANUAL_WAITING, false);
         }

         Entity owner = self.getOwner();
         if (cfg.preventVoidDeath && owner != null && self.getY() < level.getMinY() - 8.0) {
            this.manualLoyalty$returnToOwner(owner);
         } else {
            if (cfg.teleportWhenTooFar && owner != null && owner.level() == level) {
               double maxBlocks = cfg.maxLoadDistance;
               double chunkDistSq = self.chunkPosition().distanceSquared(owner.chunkPosition());
               if (chunkDistSq * 256.0 > maxBlocks * maxBlocks) {
                  this.manualLoyalty$returnToOwner(owner);
               }
            }

            this.manualLoyalty$updateChunkTicket(level, cfg);
            if (cfg.recallEnergyTrail && this.dealtDamage && (!this.manualLoyalty$isWaiting() || this.manualLoyalty$isSentinel())) {
               this.manualLoyalty$energyTrail(level);
               if (cfg.recallLightning && self.tickCount % 10 == 0 && self.getOwner() instanceof ServerPlayer boltOwner) {
                  ChannelingHelper.strike(level, self.position(), boltOwner, !cfg.recallLightningDamage);
               }

               if (cfg.recallMicroArcs) {
                  this.manualLoyalty$microArcs(level);
               }
            }

            if (cfg.tridentBoost) {
               this.manualLoyalty$windTrail(level, cfg);
            }

            if (cfg.sentinelMode || this.manualLoyalty$isSentinel()) {
               this.manualLoyalty$sentinelTick(level, cfg, owner);
            }
         }
      }
   }

   @Unique
   private void manualLoyalty$sentinelTick(ServerLevel level, ChamadoDoMarConfig cfg, Entity owner) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      if (self.tickCount % 20 == 0) {
         this.ml$debug("tick", null);
      }

      if (this.ml$sentinelCooldown > 0) {
         this.ml$sentinelCooldown--;
      }

      if (this.manualLoyalty$isSentinel()) {
         this.ml$sentinelFlightTicks++;
         Vec3 reparkAt = cfg.sentinelAnchorMode && this.ml$anchorPos != null ? this.ml$anchorPos : (owner != null ? owner.position() : null);
         if (this.dealtDamage && reparkAt != null && self.distanceToSqr(reparkAt.x, reparkAt.y, reparkAt.z) < 4.0) {
            this.manualLoyalty$parkSentinel(cfg, owner);
            this.ml$debug("re-park", null);
         } else if (((AbstractArrowAccessor)this).manualLoyalty$isInGround()) {
            this.dealtDamage = true;
            ((AbstractArrowAccessor)this).manualLoyalty$setInGround(false);
            self.setNoPhysics(false);
            this.ml$debug("crash->return", null);
         } else if (cfg.autoKillMode == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS && this.ml$combatTarget != null) {
            this.ml$combatTick(level, cfg, owner);
         } else if (this.dealtDamage && owner != null) {
            if (cfg.sentinelAnchorMode && this.ml$anchorPos != null) {
               this.ml$aimAtPos(self, this.ml$anchorPos);
            } else {
               this.manualLoyalty$aimAt(self, owner);
            }
         } else if (this.ml$sentinelFlightTicks > 200) {
            this.dealtDamage = true;
            this.ml$debug("timeout->return", null);
         } else {
            if (!this.dealtDamage && self.tickCount % 10 == 0 && owner instanceof Player playerOwner) {
               Mob newTarget;
               if (cfg.sentinelAnchorMode && this.ml$anchorPos != null) {
                  newTarget = SentinelManager.findNearestEnemy(level, playerOwner, this.ml$anchorPos, cfg.sentinelAnchorRadius);
               } else {
                  newTarget = SentinelManager.findNearestEnemy(level, playerOwner, cfg.sentinelRange);
               }

               if (newTarget != null) {
                  this.manualLoyalty$aimAt(self, newTarget);
                  this.ml$debug("retarget", "target=" + newTarget.getName().getString());
               }
            }

            if (!this.dealtDamage && self.tickCount % 3 == 0) {
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, self.getX(), self.getY() + 0.2, self.getZ(), 2, 0.15, 0.15, 0.15, 0.02);
            }
         }
      }
   }

   @Unique
   private void ml$combatTick(ServerLevel level, ChamadoDoMarConfig cfg, Entity owner) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      this.ml$sinceLastStrike++;
      Mob target = this.ml$resolveCombatTarget(level);
      if (target == null) {
         if (this.ml$combatTarget != null) {
            this.ml$debug("target-invalid", null);
            this.ml$combatTarget = null;
            this.ml$combatOrigin = null;
         }

         this.dealtDamage = true;
      } else if (cfg.sentinelAnchorMode || owner != null && owner.isAlive() && owner.level() == level) {
         double chaseLimit = cfg.sentinelMaxChaseBlocks + 8;
         boolean outOfLeash;
         if (cfg.sentinelAnchorMode && this.ml$anchorPos != null) {
            outOfLeash = self.position().distanceTo(this.ml$anchorPos) > chaseLimit;
         } else {
            double dOwner = owner != null ? self.position().distanceTo(owner.position()) : Double.MAX_VALUE;
            double dOrigin = this.ml$combatOrigin != null ? self.position().distanceTo(this.ml$combatOrigin) : Double.MAX_VALUE;
            outOfLeash = dOwner > chaseLimit && dOrigin > chaseLimit;
         }

         if (outOfLeash) {
            this.ml$debug("chase-limit", null);
            this.ml$combatTarget = null;
            this.dealtDamage = true;
         } else if (self.getWeaponItem().getDamageValue() + 1 >= self.getWeaponItem().getMaxDamage()) {
            this.ml$debug("durability-limit", null);
            this.ml$combatTarget = null;
            this.dealtDamage = true;
         } else if (this.ml$combatTicks > 300) {
            this.ml$debug("combat-timeout", null);
            this.ml$combatTarget = null;
            this.ml$combatOrigin = null;
            this.dealtDamage = true;
         } else {
            this.ml$combatTicks++;
            double distSq = self.distanceToSqr(target);
            boolean inWindow = this.ml$sinceLastStrike >= cfg.autoKillIntervalTicks;
            if (!inWindow) {
               Vec3 guard = target.position().add(0.0, target.getBbHeight() + 0.8, 0.0).add(self.position().subtract(target.position()).normalize().scale(0.6));
               this.manualLoyalty$aimAt(self, target);
               Vec3 toGuard = guard.subtract(self.position());
               if (toGuard.length() > 0.3) {
                  self.setDeltaMovement(toGuard.normalize().scale(0.25));
               } else {
                  self.setDeltaMovement(Vec3.ZERO);
               }
            } else {
               this.manualLoyalty$aimAt(self, target);
               if (distSq <= 4.0) {
                  boolean registered = this.manualLoyalty$invokeVanillaHit(target);
                  this.ml$sinceLastStrike = 0;
                  if (registered) {
                     this.ml$debug("strike-hit", "target=" + target.getName().getString() + " hp=" + target.getHealth());
                  } else {
                     this.ml$debug("strike-iframes", "target=" + target.getName().getString());
                  }

                  if (target.isAlive() && cfg.sentinelReturnOnKill) {
                     this.dealtDamage = false;
                     this.manualLoyalty$aimAt(self, target);
                  } else {
                     this.ml$debug("target-dead", "target=" + target.getName().getString());
                     this.ml$combatTarget = null;
                     this.dealtDamage = true;
                  }
               }
            }
         }
      } else {
         this.ml$debug("owner-gone", null);
         this.ml$combatTarget = null;
         this.dealtDamage = true;
      }
   }

   @Unique
   private Mob ml$resolveCombatTarget(ServerLevel level) {
      if (this.ml$combatTarget == null) {
         return null;
      } else {
         return level.getEntity(this.ml$combatTarget) instanceof Mob mob && mob.isAlive() && !mob.isRemoved() ? mob : null;
      }
   }

   @Unique
   private boolean manualLoyalty$invokeVanillaHit(Entity target) {
      this.dealtDamage = false;
      float hpBefore = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
      EntityHitResult vanillaHit = new EntityHitResult(target);
      ((TridentAccessor)this).manualLoyalty$invokeOnHitEntity(vanillaHit);
      return target instanceof LivingEntity dead && dead.isDeadOrDying() ? true : target instanceof LivingEntity living2 && living2.getHealth() < hpBefore;
   }

   @Unique
   private void manualLoyalty$parkSentinel(ChamadoDoMarConfig cfg, Entity owner) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      ((Entity)(Object)this).getEntityData().set(MANUAL_WAITING, true);
      this.manualLoyalty$setSentinel(false);
      this.dealtDamage = false;
      this.ml$sentinelFlightTicks = 0;
      this.ml$sentinelCooldown = cfg.sentinelIntervalTicks;
      self.setDeltaMovement(Vec3.ZERO);
      self.setNoPhysics(false);
      ((AbstractArrowAccessor)this).manualLoyalty$setInGroundTime(0);
      if (self.level() instanceof ServerLevel level) {
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, self.getX(), self.getY() + 0.1, self.getZ(), 10, 0.4, 0.05, 0.4, 0.02);
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void manualLoyalty$boostTick(CallbackInfo ci) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      if (self.level() instanceof ServerLevel level) {
         if (ChamadoDoMarConfig.get().tridentBoost) {
            TridentBoostManager.tickBoost(self, level);
         }
      }
   }

   @Unique
   private void manualLoyalty$energyTrail(ServerLevel level) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      if (self.tickCount % 3 == 0) {
         // Refino 3.1.0 (tema Poseidon): nucleo eletrico + flash de quintessence
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, self.getX(), self.getY() + 0.2, self.getZ(), 2, 0.15, 0.15, 0.15, 0.02);
         level.sendParticles(ParticleTypes.BUBBLE_POP, self.getX(), self.getY() + 0.2, self.getZ(), 1, 0.25, 0.25, 0.25, 0.0);
         if (self.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, self.getX(), self.getY() + 0.2, self.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
            // presenca do mar: respingo cobalto + bolha subindo
            level.sendParticles(ParticleTypes.SPLASH, self.getX(), self.getY() + 0.1, self.getZ(), 2, 0.3, 0.3, 0.3, 0.05);
            level.sendParticles(ParticleTypes.BUBBLE, self.getX(), self.getY() - 0.2, self.getZ(), 1, 0.3, 0.3, 0.3, 0.0);
         }
      }
   }

   @Unique
   private void manualLoyalty$windTrail(ServerLevel level, ChamadoDoMarConfig cfg) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      Vec3 delta = self.getDeltaMovement();
      double speed = delta.length();
      if (!(speed <= 1.0)) {
         int puffs = Math.min((int)speed, 4);
         Vec3 back = delta.normalize().scale(-0.4);
         level.sendParticles(ParticleTypes.SMALL_GUST, self.getX() + back.x, self.getY() + back.y - 0.1, self.getZ() + back.z, puffs, 0.1, 0.1, 0.1, 0.01);
      }
   }

   @Unique
   private void manualLoyalty$microArcs(ServerLevel level) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      if (self.tickCount % 3 == 0) {
         Vec3 origin = self.position();
         RandomSource random = self.getRandom();
         int[] arcColors = new int[] {-13733920, -2099457};

         for (int attempt = 0; attempt < 2; attempt++) {
            int dx = random.nextInt(-4, 5);
            int dy = random.nextInt(-3, 4);
            int dz = random.nextInt(-4, 5);
            BlockPos target = BlockPos.containing(origin.x + dx, origin.y + dy, origin.z + dz);
            BlockState state = level.getBlockState(target);
            if (!state.isAir() && !state.liquid()) {
               Vec3 to = Vec3.atCenterOf(target);
               double distSq = origin.distanceToSqr(to);
               if (!(distSq < 1.0) && !(distSq > 16.0)) {
                  // Refino 3.1.0: arcos bitema cobalto/quintessence (0xFF2E6FE0 / 0xFFDFF6FF), mais longos
                  level.sendParticles(new TrailParticleOption(to, arcColors[attempt], 12), origin.x, origin.y, origin.z, 0, 0.0, 0.0, 0.0, 0.0);
               }
            }
         }
      }
   }

   @Unique
   private void manualLoyalty$updateChunkTicket(ServerLevel level, ChamadoDoMarConfig cfg) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      // Cross-dim (recall/teleporte/portal): o tridente mudou de level — o ticket antigo mora
      // na dimensao antiga e so e removido la (senao fica carregando chunk no escuro para sempre)
      if (this.ml$ticketRadius >= 0 && this.ml$ticketDim != null && !this.ml$ticketDim.equals(level.dimension())) {
         ServerLevel oldLevel = level.getServer().getLevel(this.ml$ticketDim);
         if (oldLevel != null) {
            TridentTickets.remove(oldLevel, new ChunkPos(this.ml$ticketChunkX, this.ml$ticketChunkZ), this.ml$ticketRadius);
         }
         this.ml$ticketRadius = -1;
         this.ml$ticketChunkX = Integer.MIN_VALUE;
         this.ml$ticketChunkZ = Integer.MIN_VALUE;
         this.ml$ticketDim = null;
      }

      if (!cfg.chunkLoading) {
         if (this.ml$ticketRadius >= 0) {
            TridentTickets.remove(level, new ChunkPos(this.ml$ticketChunkX, this.ml$ticketChunkZ), this.ml$ticketRadius);
            this.ml$ticketRadius = -1;
            this.ml$ticketChunkX = Integer.MIN_VALUE;
            this.ml$ticketChunkZ = Integer.MIN_VALUE;
            this.ml$ticketDim = null;
         }
      } else {
         ChunkPos pos = self.chunkPosition();
         int radius = cfg.chunkLoadRadius;
         boolean moved = pos.x() != this.ml$ticketChunkX || pos.z() != this.ml$ticketChunkZ || radius != this.ml$ticketRadius;
         if (moved) {
            if (this.ml$ticketRadius >= 0) {
               TridentTickets.remove(level, new ChunkPos(this.ml$ticketChunkX, this.ml$ticketChunkZ), this.ml$ticketRadius);
            }

            TridentTickets.add(level, pos, radius);
            this.ml$ticketChunkX = pos.x();
            this.ml$ticketChunkZ = pos.z();
            this.ml$ticketRadius = radius;
            this.ml$ticketTimer = 0;
            this.ml$ticketDim = level.dimension();
         } else {
            if (++this.ml$ticketTimer >= 20) {
               this.ml$ticketTimer = 0;
               TridentTickets.add(level, pos, radius);
               this.ml$ticketDim = level.dimension();
            }
         }
      }
   }

   @Unique
   private void manualLoyalty$returnToOwner(Entity owner) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      self.setPos(owner.getX(), owner.getY() + 1.0, owner.getZ());
      self.setDeltaMovement(Vec3.ZERO);
      this.dealtDamage = true;
   }

   @Inject(method = "onHitEntity", at = @At("TAIL"))
   private void manualLoyalty$allWeatherOnEntity(EntityHitResult hitResult, CallbackInfo ci) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      ThrownTrident self = (ThrownTrident)(Object)this;
      if (self.level() instanceof ServerLevel level) {
         TridentFlightManager.endFlightByTrident(self);
         if (cfg.autoKillMode == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS
            && cfg.manualLoyalty
            && !this.manualLoyalty$isSentinel()
            && this.ml$combatTarget == null
            && hitResult.getEntity() instanceof Mob mob
            && mob.isAlive()
            && SentinelManager.isEligibleTarget(cfg, mob)) {
            ((Entity)(Object)this).getEntityData().set(MANUAL_WAITING, true);
            this.manualLoyalty$setSentinel(true);
            this.ml$sentinelFlightTicks = 0;
            this.ml$combatTarget = mob.getUUID();
            this.ml$combatOrigin = self.position();
            this.ml$combatTicks = 0;
            if (cfg.sentinelAnchorMode) {
               this.ml$anchorPos = self.position();
            }

            this.ml$debug("manual->combat", "target=" + mob.getName().getString());
         }

         this.manualLoyalty$sentinelStrike(level, hitResult.getEntity(), ml$ownerPlayer(self));
         if (cfg.allWeatherChanneling && !level.isThundering()) {
            Entity victim = hitResult.getEntity();
            if (victim != null && victim != self.getOwner()) {
               if (ChannelingHelper.hasChanneling(self.getWeaponItem())) {
                  BlockPos strikeAt = victim.blockPosition();
                  if (ChannelingHelper.canSeeSky(level, strikeAt)) {
                     if (cfg.lightningPlayerSafe) {
                        ChannelingHelper.strikeEntity(level, victim, ml$ownerPlayer(self), true);
                     } else {
                        ChannelingHelper.strike(level, Vec3.atBottomCenterOf(strikeAt), ml$ownerPlayer(self));
                     }
                  }
               }
            }
         }
      }
   }

   private void manualLoyalty$sentinelStrike(ServerLevel level, Entity victim, ServerPlayer owner) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (this.manualLoyalty$isSentinel() && cfg.sentinelLightning) {
         if (cfg.lightningPlayerSafe) {
            ChannelingHelper.strikeEntity(level, victim, owner, cfg.sentinelLightningDamage);
         } else {
            ChannelingHelper.strike(level, victim.position(), owner, !cfg.sentinelLightningDamage);
         }
      }
   }

   @Inject(method = "hitBlockEnchantmentEffects", at = @At("HEAD"))
   private void manualLoyalty$allWeatherOnBlock(ServerLevel level, BlockHitResult hitResult, ItemStack stack, CallbackInfo ci) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      if (cfg.channelingOnLightningRod && !level.isThundering()) {
         BlockPos pos = hitResult.getBlockPos();
         if (level.getBlockState(pos).is(BlockTags.LIGHTNING_RODS)) {
            if (ChannelingHelper.hasChanneling(stack) && ChannelingHelper.canSeeSky(level, pos)) {
               ThrownTrident self = (ThrownTrident)(Object)this;
               ChannelingHelper.strike(level, Vec3.atBottomCenterOf(pos), ml$ownerPlayer(self));
            }
         }
      }
   }

   @Unique
   private static ServerPlayer ml$ownerPlayer(ThrownTrident trident) {
      return trident.getOwner() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
   }

   @Override
   public void manualLoyalty$recall() {
      ((Entity)(Object)this).getEntityData().set(MANUAL_WAITING, false);
      this.dealtDamage = true;
      this.manualLoyalty$setSentinel(false);
      TridentFlightManager.endFlightByTrident((ThrownTrident)(Object)this);
   }

   @Override
   public boolean manualLoyalty$isWaiting() {
      return (Boolean)((Entity)(Object)this).getEntityData().get(MANUAL_WAITING);
   }

   @Override
   public void manualLoyalty$setSentinel(boolean active) {
      ((Entity)(Object)this).getEntityData().set(SENTINEL_ACTIVE, active);
   }

   @Override
   public boolean manualLoyalty$isSentinel() {
      return (Boolean)((Entity)(Object)this).getEntityData().get(SENTINEL_ACTIVE);
   }

   @Unique
   private void ml$debug(String phase, String extra) {
      if (ChamadoDoMarConfig.get().sentinelDebug) {
         ThrownTrident self = (ThrownTrident)(Object)this;
         Entity o = self.getOwner();
         ml$LOG.info(
            "[sentinel] {} id={} pos=({},{},{}) waiting={} sentinel={} dealt={} inGround={} cd={} owner={} {}",
            new Object[]{
               phase,
               self.getId(),
               String.format("%.1f", self.getX()),
               String.format("%.1f", self.getY()),
               String.format("%.1f", self.getZ()),
               this.manualLoyalty$isWaiting(),
               this.manualLoyalty$isSentinel(),
               this.dealtDamage,
               ((AbstractArrowAccessor)this).manualLoyalty$isInGround(),
               this.ml$sentinelCooldown,
               o == null ? "null" : o.getName().getString(),
               extra == null ? "" : extra
            }
         );
      }
   }

   @Override
   public boolean manualLoyalty$canEngageSentinel() {
      if (ChamadoDoMarConfig.get().sentinelTestMode
         && !this.manualLoyalty$isWaiting()
         && !this.manualLoyalty$isSentinel()
         && this.ml$sentinelCooldown == 0
         && ((AbstractArrowAccessor)this).manualLoyalty$isInGround()
         && this.dealtDamage
         && ((ThrownTrident)(Object)this).getOwner() != null) {
         ((Entity)(Object)this).getEntityData().set(MANUAL_WAITING, true);
         this.dealtDamage = false;
         this.ml$sentinelCooldown = 0;
         this.ml$debug("engage-promote", null);
      }

      return this.manualLoyalty$isWaiting() && !this.manualLoyalty$isSentinel() && this.ml$sentinelCooldown == 0;
   }

   @Override
   public void manualLoyalty$launchSentinelAttack(Entity target) {
      ThrownTrident self = (ThrownTrident)(Object)this;
      this.dealtDamage = false;
      ((AbstractArrowAccessor)this).manualLoyalty$setInGround(false);
      ((AbstractArrowAccessor)this).manualLoyalty$setInGroundTime(0);
      this.manualLoyalty$setSentinel(true);
      this.ml$sentinelFlightTicks = 0;
      self.setNoPhysics(false);
      this.manualLoyalty$aimAt(self, target);
      Vec3 cur = self.getDeltaMovement();
      if (cur.y < 0.25) {
         self.setDeltaMovement(cur.add(0.0, 0.25 - cur.y, 0.0));
      }

      this.ml$combatTarget = target.getUUID();
      this.ml$combatOrigin = self.position();
      this.ml$combatTicks = 0;
      if (ChamadoDoMarConfig.get().sentinelAnchorMode) {
         this.ml$anchorPos = self.position();
      }

      this.ml$debug("launch", "target=" + target.getName().getString());
      if (self.level() instanceof ServerLevel level) {
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, self.getX(), self.getY() + 0.3, self.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
      }

      self.playSound((SoundEvent)SoundEvents.TRIDENT_THROW.value(), 1.0F, 0.8F);
   }

   @Unique
   private void ml$aimAtPos(ThrownTrident self, Vec3 pos) {
      Vec3 toTarget = pos.subtract(self.position());
      double dist = toTarget.length();
      double speed = Math.min(2.2, Math.max(0.15, dist * 0.4));
      Vec3 velocity = toTarget.normalize().scale(speed);
      self.setDeltaMovement(velocity);
      double horiz = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
      self.setYRot((float)(Math.atan2(velocity.z, velocity.x) * (180.0 / Math.PI)) - 90.0F);
      self.setXRot((float)(-(Math.atan2(velocity.y, horiz) * (180.0 / Math.PI))));
   }

   @Unique
   private void manualLoyalty$aimAt(ThrownTrident self, Entity target) {
      Vec3 aim = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
      Vec3 predicted = aim.add(target.getDeltaMovement().scale(self.position().distanceTo(aim) / 2.2));
      Vec3 toTarget = predicted.subtract(self.position());
      double dist = toTarget.length();
      double speed = Math.min(2.2, Math.max(0.15, dist * 0.4));
      Vec3 dir = toTarget.normalize();
      Vec3 velocity = dir.scale(speed);
      self.setDeltaMovement(velocity);
      double horiz = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
      self.setYRot((float)(Math.atan2(velocity.z, velocity.x) * (180.0 / Math.PI)) - 90.0F);
      self.setXRot((float)(-(Math.atan2(velocity.y, horiz) * (180.0 / Math.PI))));
   }
}
