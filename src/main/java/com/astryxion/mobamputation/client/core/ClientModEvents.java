package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.particle.BloodParticle;
import com.astryxion.mobamputation.client.render.MobAmputationHumanoidArmorLayer;
import com.astryxion.mobamputation.client.render.MobAmputationZombieVillagerProfessionLayer;
import com.astryxion.mobamputation.client.render.RenderGib;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import java.lang.reflect.Field;
import java.util.List;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.monster.zombie.ZombieVillagerModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

public final class ClientModEvents {
   private static final Field MODEL_SET_FIELD = resolveArmorField(ArmorModelSet.class, 0);
   private static final Field BABY_MODEL_SET_FIELD = resolveArmorField(ArmorModelSet.class, 1);
   private static final Field EQUIPMENT_RENDERER_FIELD = resolveFirstFieldOfType(HumanoidArmorLayer.class, EquipmentLayerRenderer.class);
   private static final Field NO_HAT_MODEL_FIELD = resolveProfessionModelField(0);
   private static final Field NO_HAT_BABY_MODEL_FIELD = resolveProfessionModelField(1);

   private ClientModEvents() {
   }

   public static void register() {
      ParticleProviderRegistry.getInstance().register(ModParticles.RED_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, false));
      ParticleProviderRegistry.getInstance().register(ModParticles.GREEN_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, true));
      EntityRendererRegistry.register(ModEntities.GIB, RenderGib::new);
      LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
         replaceHumanoidArmorLayer(renderer, context);
         if (entityType == EntityTypes.ZOMBIE_VILLAGER) {
            replaceZombieVillagerProfessionLayer(renderer, context);
         }
      });
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static LivingEntityRenderer<?, ?, ?> livingRenderer(EntityRenderer<?, ?> renderer) {
      try {
         return (LivingEntityRenderer<?, ?, ?>)renderer;
      } catch (ClassCastException var3) {
         return null;
      }
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static void replaceZombieVillagerProfessionLayer(EntityRenderer<?, ?> renderer, EntityRendererProvider.Context context) {
      if (!(renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer)) {
         return;
      }

      List<RenderLayer<?, ?>> layers = rendererLayers(livingRenderer);
      if (layers == null) {
         return;
      }

      for(int i = 0; i < layers.size(); ++i) {
         if (layers.get(i) instanceof VillagerProfessionLayer<?, ?> professionLayer) {
            ZombieVillagerModel<ZombieVillagerRenderState> noHatModel = professionModel(professionLayer, NO_HAT_MODEL_FIELD);
            ZombieVillagerModel<ZombieVillagerRenderState> noHatBabyModel = professionModel(professionLayer, NO_HAT_BABY_MODEL_FIELD);
            if (noHatModel != null && noHatBabyModel != null) {
               layers.set(i, new MobAmputationZombieVillagerProfessionLayer((RenderLayerParent)renderer, context.getResourceManager(), noHatModel, noHatBabyModel));
            }

            return;
         }
      }
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static void replaceHumanoidArmorLayer(LivingEntityRenderer<?, ?, ?> renderer, EntityRendererProvider.Context context) {
      if (renderer == null) {
         return;
      }

      List<RenderLayer<?, ?>> layers = rendererLayers(renderer);
      if (layers == null || MODEL_SET_FIELD == null || BABY_MODEL_SET_FIELD == null || EQUIPMENT_RENDERER_FIELD == null) {
         return;
      }

      for(int i = 0; i < layers.size(); ++i) {
         RenderLayer<?, ?> layer = layers.get(i);
         if (layer.getClass() == HumanoidArmorLayer.class) {
            ArmorModelSet<?> modelSet = armorModelSet((HumanoidArmorLayer<?, ?, ?>)layer, MODEL_SET_FIELD);
            ArmorModelSet<?> babyModelSet = armorModelSet((HumanoidArmorLayer<?, ?, ?>)layer, BABY_MODEL_SET_FIELD);
            EquipmentLayerRenderer equipmentRenderer = equipmentRenderer((HumanoidArmorLayer<?, ?, ?>)layer);
            if (modelSet != null && babyModelSet != null && equipmentRenderer != null) {
               layers.set(i, new MobAmputationHumanoidArmorLayer((RenderLayerParent)renderer, modelSet, babyModelSet, equipmentRenderer));
            }
         }
      }
   }

   private static ArmorModelSet<?> armorModelSet(HumanoidArmorLayer<?, ?, ?> layer, Field field) {
      try {
         Object value = field.get(layer);
         return value instanceof ArmorModelSet<?> models ? models : null;
      } catch (IllegalAccessException var3) {
         return null;
      }
   }

   private static EquipmentLayerRenderer equipmentRenderer(HumanoidArmorLayer<?, ?, ?> layer) {
      try {
         Object value = EQUIPMENT_RENDERER_FIELD.get(layer);
         return value instanceof EquipmentLayerRenderer renderer ? renderer : null;
      } catch (IllegalAccessException var3) {
         return null;
      }
   }

   private static ZombieVillagerModel<ZombieVillagerRenderState> professionModel(VillagerProfessionLayer<?, ?> layer, Field field) {
      if (field == null) {
         return null;
      }

      try {
         Object value = field.get(layer);
         return value instanceof ZombieVillagerModel<?> model ? (ZombieVillagerModel<ZombieVillagerRenderState>)model : null;
      } catch (IllegalAccessException var3) {
         return null;
      }
   }

   private static Field resolveArmorField(Class<?> valueType, int index) {
      int found = 0;

      for(Field field : HumanoidArmorLayer.class.getDeclaredFields()) {
         if (valueType.isAssignableFrom(field.getType())) {
            if (found == index) {
               field.setAccessible(true);
               return field;
            }

            ++found;
         }
      }

      return null;
   }

   private static Field resolveFirstFieldOfType(Class<?> owner, Class<?> valueType) {
      for(Field field : owner.getDeclaredFields()) {
         if (valueType.isAssignableFrom(field.getType())) {
            field.setAccessible(true);
            return field;
         }
      }

      return null;
   }

   private static Field resolveProfessionModelField(int index) {
      int found = 0;

      for(Field field : VillagerProfessionLayer.class.getDeclaredFields()) {
         if (field.getType().getName().contains("Model") || HumanoidModel.class.isAssignableFrom(field.getType())) {
            if (found == index) {
               field.setAccessible(true);
               return field;
            }

            ++found;
         }
      }

      found = 0;

      for(Field field : VillagerProfessionLayer.class.getDeclaredFields()) {
         if (!field.getType().isPrimitive() && !field.getType().equals(String.class) && !java.util.Map.class.isAssignableFrom(field.getType()) && !net.minecraft.server.packs.resources.ResourceManager.class.isAssignableFrom(field.getType())) {
            if (found == index) {
               field.setAccessible(true);
               return field;
            }

            ++found;
         }
      }

      return null;
   }

   private static List<RenderLayer<?, ?>> rendererLayers(LivingEntityRenderer<?, ?, ?> renderer) {
      Field field = resolveRendererLayersField();
      if (field == null) {
         return null;
      } else {
         try {
            @SuppressWarnings("unchecked")
            List<RenderLayer<?, ?>> layers = (List<RenderLayer<?, ?>>)field.get(renderer);
            return layers;
         } catch (IllegalAccessException var3) {
            return null;
         }
      }
   }

   private static Field resolveRendererLayersField() {
      try {
         Field field = LivingEntityRenderer.class.getDeclaredField("layers");
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException var4) {
         for(Field field : LivingEntityRenderer.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
               field.setAccessible(true);
               return field;
            }
         }

         return null;
      }
   }
}
