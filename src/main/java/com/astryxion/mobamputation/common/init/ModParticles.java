package com.astryxion.mobamputation.common.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles {
   public static final DeferredRegister<ParticleType<?>> PARTICLES;
   public static final RegistryObject<SimpleParticleType> RED_BLOOD;
   public static final RegistryObject<SimpleParticleType> GREEN_BLOOD;

   private ModParticles() {
   }

   static {
      PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "mobamputation");
      RED_BLOOD = PARTICLES.register("red_blood", () -> new SimpleParticleType(false));
      GREEN_BLOOD = PARTICLES.register("green_blood", () -> new SimpleParticleType(false));
   }
}
