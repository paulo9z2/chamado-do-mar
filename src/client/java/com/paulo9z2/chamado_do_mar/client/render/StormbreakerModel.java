package com.paulo9z2.chamado_do_mar.client.render;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

public class StormbreakerModel extends Model<Unit> {
   public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("chamado_do_mar", "textures/item/trident_stormbreaker.png");
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "stormbreaker"), "main");
   public static final float RENDER_SCALE = 0.25F;

   public StormbreakerModel(ModelPart root) {
      super(root, RenderTypes::entitySolid);
   }

   public static LayerDefinition createLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("shaft_c", CubeListBuilder.create().texOffs(1, 2).addBox(-17.0F, -20.0F, -2.0F, 5.0F, 76.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "shaft_b0",
         CubeListBuilder.create().texOffs(23, 2).addBox(-13.0F, -76.0F, 2.0F, 2.0F, 76.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 56.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_b1",
         CubeListBuilder.create().texOffs(23, 2).addBox(-13.0F, -76.0F, -4.0F, 2.0F, 76.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 56.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_b2",
         CubeListBuilder.create().texOffs(23, 2).addBox(-19.0F, -76.0F, 2.0F, 2.0F, 76.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 56.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_b3",
         CubeListBuilder.create().texOffs(23, 2).addBox(-19.0F, -76.0F, -4.0F, 2.0F, 76.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 56.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("grip_c", CubeListBuilder.create().texOffs(235, 2).addBox(-18.0F, 24.0F, -3.0F, 6.0F, 28.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "grip_b0",
         CubeListBuilder.create().texOffs(261, 2).addBox(-13.0F, -28.0F, 2.0F, 3.0F, 28.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 52.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_b1",
         CubeListBuilder.create().texOffs(261, 2).addBox(-13.0F, -28.0F, -4.0F, 3.0F, 28.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 52.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_b2",
         CubeListBuilder.create().texOffs(261, 2).addBox(-19.0F, -28.0F, 2.0F, 3.0F, 28.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 52.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_b3",
         CubeListBuilder.create().texOffs(261, 2).addBox(-19.0F, -28.0F, -4.0F, 3.0F, 28.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 52.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("grip_band_lo_c", CubeListBuilder.create().texOffs(265, 168).addBox(-17.0F, 39.0F, -2.0F, 5.0F, 1.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "grip_band_lo_b0",
         CubeListBuilder.create().texOffs(125, 197).addBox(-13.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 40.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_band_lo_b1",
         CubeListBuilder.create().texOffs(125, 197).addBox(-13.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 40.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_band_lo_b2",
         CubeListBuilder.create().texOffs(125, 197).addBox(-19.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 40.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_band_lo_b3",
         CubeListBuilder.create().texOffs(125, 197).addBox(-19.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 40.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("grip_band_hi_c", CubeListBuilder.create().texOffs(265, 168).addBox(-17.0F, 24.0F, -2.0F, 5.0F, 1.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "grip_band_hi_b0",
         CubeListBuilder.create().texOffs(125, 197).addBox(-13.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 25.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_band_hi_b1",
         CubeListBuilder.create().texOffs(125, 197).addBox(-13.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 25.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_band_hi_b2",
         CubeListBuilder.create().texOffs(125, 197).addBox(-19.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 25.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "grip_band_hi_b3",
         CubeListBuilder.create().texOffs(125, 197).addBox(-19.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 25.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("shaft_band_c", CubeListBuilder.create().texOffs(211, 134).addBox(-18.0F, 11.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "shaft_band_b0",
         CubeListBuilder.create().texOffs(237, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 13.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_band_b1",
         CubeListBuilder.create().texOffs(237, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 13.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_band_b2",
         CubeListBuilder.create().texOffs(237, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 13.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_band_b3",
         CubeListBuilder.create().texOffs(237, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 13.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("shaft_band_lo_c", CubeListBuilder.create().texOffs(211, 134).addBox(-18.0F, 17.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "shaft_band_lo_b0",
         CubeListBuilder.create().texOffs(237, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 19.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_band_lo_b1",
         CubeListBuilder.create().texOffs(237, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 19.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_band_lo_b2",
         CubeListBuilder.create().texOffs(237, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 19.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "shaft_band_lo_b3",
         CubeListBuilder.create().texOffs(237, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, 19.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("gem_stone_shaft", CubeListBuilder.create().texOffs(195, 134).addBox(-16.0F, -5.0F, 2.0F, 2.0F, 3.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild("gem_stone_grip", CubeListBuilder.create().texOffs(251, 134).addBox(-16.0F, 36.0F, 2.0F, 2.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild("butt_c", CubeListBuilder.create().texOffs(199, 168).addBox(-17.0F, 56.0F, -2.0F, 5.0F, 2.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "butt_b0",
         CubeListBuilder.create().texOffs(275, 2).addBox(-13.0F, -2.0F, 2.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 58.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "butt_b1",
         CubeListBuilder.create().texOffs(275, 2).addBox(-13.0F, -2.0F, -4.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 58.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "butt_b2",
         CubeListBuilder.create().texOffs(275, 2).addBox(-19.0F, -2.0F, 2.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 58.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "butt_b3",
         CubeListBuilder.create().texOffs(275, 2).addBox(-19.0F, -2.0F, -4.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 58.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("butt_disc_c", CubeListBuilder.create().texOffs(135, 197).addBox(-17.0F, 58.0F, -2.0F, 4.0F, 1.0F, 4.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "butt_disc_b0",
         CubeListBuilder.create().texOffs(153, 197).addBox(-14.0F, -1.0F, 1.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 59.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "butt_disc_b1",
         CubeListBuilder.create().texOffs(153, 197).addBox(-14.0F, -1.0F, -3.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 59.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "butt_disc_b2",
         CubeListBuilder.create().texOffs(153, 197).addBox(-18.0F, -1.0F, 1.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 59.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "butt_disc_b3",
         CubeListBuilder.create().texOffs(153, 197).addBox(-18.0F, -1.0F, -3.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 59.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("rope_0_c", CubeListBuilder.create().texOffs(221, 168).addBox(-18.0F, -8.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "rope_0_b0",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -6.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_0_b1",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -6.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_0_b2",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -6.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_0_b3",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -6.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("rope_1_c", CubeListBuilder.create().texOffs(221, 168).addBox(-18.0F, -10.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "rope_1_b0",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -8.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_1_b1",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -8.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_1_b2",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -8.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_1_b3",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -8.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("rope_2_c", CubeListBuilder.create().texOffs(221, 168).addBox(-18.0F, -12.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "rope_2_b0",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_2_b1",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_2_b2",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_2_b3",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("rope_3_c", CubeListBuilder.create().texOffs(221, 168).addBox(-18.0F, -14.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "rope_3_b0",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_3_b1",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_3_b2",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_3_b3",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("rope_4_c", CubeListBuilder.create().texOffs(221, 168).addBox(-18.0F, -16.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "rope_4_b0",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -14.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_4_b1",
         CubeListBuilder.create().texOffs(269, 134).addBox(-12.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -14.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_4_b2",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, 3.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -14.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "rope_4_b3",
         CubeListBuilder.create().texOffs(269, 134).addBox(-20.0F, -2.0F, -5.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-15.0F, -14.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(147, 146).addBox(-22.0F, -21.0F, -7.0F, 14.0F, 5.0F, 14.0F), PartPose.ZERO);
      root.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(1, 85).addBox(-24.0F, -48.0F, -10.0F, 18.0F, 27.0F, 20.0F), PartPose.ZERO);
      root.addOrReplaceChild("eye_plate_f", CubeListBuilder.create().texOffs(189, 85).addBox(-21.0F, -44.0F, 10.0F, 12.0F, 20.0F, 2.0F), PartPose.ZERO);
      root.addOrReplaceChild("eye_plate_b", CubeListBuilder.create().texOffs(189, 85).addBox(-21.0F, -44.0F, -12.0F, 12.0F, 20.0F, 2.0F), PartPose.ZERO);
      root.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(1, 168).addBox(-25.0F, -53.0F, -11.0F, 20.0F, 5.0F, 22.0F), PartPose.ZERO);
      root.addOrReplaceChild("crown_top", CubeListBuilder.create().texOffs(1, 197).addBox(-24.0F, -55.0F, -10.0F, 18.0F, 2.0F, 20.0F), PartPose.ZERO);
      root.addOrReplaceChild("crown_plate_f", CubeListBuilder.create().texOffs(159, 134).addBox(-23.0F, -52.0F, 11.0F, 16.0F, 4.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("crown_plate_b", CubeListBuilder.create().texOffs(159, 134).addBox(-23.0F, -52.0F, -12.0F, 16.0F, 4.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "crown_chamf_f",
         CubeListBuilder.create().texOffs(79, 197).addBox(-15.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-25.0F, -53.0F, 11.0F, -0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "crown_chamf_b",
         CubeListBuilder.create().texOffs(79, 197).addBox(-15.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-25.0F, -53.0F, -11.0F, 0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild("crown_low", CubeListBuilder.create().texOffs(87, 168).addBox(-24.0F, -21.0F, -10.0F, 18.0F, 5.0F, 20.0F), PartPose.ZERO);
      root.addOrReplaceChild("blade_root", CubeListBuilder.create().texOffs(175, 2).addBox(-6.0F, -49.0F, -7.0F, 15.0F, 29.0F, 14.0F), PartPose.ZERO);
      root.addOrReplaceChild("blade_mid", CubeListBuilder.create().texOffs(119, 2).addBox(8.0F, -51.0F, -6.0F, 15.0F, 33.0F, 12.0F), PartPose.ZERO);
      root.addOrReplaceChild("blade_edge", CubeListBuilder.create().texOffs(33, 2).addBox(22.0F, -52.0F, -5.0F, 12.0F, 36.0F, 10.0F), PartPose.ZERO);
      root.addOrReplaceChild("cutting", CubeListBuilder.create().texOffs(79, 2).addBox(34.0F, -52.0F, -4.0F, 4.0F, 36.0F, 8.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "edge_bev_f",
         CubeListBuilder.create().texOffs(105, 2).addBox(-16.0F, -36.0F, -2.0F, 3.0F, 36.0F, 3.0F),
         PartPose.offsetAndRotation(34.0F, -16.0F, -4.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "edge_bev_b",
         CubeListBuilder.create().texOffs(105, 2).addBox(-16.0F, -36.0F, -1.0F, 3.0F, 36.0F, 3.0F),
         PartPose.offsetAndRotation(34.0F, -16.0F, 4.0F, 0.0F, -0.7854F, 0.0F)
      );
      root.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(1, 146).addBox(-6.0F, -56.0F, -6.0F, 23.0F, 8.0F, 12.0F), PartPose.ZERO);
      root.addOrReplaceChild("horn_tip", CubeListBuilder.create().texOffs(241, 85).addBox(15.0F, -59.0F, -5.0F, 12.0F, 7.0F, 10.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "horn_cut",
         CubeListBuilder.create().texOffs(251, 146).addBox(-15.0F, -2.0F, -4.0F, 9.0F, 4.0F, 8.0F),
         PartPose.offsetAndRotation(26.0F, -54.0F, 0.0F, 0.0F, 0.0F, 0.4887F)
      );
      root.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(73, 146).addBox(-6.0F, -20.0F, -6.0F, 24.0F, 8.0F, 12.0F), PartPose.ZERO);
      root.addOrReplaceChild("beard_tip", CubeListBuilder.create().texOffs(205, 146).addBox(16.0F, -16.0F, -5.0F, 12.0F, 5.0F, 10.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "beard_cut",
         CubeListBuilder.create().texOffs(165, 168).addBox(-15.0F, -1.0F, -4.0F, 8.0F, 4.0F, 8.0F),
         PartPose.offsetAndRotation(27.0F, -15.0F, 0.0F, 0.0F, 0.0F, -0.4189F)
      );
      root.addOrReplaceChild("rib_f", CubeListBuilder.create().texOffs(1, 134).addBox(-5.0F, -41.0F, 7.0F, 34.0F, 9.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("rib_b", CubeListBuilder.create().texOffs(73, 134).addBox(-5.0F, -41.0F, -8.0F, 34.0F, 9.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("rib_tip_f", CubeListBuilder.create().texOffs(145, 134).addBox(28.0F, -39.0F, 7.0F, 5.0F, 5.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("rib_tip_b", CubeListBuilder.create().texOffs(145, 134).addBox(28.0F, -39.0F, -8.0F, 5.0F, 5.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("poll", CubeListBuilder.create().texOffs(79, 85).addBox(-33.0F, -47.0F, -8.0F, 6.0F, 25.0F, 16.0F), PartPose.ZERO);
      root.addOrReplaceChild("poll_neck", CubeListBuilder.create().texOffs(125, 85).addBox(-27.0F, -45.0F, -6.0F, 4.0F, 21.0F, 12.0F), PartPose.ZERO);
      root.addOrReplaceChild("poll_face", CubeListBuilder.create().texOffs(159, 85).addBox(-35.0F, -45.0F, -6.0F, 2.0F, 21.0F, 12.0F), PartPose.ZERO);
      root.addOrReplaceChild("poll_plate", CubeListBuilder.create().texOffs(219, 85).addBox(-37.0F, -42.0F, -4.0F, 2.0F, 15.0F, 8.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "poll_bev_tf",
         CubeListBuilder.create().texOffs(163, 197).addBox(-15.0F, 0.0F, -1.0F, 6.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-33.0F, -47.0F, 8.0F, -0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "poll_bev_tb",
         CubeListBuilder.create().texOffs(163, 197).addBox(-15.0F, 0.0F, -1.0F, 6.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(-33.0F, -47.0F, -8.0F, 0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "poll_bev_bf",
         CubeListBuilder.create().texOffs(247, 168).addBox(-15.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-33.0F, -22.0F, 8.0F, 0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "poll_bev_bb",
         CubeListBuilder.create().texOffs(247, 168).addBox(-15.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-33.0F, -22.0F, -8.0F, -0.7854F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 288, 288);
   }
}
