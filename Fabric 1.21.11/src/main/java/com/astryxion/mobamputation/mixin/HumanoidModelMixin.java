package com.astryxion.mobamputation.mixin;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
   @Inject(method = "setupAnim" , at = @At("RETURN"))
   private void mobamputation$hideDetachedParts(HumanoidRenderState state, CallbackInfo ci) {
      EventHandlerClient.applyDetachedVisibilityAfterSetupAnim((HumanoidModel<?>)(Object)this, state);
   }
}
