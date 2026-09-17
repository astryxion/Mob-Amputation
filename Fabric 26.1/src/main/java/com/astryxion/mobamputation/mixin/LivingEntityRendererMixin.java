package com.astryxion.mobamputation.mixin;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.IdentityHashMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
   @Unique
   private static final IdentityHashMap<LivingEntityRenderState, RenderEntity> RENDER_ENTITIES = new IdentityHashMap<>();

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
      at = @At("RETURN")
   )
   private void mobamputation$rememberRenderEntity(T entity, S state, float partialTick, CallbackInfo ci) {
      RENDER_ENTITIES.put(state, new RenderEntity(entity, partialTick));
      EventHandlerClient.rememberRenderStateEntity(state, entity.getId());
   }

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At("HEAD")
   )
   private void mobamputation$onRenderLivingPre(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
      RenderEntity renderEntity = RENDER_ENTITIES.get(state);
      if (renderEntity != null) {
         EventHandlerClient.onRenderLivingPre((LivingEntityRenderer<?, ?, ?>)(Object)this, renderEntity.living, poseStack, renderEntity.partialTick, state);
      }
   }

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At("RETURN")
   )
   private void mobamputation$onRenderLivingPost(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
      RenderEntity renderEntity = RENDER_ENTITIES.remove(state);
      if (renderEntity != null) {
         EventHandlerClient.onRenderLivingPost((LivingEntityRenderer<?, ?, ?>)(Object)this, renderEntity.living);
      }
   }

   @Unique
   private static final class RenderEntity {
      private final LivingEntity living;
      private final float partialTick;

      private RenderEntity(LivingEntity living, float partialTick) {
         this.living = living;
         this.partialTick = partialTick;
      }
   }
}
