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

public class LoyalTridentModel extends Model<Unit> {
   public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("chamado_do_mar", "textures/entity/trident/loyal_trident.png");
   public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "loyal_trident"), "main");
   public static final ModelLayerLocation GLOW_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("chamado_do_mar", "loyal_trident_glow"), "main");
   // Partes com light_emission no item (ring=6, guard=3, spike/prongs/tips=15) — viram a camada emissiva no thrown
   private static final java.util.Set<String> GLOW_PARTS = java.util.Set.of("ring", "guard", "spike_lo", "spike_hi", "prong_l", "prong_r", "prong_tip_l", "prong_tip_r");

   public LoyalTridentModel(ModelPart root) {
      super(root, RenderTypes::entitySolid);
   }

   public static LayerDefinition createLayer() {
      return LayerDefinition.create(buildMesh(), 64, 64);
   }

   public static LayerDefinition createGlowLayer() {
      MeshDefinition mesh = buildMesh();
      mesh.getRoot().retainPartsAndChildren(GLOW_PARTS);
      return LayerDefinition.create(mesh, 64, 64);
   }

   private static MeshDefinition buildMesh() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild(
         "pommel",
         CubeListBuilder.create().texOffs(47, 2).addBox(-1.0F, -0.8F, -1.0F, 2.0F, 1.6F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 17.3F, 0.0F, 0.0F, 0.0F, -0.7854F)
      );
      root.addOrReplaceChild("shaft_lo", CubeListBuilder.create().texOffs(1, 2).addBox(-0.7F, 11.1F, -0.7F, 1.4F, 5.4F, 1.4F), PartPose.ZERO);
      root.addOrReplaceChild("band_lo", CubeListBuilder.create().texOffs(38, 11).addBox(-1.0F, 12.3F, -1.0F, 2.0F, 1.0F, 2.0F), PartPose.ZERO);
      root.addOrReplaceChild("shaft_mi", CubeListBuilder.create().texOffs(10, 2).addBox(-0.7F, 6.6F, -0.7F, 1.4F, 4.5F, 1.4F), PartPose.ZERO);
      root.addOrReplaceChild("band_hi", CubeListBuilder.create().texOffs(38, 11).addBox(-1.0F, 6.9F, -1.0F, 2.0F, 1.0F, 2.0F), PartPose.ZERO);
      root.addOrReplaceChild("shaft_hi", CubeListBuilder.create().texOffs(24, 2).addBox(-0.7F, 2.6F, -0.7F, 1.4F, 4.0F, 1.4F), PartPose.ZERO);
      root.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(1, 11).addBox(-1.1F, 1.4F, -1.1F, 2.2F, 1.2F, 2.2F), PartPose.ZERO);
      root.addOrReplaceChild("guard", CubeListBuilder.create().texOffs(14, 11).addBox(-2.4F, 0.0F, -0.7F, 4.8F, 1.4F, 1.4F), PartPose.ZERO);
      root.addOrReplaceChild("collar_a", CubeListBuilder.create().texOffs(1, 17).addBox(-1.2F, -1.8F, -1.2F, 2.4F, 1.8F, 2.4F), PartPose.ZERO);
      root.addOrReplaceChild("collar_b", CubeListBuilder.create().texOffs(33, 2).addBox(-0.7F, -2.6F, -0.7F, 1.4F, 2.6F, 1.4F), PartPose.ZERO);
      root.addOrReplaceChild("spike_lo", CubeListBuilder.create().texOffs(29, 11).addBox(-0.75F, -4.5F, -0.75F, 1.5F, 1.9F, 1.5F), PartPose.ZERO);
      root.addOrReplaceChild("spike_hi", CubeListBuilder.create().texOffs(42, 2).addBox(-0.5F, -7.5F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.ZERO);
      root.addOrReplaceChild(
         "prong_l",
         CubeListBuilder.create().texOffs(19, 2).addBox(-0.5F, -4.4F, -0.45F, 1.0F, 5.0F, 0.9F),
         PartPose.offsetAndRotation(-2.05F, -1.5F, 0.0F, 0.0F, 0.0F, -0.5236F)
      );
      root.addOrReplaceChild(
         "prong_r",
         CubeListBuilder.create().texOffs(19, 2).addBox(-0.5F, -4.4F, -0.45F, 1.0F, 5.0F, 0.9F),
         PartPose.offsetAndRotation(2.05F, -1.5F, 0.0F, 0.0F, 0.0F, 0.5236F)
      );
      root.addOrReplaceChild(
         "prong_tip_l",
         CubeListBuilder.create().texOffs(56, 2).addBox(-0.25F, -1.4F, -0.3F, 0.5F, 2.0F, 0.6F),
         PartPose.offsetAndRotation(-2.05F, -6.5F, 0.0F, 0.0F, 0.0F, -0.5236F)
      );
      root.addOrReplaceChild(
         "prong_tip_r",
         CubeListBuilder.create().texOffs(56, 2).addBox(-0.25F, -1.4F, -0.3F, 0.5F, 2.0F, 0.6F),
         PartPose.offsetAndRotation(2.05F, -6.5F, 0.0F, 0.0F, 0.0F, 0.5236F)
      );
      return mesh;
   }
}
