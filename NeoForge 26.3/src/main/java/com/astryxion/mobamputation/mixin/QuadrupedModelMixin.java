package com.astryxion.mobamputation.mixin;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuadrupedModel.class)
public abstract class QuadrupedModelMixin {
   @Inject(method = "setupAnim" , at = @At("RETURN"))
   private void mobamputation$hideDetachedParts(LivingEntityRenderState state, CallbackInfo ci) {
      EventHandlerClient.applyDetachedVisibilityAfterSetupAnim((QuadrupedModel<?>)(Object)this, state);
   }
}
