package com.astryxion.mobamputation.common.init;

import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES;
   public static final RegistryObject<EntityType<GibEntity>> GIB;

   private ModEntities() {
   }

   static {
      ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "mobamputation");
      GIB = ENTITY_TYPES.register("gib", () -> Builder.<GibEntity>of(GibEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("gib"));
   }
}
