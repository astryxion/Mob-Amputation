package com.astryxion.mobamputation.client.render;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.zombie.ZombieVillagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;
import net.minecraft.server.packs.resources.ResourceManager;

public final class MobAmputationZombieVillagerProfessionLayer extends VillagerProfessionLayer<ZombieVillagerRenderState, ZombieVillagerModel<ZombieVillagerRenderState>> {
   public MobAmputationZombieVillagerProfessionLayer(RenderLayerParent<ZombieVillagerRenderState, ZombieVillagerModel<ZombieVillagerRenderState>> renderer, ResourceManager resourceManager, ZombieVillagerModel<ZombieVillagerRenderState> noHatModel, ZombieVillagerModel<ZombieVillagerRenderState> noHatBabyModel) {
      super(renderer, resourceManager, "zombie_villager", noHatModel, noHatBabyModel);
   }

   @Override
   public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, ZombieVillagerRenderState state, float yRot, float xRot) {
      if (!EventHandlerClient.isHeadDetached(EventHandlerClient.currentRenderEntityId())) {
         super.submit(poseStack, submitNodeCollector, packedLight, state, yRot, xRot);
      }
   }
}
