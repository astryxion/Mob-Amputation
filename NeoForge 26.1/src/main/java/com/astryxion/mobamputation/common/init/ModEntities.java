package com.astryxion.mobamputation.common.init;

import com.astryxion.mobamputation.common.entity.GibEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES;
   public static final DeferredHolder<EntityType<?>, EntityType<GibEntity>> GIB;

   private ModEntities() {
   }

   static {
      ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "mobamputation");
      GIB = ENTITY_TYPES.register("gib", (Supplier<EntityType<GibEntity>>)() -> Builder.<GibEntity>of(GibEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("mobamputation", "gib"))));
   }
}
