package com.astryxion.mobamputation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;

public final class ModelGib {
   private final ModelPart modernHead;
   private final ModelPart villagerHead;
   private final ModelPart modernArm;
   private final ModelPart villagerArm;
   private final ModelPart modernLeg;
   private final ModelPart classicHead;
   private final ModelPart classicArm;
   private final ModelPart classicLeg;
   private final ModelPart skeletonArm;
   private final ModelPart skeletonLeg;
   private final ModelPart cowHead;
   private final ModelPart pigHead;
   private final ModelPart sheepHead;
   private final ModelPart chickenHead;

   public ModelGib() {
      ModelPart modernRoot = createModernLayer().bakeRoot();
      this.modernHead = modernRoot.getChild("head");
      this.villagerHead = modernRoot.getChild("villager_head");
      this.modernArm = modernRoot.getChild("arm");
      this.villagerArm = modernRoot.getChild("villager_arm");
      this.modernLeg = modernRoot.getChild("leg");
      ModelPart classicRoot = createClassicLayer().bakeRoot();
      this.classicHead = classicRoot.getChild("head");
      this.classicArm = classicRoot.getChild("arm");
      this.classicLeg = classicRoot.getChild("leg");
      this.skeletonArm = classicRoot.getChild("skeleton_arm");
      this.skeletonLeg = classicRoot.getChild("skeleton_leg");
      ModelPart animalRoot = createAnimalLayer().bakeRoot();
      this.cowHead = animalRoot.getChild("cow_head");
      this.pigHead = animalRoot.getChild("pig_head");
      this.sheepHead = animalRoot.getChild("sheep_head");
      this.chickenHead = animalRoot.getChild("chicken_head");
   }

   private static LayerDefinition createModernLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      root.addOrReplaceChild("villager_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F).texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      root.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-1.0F, 22.0F, 0.0F));
      root.addOrReplaceChild("villager_arm", CubeListBuilder.create().texOffs(44, 22).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-1.0F, 22.0F, 0.0F));
      root.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 64);
   }

   private static LayerDefinition createClassicLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      root.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-1.0F, 22.0F, 0.0F));
      root.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
      root.addOrReplaceChild("skeleton_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-1.0F, 22.0F, 0.0F));
      root.addOrReplaceChild("skeleton_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   private static LayerDefinition createAnimalLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("cow_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F).texOffs(22, 0).addBox(-5.0F, -5.0F, -4.0F, 1.0F, 3.0F, 1.0F).texOffs(22, 0).mirror().addBox(4.0F, -5.0F, -4.0F, 1.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      root.addOrReplaceChild("pig_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F).texOffs(16, 16).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      root.addOrReplaceChild("sheep_head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 6.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      root.addOrReplaceChild("chicken_head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 3.0F).texOffs(14, 0).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 2.0F, 2.0F).texOffs(14, 4).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 23.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void renderGib(GibEntity gib, PoseStack poseStack, VertexConsumer consumer, int packedLight, float alpha) {
      ModelPart part = this.selectPart(gib);
      part.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color((int)(alpha * 255.0F), 255, 255, 255));
   }

   public void translateToHead(GibEntity gib, PoseStack poseStack) {
      this.selectHeadPart(gib).translateAndRotate(poseStack);
   }

   public void translateToArm(GibEntity gib, PoseStack poseStack) {
      this.selectArmPart(gib).translateAndRotate(poseStack);
   }

   private ModelPart selectPart(GibEntity gib) {
      if (gib.limb() == Limb.HEAD) {
         return this.selectHeadPart(gib);
      } else if (gib.limb().isLeg()) {
         return GibEntity.isSkeletonAppearance(gib.appearance()) ? this.skeletonLeg : this.modernLeg;
      } else if (GibEntity.isSkeletonAppearance(gib.appearance())) {
         return this.skeletonArm;
      } else {
         return this.selectArmPart(gib);
      }
   }

   private ModelPart selectHeadPart(GibEntity gib) {
      ModelPart var10000;
      switch (gib.appearance()) {
         case COW -> var10000 = this.cowHead;
         case PIG -> var10000 = this.pigHead;
         case SHEEP -> var10000 = this.sheepHead;
         case CHICKEN -> var10000 = this.chickenHead;
         case ZOMBIE_VILLAGER -> var10000 = this.villagerHead;
         default -> var10000 = GibEntity.isSkeletonAppearance(gib.appearance()) ? this.classicHead : this.modernHead;
      }

      return var10000;
   }

   private ModelPart selectArmPart(GibEntity gib) {
      if (gib.appearance() == GibEntity.Appearance.ZOMBIE_VILLAGER) {
         return this.villagerArm;
      }

      return GibEntity.isSkeletonAppearance(gib.appearance()) ? this.skeletonArm : this.modernArm;
   }
}
