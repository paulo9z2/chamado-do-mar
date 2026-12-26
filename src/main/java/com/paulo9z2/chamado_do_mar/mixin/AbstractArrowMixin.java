package com.paulo9z2.chamado_do_mar.mixin;

import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import com.paulo9z2.chamado_do_mar.util.TridentFlightManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// F1 (3.1.0): modo solido — o tridente arremessado destroi o bloco que acerta (com drops,
// forca da mao, como a destruicao forcada vanilla) e segue voando. Blocos indestrutiveis
// (getDestroySpeed < 0: bedrock etc.) ficam intactos e o tridente "atravessa" (avanco
// de posicao alem da face). Em 26.3 o hook do tridente no bloco e AbstractArrow#onHitBlock
// (o Projectile#onHitBlock base so delega pro bloco). Bytecode verificado: 26.3.
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
   @Unique
   @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
   private void chamadoDoMar$solidModeOnHit(BlockHitResult hitResult, CallbackInfo ci) {
      // AbstractArrow cobre arrows normais tambem — so age sobre tridentes (cast via Object,
      // estilo da casa: this num mixin compila como a classe do mixin, nao como o target)
      Object self = (Object)(this);
      if (!(self instanceof ThrownTrident trident)) {
         return;
      } else {
         ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
         if (!cfg.tridentSolidMode) {
            return;
         } else {
            Vec3 vel = trident.getDeltaMovement();
            // Tridente parado/lanzado devagar: comportamento normal (nao escava o chao tick a tick)
            if (vel.lengthSqr() < 0.05D) {
               return;
            } else if (!(trident.level() instanceof ServerLevel serverLevel)) {
               return;
            } else {
               BlockPos pos = hitResult.getBlockPos();
               BlockState state = serverLevel.getBlockState(pos);
               if (state.isAir()) {
                  return;
               } else if (state.getDestroySpeed(serverLevel, pos) < 0.0F) {
                  // Indestrutivel: intacto, tridente atravessa (avanca 1 bloco alem da face)
                  Vec3 dir = vel.normalize();
                  Vec3 through = trident.position().add(dir.x, dir.y, dir.z);
                  trident.setPos(through);
                  ci.cancel();
                  return;
               } else {
                  // Quebravel: destroi + drops (particulas + GameEvent.BLOCK_DESTROY ja vem
                  // dentro do destroyBlock em 26.3), tridente segue — proximo tick perfura o proximo
                  serverLevel.destroyBlock(pos, true, (Entity)trident, 0);
                  ci.cancel();
               }
            }
         }
      }
   }

   @Inject(method = "onHitBlock", at = @At("RETURN"))
   private void chamadoDoMar$endFlightOnHitBlock(BlockHitResult hitResult, CallbackInfo ci) {
      if ((Object)this instanceof ThrownTrident trident && trident.level() instanceof ServerLevel) {
         TridentFlightManager.endFlightByTrident(trident);
      }
   }

   // O tridente em voo acompanha o dono de perto e pode acertar o proprio dono depois
   // de sair da hitbox inicial, o que encerrava o voo. Ignora o dono enquanto for o tridente ativo do voo.
   @Inject(method = "canHitEntity", at = @At("HEAD"), cancellable = true)
   private void chamadoDoMar$ignoreOwnerDuringFlight(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      if (entity != null
         && (Object)this instanceof ThrownTrident trident
         && entity == trident.getOwner()
         && TridentFlightManager.isActiveFlightTrident(trident)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
   private void chamadoDoMar$ignoreOwnerHitDuringFlight(EntityHitResult hitResult, CallbackInfo ci) {
      if (hitResult != null
         && (Object)this instanceof ThrownTrident trident
         && hitResult.getEntity() == trident.getOwner()
         && TridentFlightManager.isActiveFlightTrident(trident)) {
         ci.cancel();
      }
   }
}
