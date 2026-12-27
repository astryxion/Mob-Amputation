package com.astryxion.mobamputation.common.init;

import com.astryxion.mobamputation.common.MobAmputation;
import com.astryxion.mobamputation.common.entity.GibEntity;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoForgeRegistration {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MobAmputation.MOD_ID);
   public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MobAmputation.MOD_ID);
   public static final DeferredHolder<EntityType<?>, EntityType<GibEntity>> GIB = ENTITY_TYPES.register("gib", (Supplier<EntityType<GibEntity>>)() -> {
      EntityType<GibEntity> type = EntityType.Builder.<GibEntity>of(GibEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MobAmputation.MOD_ID, "gib")));
      ModEntities.GIB = type;
      return type;
   });
   public static final DeferredHolder<ParticleType<?>, BloodParticleType> RED_BLOOD = PARTICLES.register("red_blood", () -> {
      BloodParticleType type = new BloodParticleType();
      ModParticles.RED_BLOOD = type;
      return type;
   });
   public static final DeferredHolder<ParticleType<?>, BloodParticleType> GREEN_BLOOD = PARTICLES.register("green_blood", () -> {
      BloodParticleType type = new BloodParticleType();
      ModParticles.GREEN_BLOOD = type;
      return type;
   });

   private NeoForgeRegistration() {
   }

   public static void register(IEventBus modEventBus) {
      ENTITY_TYPES.register(modEventBus);
      PARTICLES.register(modEventBus);
   }

   public static void bind() {
      ModEntities.GIB = GIB.get();
      ModParticles.RED_BLOOD = RED_BLOOD.get();
      ModParticles.GREEN_BLOOD = GREEN_BLOOD.get();
   }
}
