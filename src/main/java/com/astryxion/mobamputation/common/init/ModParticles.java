package com.astryxion.mobamputation.common.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
   public static final DeferredRegister<ParticleType<?>> PARTICLES;
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RED_BLOOD;
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GREEN_BLOOD;

   private ModParticles() {
   }

   static {
      PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "mobamputation");
      RED_BLOOD = PARTICLES.register("red_blood", () -> new SimpleParticleType(false));
      GREEN_BLOOD = PARTICLES.register("green_blood", () -> new SimpleParticleType(false));
   }
}
