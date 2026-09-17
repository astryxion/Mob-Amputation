package com.astryxion.mobamputation.mixin;

import com.astryxion.mobamputation.common.core.EventHandlerServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @Inject(
      method = "actuallyHurt",
      at = @At("HEAD")
   )
   private void mobamputation$onLivingHurt(DamageSource source, float amount, CallbackInfo ci) {
      EventHandlerServer.onLivingHurt((LivingEntity)(Object)this, source, amount);
   }

   @Inject(
      method = "remove",
      at = @At("HEAD")
   )
   private void mobamputation$onEntityLeave(Entity.RemovalReason reason, CallbackInfo ci) {
      EventHandlerServer.onEntityLeave((Entity)(Object)this);
   }
}
