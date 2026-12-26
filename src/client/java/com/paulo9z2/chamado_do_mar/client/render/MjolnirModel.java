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

public class MjolnirModel extends Model<Unit> {
   public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("chamado_do_mar", "textures/item/trident_mjolnir.png");
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "mjolnir"), "main");
   public static final float RENDER_SCALE = 0.25F;

   public MjolnirModel(ModelPart root) {
      super(root, RenderTypes::entitySolid);
   }

   public static LayerDefinition createLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(63, 2).addBox(-21.0F, -42.0F, -11.0F, 42.0F, 28.0F, 22.0F), PartPose.ZERO);
      root.addOrReplaceChild("top_plate", CubeListBuilder.create().texOffs(1, 133).addBox(-22.0F, -44.0F, -12.0F, 44.0F, 2.0F, 24.0F), PartPose.ZERO);
      root.addOrReplaceChild("bottom_plate", CubeListBuilder.create().texOffs(1, 161).addBox(-22.0F, -14.0F, -12.0F, 44.0F, 2.0F, 24.0F), PartPose.ZERO);
      root.addOrReplaceChild("panel_front", CubeListBuilder.create().texOffs(53, 56).addBox(-18.0F, -40.0F, 11.0F, 36.0F, 24.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("panel_back", CubeListBuilder.create().texOffs(53, 56).addBox(-18.0F, -40.0F, -12.0F, 36.0F, 24.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_f_t", CubeListBuilder.create().texOffs(95, 112).addBox(-19.0F, -42.0F, 11.0F, 38.0F, 2.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_f_d", CubeListBuilder.create().texOffs(95, 112).addBox(-19.0F, -16.0F, 11.0F, 38.0F, 2.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_f_l", CubeListBuilder.create().texOffs(193, 2).addBox(-20.0F, -42.0F, 11.0F, 2.0F, 28.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_f_r", CubeListBuilder.create().texOffs(193, 2).addBox(18.0F, -42.0F, 11.0F, 2.0F, 28.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_b_t", CubeListBuilder.create().texOffs(95, 112).addBox(-19.0F, -42.0F, -12.0F, 38.0F, 2.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_b_d", CubeListBuilder.create().texOffs(95, 112).addBox(-19.0F, -16.0F, -12.0F, 38.0F, 2.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_b_l", CubeListBuilder.create().texOffs(193, 2).addBox(-20.0F, -42.0F, -12.0F, 2.0F, 28.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("frame_b_r", CubeListBuilder.create().texOffs(193, 2).addBox(18.0F, -42.0F, -12.0F, 2.0F, 28.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild("cap_l", CubeListBuilder.create().texOffs(1, 56).addBox(-24.0F, -44.0F, -11.0F, 3.0F, 32.0F, 22.0F), PartPose.ZERO);
      root.addOrReplaceChild("cap_r", CubeListBuilder.create().texOffs(1, 56).addBox(21.0F, -44.0F, -11.0F, 3.0F, 32.0F, 22.0F), PartPose.ZERO);
      root.addOrReplaceChild("cap_l_panel", CubeListBuilder.create().texOffs(201, 2).addBox(-25.0F, -40.0F, -8.0F, 1.0F, 24.0F, 16.0F), PartPose.ZERO);
      root.addOrReplaceChild("cap_r_panel", CubeListBuilder.create().texOffs(201, 2).addBox(24.0F, -40.0F, -8.0F, 1.0F, 24.0F, 16.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "chamf_tf",
         CubeListBuilder.create().texOffs(151, 56).addBox(0.0F, -2.0F, -1.0F, 44.0F, 3.0F, 2.0F),
         PartPose.offsetAndRotation(-22.0F, -44.0F, 12.0F, -0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_tb",
         CubeListBuilder.create().texOffs(151, 56).addBox(0.0F, -2.0F, -1.0F, 44.0F, 3.0F, 2.0F),
         PartPose.offsetAndRotation(-22.0F, -44.0F, -12.0F, 0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_bf",
         CubeListBuilder.create().texOffs(1, 112).addBox(0.0F, -1.0F, -1.0F, 44.0F, 3.0F, 2.0F),
         PartPose.offsetAndRotation(-22.0F, -12.0F, 12.0F, -0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_bb",
         CubeListBuilder.create().texOffs(1, 112).addBox(0.0F, -1.0F, -1.0F, 44.0F, 3.0F, 2.0F),
         PartPose.offsetAndRotation(-22.0F, -12.0F, -12.0F, 0.7854F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_v_ff",
         CubeListBuilder.create().texOffs(29, 2).addBox(-4.0F, -32.0F, -4.0F, 8.0F, 32.0F, 8.0F),
         PartPose.offsetAndRotation(21.0F, -12.0F, 11.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_v_bf",
         CubeListBuilder.create().texOffs(29, 2).addBox(-4.0F, -32.0F, -4.0F, 8.0F, 32.0F, 8.0F),
         PartPose.offsetAndRotation(21.0F, -12.0F, -11.0F, 0.0F, -0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_v_fb",
         CubeListBuilder.create().texOffs(29, 2).addBox(-4.0F, -32.0F, -4.0F, 8.0F, 32.0F, 8.0F),
         PartPose.offsetAndRotation(-21.0F, -12.0F, 11.0F, 0.0F, 2.3562F, 0.0F)
      );
      root.addOrReplaceChild(
         "chamf_v_bb",
         CubeListBuilder.create().texOffs(29, 2).addBox(-4.0F, -32.0F, -4.0F, 8.0F, 32.0F, 8.0F),
         PartPose.offsetAndRotation(-21.0F, -12.0F, -11.0F, 0.0F, -2.3562F, 0.0F)
      );
      root.addOrReplaceChild("top_disc_c", CubeListBuilder.create().texOffs(1, 119).addBox(-4.0F, -47.0F, -4.0F, 9.0F, 3.0F, 9.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "top_disc_b0",
         CubeListBuilder.create().texOffs(39, 119).addBox(3.0F, -3.0F, 3.0F, 4.0F, 3.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -44.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_disc_b1",
         CubeListBuilder.create().texOffs(39, 119).addBox(3.0F, -3.0F, -7.0F, 4.0F, 3.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -44.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_disc_b2",
         CubeListBuilder.create().texOffs(39, 119).addBox(-7.0F, -3.0F, 3.0F, 4.0F, 3.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -44.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_disc_b3",
         CubeListBuilder.create().texOffs(39, 119).addBox(-7.0F, -3.0F, -7.0F, 4.0F, 3.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -44.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("top_ring_c", CubeListBuilder.create().texOffs(91, 119).addBox(-3.0F, -49.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "top_ring_b0",
         CubeListBuilder.create().texOffs(175, 112).addBox(2.0F, -2.0F, 2.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -47.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_ring_b1",
         CubeListBuilder.create().texOffs(175, 112).addBox(2.0F, -2.0F, -4.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -47.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_ring_b2",
         CubeListBuilder.create().texOffs(175, 112).addBox(-4.0F, -2.0F, 2.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -47.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_ring_b3",
         CubeListBuilder.create().texOffs(175, 112).addBox(-4.0F, -2.0F, -4.0F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -47.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("top_boss_c", CubeListBuilder.create().texOffs(189, 112).addBox(-1.0F, -51.0F, -1.0F, 3.0F, 2.0F, 3.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "top_boss_b0",
         CubeListBuilder.create().texOffs(247, 2).addBox(2.0F, -2.0F, 2.0F, 1.0F, 2.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -49.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_boss_b1",
         CubeListBuilder.create().texOffs(247, 2).addBox(2.0F, -2.0F, -2.0F, 1.0F, 2.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -49.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_boss_b2",
         CubeListBuilder.create().texOffs(247, 2).addBox(-2.0F, -2.0F, 2.0F, 1.0F, 2.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -49.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "top_boss_b3",
         CubeListBuilder.create().texOffs(247, 2).addBox(-2.0F, -2.0F, -2.0F, 1.0F, 2.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -49.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("handle_c", CubeListBuilder.create().texOffs(1, 2).addBox(-2.0F, -14.0F, -2.0F, 4.0F, 48.0F, 4.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "handle_b0",
         CubeListBuilder.create().texOffs(19, 2).addBox(2.0F, -48.0F, 2.0F, 2.0F, 48.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 34.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "handle_b1",
         CubeListBuilder.create().texOffs(19, 2).addBox(2.0F, -48.0F, -4.0F, 2.0F, 48.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 34.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "handle_b2",
         CubeListBuilder.create().texOffs(19, 2).addBox(-4.0F, -48.0F, 2.0F, 2.0F, 48.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 34.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "handle_b3",
         CubeListBuilder.create().texOffs(19, 2).addBox(-4.0F, -48.0F, -4.0F, 2.0F, 48.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 34.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("collar_hi_c", CubeListBuilder.create().texOffs(129, 56).addBox(-2.0F, -14.0F, -2.0F, 5.0F, 4.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "collar_hi_b0",
         CubeListBuilder.create().texOffs(237, 2).addBox(2.0F, -4.0F, 2.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "collar_hi_b1",
         CubeListBuilder.create().texOffs(237, 2).addBox(2.0F, -4.0F, -4.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "collar_hi_b2",
         CubeListBuilder.create().texOffs(237, 2).addBox(-4.0F, -4.0F, 2.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "collar_hi_b3",
         CubeListBuilder.create().texOffs(237, 2).addBox(-4.0F, -4.0F, -4.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("collar_ring_c", CubeListBuilder.create().texOffs(139, 119).addBox(-2.0F, -10.0F, -2.0F, 5.0F, 1.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "collar_ring_b0",
         CubeListBuilder.create().texOffs(245, 56).addBox(2.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "collar_ring_b1",
         CubeListBuilder.create().texOffs(245, 56).addBox(2.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "collar_ring_b2",
         CubeListBuilder.create().texOffs(245, 56).addBox(-4.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "collar_ring_b3",
         CubeListBuilder.create().texOffs(245, 56).addBox(-4.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("band_mid_c", CubeListBuilder.create().texOffs(161, 119).addBox(-2.0F, 11.0F, -2.0F, 5.0F, 1.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "band_mid_b0",
         CubeListBuilder.create().texOffs(217, 112).addBox(2.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "band_mid_b1",
         CubeListBuilder.create().texOffs(217, 112).addBox(2.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "band_mid_b2",
         CubeListBuilder.create().texOffs(217, 112).addBox(-4.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "band_mid_b3",
         CubeListBuilder.create().texOffs(217, 112).addBox(-4.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("band_low_c", CubeListBuilder.create().texOffs(161, 119).addBox(-2.0F, 27.0F, -2.0F, 5.0F, 1.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "band_low_b0",
         CubeListBuilder.create().texOffs(217, 112).addBox(2.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 28.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "band_low_b1",
         CubeListBuilder.create().texOffs(217, 112).addBox(2.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 28.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "band_low_b2",
         CubeListBuilder.create().texOffs(217, 112).addBox(-4.0F, -1.0F, 2.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 28.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "band_low_b3",
         CubeListBuilder.create().texOffs(217, 112).addBox(-4.0F, -1.0F, -4.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 28.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("pommel_c", CubeListBuilder.create().texOffs(129, 56).addBox(-2.0F, 34.0F, -2.0F, 5.0F, 4.0F, 5.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "pommel_b0",
         CubeListBuilder.create().texOffs(237, 2).addBox(2.0F, -4.0F, 2.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 38.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "pommel_b1",
         CubeListBuilder.create().texOffs(237, 2).addBox(2.0F, -4.0F, -4.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 38.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "pommel_b2",
         CubeListBuilder.create().texOffs(237, 2).addBox(-4.0F, -4.0F, 2.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 38.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "pommel_b3",
         CubeListBuilder.create().texOffs(237, 2).addBox(-4.0F, -4.0F, -4.0F, 2.0F, 4.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 38.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("pommel_disc_c", CubeListBuilder.create().texOffs(227, 112).addBox(-1.0F, 38.0F, -1.0F, 3.0F, 1.0F, 3.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "pommel_disc_b0",
         CubeListBuilder.create().texOffs(245, 56).addBox(1.0F, -1.0F, 1.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 39.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "pommel_disc_b1",
         CubeListBuilder.create().texOffs(245, 56).addBox(1.0F, -1.0F, -3.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 39.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "pommel_disc_b2",
         CubeListBuilder.create().texOffs(245, 56).addBox(-3.0F, -1.0F, 1.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 39.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild(
         "pommel_disc_b3",
         CubeListBuilder.create().texOffs(245, 56).addBox(-3.0F, -1.0F, -3.0F, 2.0F, 1.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 39.0F, 0.0F, 0.0F, 0.7854F, 0.0F)
      );
      root.addOrReplaceChild("clasp", CubeListBuilder.create().texOffs(57, 119).addBox(-4.0F, 39.0F, -4.0F, 8.0F, 3.0F, 8.0F), PartPose.ZERO);
      root.addOrReplaceChild("clasp_tip", CubeListBuilder.create().texOffs(117, 119).addBox(-2.0F, 42.0F, -3.0F, 4.0F, 2.0F, 6.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "strap_0",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(9.0F, 43.0F, 0.0F, 0.0F, 0.0F, -1.5708F)
      );
      root.addOrReplaceChild(
         "strap_1",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(9.0F, 40.0F, 0.0F, 0.0F, 0.0F, -1.9661F)
      );
      root.addOrReplaceChild(
         "strap_2",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(7.0F, 38.0F, 0.0F, 0.0F, 0.0F, -2.3368F)
      );
      root.addOrReplaceChild(
         "strap_3",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(5.0F, 36.0F, 0.0F, 0.0F, 0.0F, -2.675F)
      );
      root.addOrReplaceChild(
         "strap_4",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(2.0F, 35.0F, 0.0F, 0.0F, 0.0F, -2.989F)
      );
      root.addOrReplaceChild(
         "strap_5",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-2.0F, 35.0F, 0.0F, 0.0F, 0.0F, 2.989F)
      );
      root.addOrReplaceChild(
         "strap_6",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-5.0F, 36.0F, 0.0F, 0.0F, 0.0F, 2.675F)
      );
      root.addOrReplaceChild(
         "strap_7",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-7.0F, 38.0F, 0.0F, 0.0F, 0.0F, 2.3368F)
      );
      root.addOrReplaceChild(
         "strap_8",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-9.0F, 40.0F, 0.0F, 0.0F, 0.0F, 1.9661F)
      );
      root.addOrReplaceChild(
         "strap_9",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-9.0F, 43.0F, 0.0F, 0.0F, 0.0F, 1.5708F)
      );
      root.addOrReplaceChild(
         "strap_10",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-9.0F, 46.0F, 0.0F, 0.0F, 0.0F, 1.1755F)
      );
      root.addOrReplaceChild(
         "strap_11",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-7.0F, 48.0F, 0.0F, 0.0F, 0.0F, 0.8048F)
      );
      root.addOrReplaceChild(
         "strap_12",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-5.0F, 50.0F, 0.0F, 0.0F, 0.0F, 0.4666F)
      );
      root.addOrReplaceChild(
         "strap_13",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-2.0F, 51.0F, 0.0F, 0.0F, 0.0F, 0.1526F)
      );
      root.addOrReplaceChild(
         "strap_14",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(2.0F, 51.0F, 0.0F, 0.0F, 0.0F, -0.1526F)
      );
      root.addOrReplaceChild(
         "strap_15",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(5.0F, 50.0F, 0.0F, 0.0F, 0.0F, -0.4666F)
      );
      root.addOrReplaceChild(
         "strap_16",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(7.0F, 48.0F, 0.0F, 0.0F, 0.0F, -0.8048F)
      );
      root.addOrReplaceChild(
         "strap_17",
         CubeListBuilder.create().texOffs(203, 112).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(9.0F, 46.0F, 0.0F, 0.0F, 0.0F, -1.1755F)
      );
      return LayerDefinition.create(mesh, 256, 256);
   }
}
