package com.astryxion.mobamputation.common.init;

import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

public final class ModEntities {
   public static final EntityType<GibEntity> GIB = Builder.<GibEntity>of(GibEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("gib");

   private ModEntities() {
   }

   public static void register() {
      Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("mobamputation", "gib"), GIB);
   }
}
