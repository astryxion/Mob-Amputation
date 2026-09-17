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
   private static final IdentityHashMap<LivingEntityRenderState, LivingEntity> RENDER_LIVINGS = new IdentityHashMap<>();
   @Unique
   private static final IdentityHashMap<LivingEntityRenderState, Float> RENDER_PARTIALS = new IdentityHashMap<>();

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
      at = @At("RETURN")
   )
   private void mobamputation$rememberRenderEntity(T entity, S state, float partialTick, CallbackInfo ci) {
      RENDER_LIVINGS.put(state, entity);
      RENDER_PARTIALS.put(state, partialTick);
      EventHandlerClient.rememberRenderStateEntity(state, entity.getId());
   }

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At("HEAD")
   )
   private void mobamputation$onRenderLivingPre(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
      LivingEntity living = RENDER_LIVINGS.get(state);
      Float partialTick = RENDER_PARTIALS.get(state);
      if (living != null && partialTick != null) {
         EventHandlerClient.onRenderLivingPre((LivingEntityRenderer<?, ?, ?>)(Object)this, living, poseStack, partialTick, state);
      }
   }

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At("RETURN")
   )
   private void mobamputation$onRenderLivingPost(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
      LivingEntity living = RENDER_LIVINGS.remove(state);
      RENDER_PARTIALS.remove(state);
      if (living != null) {
         EventHandlerClient.onRenderLivingPost((LivingEntityRenderer<?, ?, ?>)(Object)this, living);
      }
   }
}
