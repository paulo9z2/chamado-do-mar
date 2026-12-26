package com.paulo9z2.chamado_do_mar.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.AABB;

public class LoyalTridentRenderer extends EntityRenderer<ThrownTrident, ThrownTridentRenderState> {
   private final LoyalTridentModel loyalModel;
   private final LoyalTridentModel loyalGlowModel;
   private final TridentModel vanillaModel;
   private final MjolnirModel mjolnirModel;
   private final StormbreakerModel stormbreakerModel;
   private final PercyTridentModel percyModel;
   private final PercyTridentModel percyGlowModel;

   public LoyalTridentRenderer(Context context) {
      super(context);
      this.loyalModel = new LoyalTridentModel(context.bakeLayer(LoyalTridentModel.LAYER));
      this.loyalGlowModel = new LoyalTridentModel(context.bakeLayer(LoyalTridentModel.GLOW_LAYER));
      this.vanillaModel = new TridentModel(context.bakeLayer(ModelLayers.TRIDENT));
      this.mjolnirModel = new MjolnirModel(context.bakeLayer(MjolnirModel.LAYER));
      this.stormbreakerModel = new StormbreakerModel(context.bakeLayer(StormbreakerModel.LAYER));
      this.percyModel = new PercyTridentModel(context.bakeLayer(PercyTridentModel.LAYER));
      this.percyGlowModel = new PercyTridentModel(context.bakeLayer(PercyTridentModel.GLOW_LAYER));
   }

   public ThrownTridentRenderState createRenderState() {
      return new ThrownTridentRenderState();
   }

   public void extractRenderState(ThrownTrident trident, ThrownTridentRenderState state, float partialTick) {
      super.extractRenderState(trident, state, partialTick);
      state.yRot = trident.getYRot(partialTick);
      state.xRot = trident.getXRot(partialTick);
      state.isFoil = trident.isFoil();
   }

   public void submit(ThrownTridentRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
      float scale = 1.0F;
      Model<Unit> model;
      Identifier texture;
      Model<Unit> glowModel = null;
      switch (ChamadoDoMarConfig.tridentModelStyle()) {
         case MJOLNIR:
            model = this.mjolnirModel;
            texture = MjolnirModel.TEXTURE;
            scale = 0.25F;
            break;
         case STORMBREAKER:
            model = this.stormbreakerModel;
            texture = StormbreakerModel.TEXTURE;
            scale = 0.25F;
            break;
         case PERCY:
            model = this.percyModel;
            texture = PercyTridentModel.TEXTURE;
            scale = 0.89F;
            glowModel = this.percyGlowModel;
            break;
         case VANILLA:
            model = this.vanillaModel;
            texture = TridentModel.TEXTURE;
            break;
         default:
            model = this.loyalModel;
            texture = LoyalTridentModel.TEXTURE;
            glowModel = this.loyalGlowModel;
      }

      poseStack.pushPose();
      poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
      poseStack.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
      if (scale != 1.0F) {
         poseStack.scale(scale, scale, scale);
      }

      if (state.isFoil) {
         collector.submitModel(
            model, Unit.INSTANCE, poseStack, RenderTypes.entitySolidGlint(texture), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor
         );
      } else {
         collector.submitModel(model, Unit.INSTANCE, poseStack, texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
         if (glowModel != null) {
            // Glow emissivo do Poseidon (anel/guarda/espigas/dentes) — pattern do Warden: translúcido sem luz
            collector.submitModel(
               glowModel, Unit.INSTANCE, poseStack, RenderTypes.entityTranslucentEmissive(texture), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor
            );
         }
      }

      poseStack.popPose();
      super.submit(state, poseStack, collector, cameraState);
   }

   protected AABB getBoundingBoxForCulling(ThrownTrident trident, float partialTick) {
      return super.getBoundingBoxForCulling(trident, partialTick).inflate(1.5);
   }
}
