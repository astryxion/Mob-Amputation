package com.astryxion.mobamputation.common.init;

import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

public final class ModEntities {
   public static final EntityType<GibEntity> GIB = Builder.<GibEntity>of(GibEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("mobamputation", "gib")));

   private ModEntities() {
   }

   public static void register() {
      Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("mobamputation", "gib"), GIB);
   }
}
