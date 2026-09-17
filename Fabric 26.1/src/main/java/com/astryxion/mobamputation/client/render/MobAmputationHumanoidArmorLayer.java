package com.astryxion.mobamputation.client.render;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;

public final class MobAmputationHumanoidArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>, A extends HumanoidModel<S>> extends HumanoidArmorLayer<S, M, A> {
   private final ArmorModelSet<A> modelSet;
   private final ArmorModelSet<A> babyModelSet;

   public MobAmputationHumanoidArmorLayer(RenderLayerParent<S, M> renderer, ArmorModelSet<A> modelSet, ArmorModelSet<A> babyModelSet, EquipmentLayerRenderer equipmentRenderer) {
      super(renderer, modelSet, babyModelSet, equipmentRenderer);
      this.modelSet = modelSet;
      this.babyModelSet = babyModelSet;
   }

   @Override
   public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, S state, float yRot, float xRot) {
      VisibilityBackup adultBackup = snapshot(this.modelSet);
      VisibilityBackup babyBackup = snapshot(this.babyModelSet);
      applyDetachedVisibility(this.modelSet);
      applyDetachedVisibility(this.babyModelSet);

      try {
         super.submit(poseStack, submitNodeCollector, packedLight, state, yRot, xRot);
      } finally {
         adultBackup.restore(this.modelSet);
         babyBackup.restore(this.babyModelSet);
      }
   }

   private void applyDetachedVisibility(ArmorModelSet<A> models) {
      int entityId = EventHandlerClient.currentRenderEntityId();
      EventHandlerClient.applyDetachedArmorVisibility(models.get(EquipmentSlot.HEAD), entityId);
      EventHandlerClient.applyDetachedArmorVisibility(models.get(EquipmentSlot.CHEST), entityId);
      EventHandlerClient.applyDetachedArmorVisibility(models.get(EquipmentSlot.LEGS), entityId);
      EventHandlerClient.applyDetachedArmorVisibility(models.get(EquipmentSlot.FEET), entityId);
   }

   private static <A extends HumanoidModel<?>> VisibilityBackup snapshot(ArmorModelSet<A> models) {
      return new VisibilityBackup(
         snapshotModel(models.get(EquipmentSlot.HEAD)),
         snapshotModel(models.get(EquipmentSlot.CHEST)),
         snapshotModel(models.get(EquipmentSlot.LEGS)),
         snapshotModel(models.get(EquipmentSlot.FEET))
      );
   }

   private static ModelVisibility snapshotModel(HumanoidModel<?> model) {
      return new ModelVisibility(
         model.head.visible,
         model.hat.visible,
         model.leftArm.visible,
         model.rightArm.visible,
         model.leftLeg.visible,
         model.rightLeg.visible,
         model.body.visible
      );
   }

   private record ModelVisibility(boolean head, boolean hat, boolean leftArm, boolean rightArm, boolean leftLeg, boolean rightLeg, boolean body) {
      private void restore(HumanoidModel<?> model) {
         model.head.visible = this.head;
         model.hat.visible = this.hat;
         model.leftArm.visible = this.leftArm;
         model.rightArm.visible = this.rightArm;
         model.leftLeg.visible = this.leftLeg;
         model.rightLeg.visible = this.rightLeg;
         model.body.visible = this.body;
      }
   }

   private record VisibilityBackup(ModelVisibility head, ModelVisibility chest, ModelVisibility legs, ModelVisibility feet) {
      private <A extends HumanoidModel<?>> void restore(ArmorModelSet<A> models) {
         this.head.restore(models.get(EquipmentSlot.HEAD));
         this.chest.restore(models.get(EquipmentSlot.CHEST));
         this.legs.restore(models.get(EquipmentSlot.LEGS));
         this.feet.restore(models.get(EquipmentSlot.FEET));
      }
   }
}
