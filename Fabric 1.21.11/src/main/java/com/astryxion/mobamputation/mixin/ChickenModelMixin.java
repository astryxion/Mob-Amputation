package com.astryxion.mobamputation.mixin;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.minecraft.client.model.animal.chicken.ChickenModel;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChickenModel.class)
public abstract class ChickenModelMixin {
   @Inject(method = "setupAnim" , at = @At("RETURN"))
   private void mobamputation$hideDetachedParts(ChickenRenderState state, CallbackInfo ci) {
      EventHandlerClient.applyDetachedVisibilityAfterSetupAnim((ChickenModel)(Object)this, state);
   }
}
