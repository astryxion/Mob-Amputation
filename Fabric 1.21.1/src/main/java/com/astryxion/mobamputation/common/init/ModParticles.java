package com.astryxion.mobamputation.common.init;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModParticles {
   public static final SimpleParticleType RED_BLOOD = FabricParticleTypes.simple(false);
   public static final SimpleParticleType GREEN_BLOOD = FabricParticleTypes.simple(false);

   private ModParticles() {
   }

   public static void register() {
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, ResourceLocation.fromNamespaceAndPath("mobamputation", "red_blood"), RED_BLOOD);
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, ResourceLocation.fromNamespaceAndPath("mobamputation", "green_blood"), GREEN_BLOOD);
   }
}
