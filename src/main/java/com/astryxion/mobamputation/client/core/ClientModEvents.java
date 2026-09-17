package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.particle.BloodParticle;
import com.astryxion.mobamputation.client.render.MobAmputationHumanoidArmorLayer;
import com.astryxion.mobamputation.client.render.MobAmputationZombieVillagerProfessionLayer;
import com.astryxion.mobamputation.client.render.RenderGib;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import java.lang.reflect.Field;
import java.util.List;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ZombieVillager;

public final class ClientModEvents {
   private static final Field INNER_ARMOR_MODEL_FIELD = resolveArmorModelField("innerModel");
   private static final Field OUTER_ARMOR_MODEL_FIELD = resolveArmorModelField("outerModel");

   private ClientModEvents() {
   }

   public static void register() {
      ParticleFactoryRegistry.getInstance().register(ModParticles.RED_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, false));
      ParticleFactoryRegistry.getInstance().register(ModParticles.GREEN_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, true));
      EntityRendererRegistry.register(ModEntities.GIB, RenderGib::new);
      LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
         replaceHumanoidArmorLayer(livingRenderer(renderer), context);
         if (entityType == EntityType.ZOMBIE_VILLAGER) {
            replaceZombieVillagerProfessionLayer(renderer, context);
         }
      });
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static LivingEntityRenderer<?, ?> livingRenderer(EntityRenderer<?> renderer) {
      try {
         return (LivingEntityRenderer<?, ?>)renderer;
      } catch (ClassCastException var3) {
         return null;
      }
   }

   private static void replaceZombieVillagerProfessionLayer(EntityRenderer<?> renderer, EntityRendererProvider.Context context) {
      if (!(renderer instanceof LivingEntityRenderer<?, ?> livingRenderer)) {
         return;
      }

      List<RenderLayer<?, ?>> layers = rendererLayers(livingRenderer);
      if (layers == null) {
         return;
      }

      for(int i = 0; i < layers.size(); ++i) {
         if (layers.get(i) instanceof VillagerProfessionLayer<?, ?>) {
            layers.set(i, new MobAmputationZombieVillagerProfessionLayer((RenderLayerParent<ZombieVillager, ZombieVillagerModel<ZombieVillager>>)renderer, context.getResourceManager()));
            return;
         }
      }
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static void replaceHumanoidArmorLayer(LivingEntityRenderer<?, ?> renderer, EntityRendererProvider.Context context) {
      if (renderer == null) {
         return;
      }

      List<RenderLayer<?, ?>> layers = rendererLayers(renderer);
      if (layers == null || INNER_ARMOR_MODEL_FIELD == null || OUTER_ARMOR_MODEL_FIELD == null) {
         return;
      }

      for(int i = 0; i < layers.size(); ++i) {
         RenderLayer<?, ?> layer = layers.get(i);
         if (layer.getClass() == HumanoidArmorLayer.class) {
            HumanoidModel<?> innerModel = armorModel((HumanoidArmorLayer<?, ?, ?>)layer, INNER_ARMOR_MODEL_FIELD);
            HumanoidModel<?> outerModel = armorModel((HumanoidArmorLayer<?, ?, ?>)layer, OUTER_ARMOR_MODEL_FIELD);
            if (innerModel != null && outerModel != null) {
               layers.set(i, new MobAmputationHumanoidArmorLayer((RenderLayerParent)renderer, innerModel, outerModel, context.getModelManager()));
            }
         }
      }
   }

   private static HumanoidModel<?> armorModel(HumanoidArmorLayer<?, ?, ?> layer, Field field) {
      try {
         Object value = field.get(layer);
         return value instanceof HumanoidModel<?> model ? model : null;
      } catch (IllegalAccessException var3) {
         return null;
      }
   }

   private static Field resolveArmorModelField(String name) {
      try {
         Field field = HumanoidArmorLayer.class.getDeclaredField(name);
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException var5) {
         for(Field field : HumanoidArmorLayer.class.getDeclaredFields()) {
            if (HumanoidModel.class.isAssignableFrom(field.getType()) && field.getName().toLowerCase().contains(name.toLowerCase().replace("Model", ""))) {
               field.setAccessible(true);
               return field;
            }
         }

         Field[] fields = HumanoidArmorLayer.class.getDeclaredFields();
         int modelIndex = "innerModel".equals(name) ? 0 : 1;
         int found = 0;

         for(Field field : fields) {
            if (HumanoidModel.class.isAssignableFrom(field.getType())) {
               if (found == modelIndex) {
                  field.setAccessible(true);
                  return field;
               }

               ++found;
            }
         }

         return null;
      }
   }

   private static List<RenderLayer<?, ?>> rendererLayers(LivingEntityRenderer<?, ?> renderer) {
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
