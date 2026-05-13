package com.astryxion.mobamputation.client.render;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.monster.ZombieVillager;

public final class MobAmputationZombieVillagerProfessionLayer extends VillagerProfessionLayer<ZombieVillager, ZombieVillagerModel<ZombieVillager>> {
   public MobAmputationZombieVillagerProfessionLayer(RenderLayerParent<ZombieVillager, ZombieVillagerModel<ZombieVillager>> renderer, ResourceManager resourceManager) {
      super(renderer, resourceManager, "zombie_villager");
   }

   @Override
   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ZombieVillager livingEntity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!EventHandlerClient.isHeadDetached(livingEntity.getId())) {
         super.render(poseStack, buffer, packedLight, livingEntity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
      }
   }
}
