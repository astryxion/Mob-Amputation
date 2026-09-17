package com.astryxion.mobamputation.client.render;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public final class MobAmputationHumanoidArmorLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends HumanoidArmorLayer<T, M, A> {
   private T currentEntity;

   public MobAmputationHumanoidArmorLayer(RenderLayerParent<T, M> renderer, A innerModel, A outerModel, ModelManager modelManager) {
      super(renderer, innerModel, outerModel, modelManager);
   }

   @Override
   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      this.currentEntity = livingEntity;

      try {
         super.render(poseStack, buffer, packedLight, livingEntity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
      } finally {
         this.currentEntity = null;
      }
   }

   @Override
   protected void setPartVisibility(A model, EquipmentSlot slot) {
      super.setPartVisibility(model, slot);
      if (this.currentEntity != null) {
         EventHandlerClient.applyDetachedArmorVisibility(model, this.currentEntity.getId());
      }
   }
}
