package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.particle.BloodParticle;
import com.astryxion.mobamputation.client.render.MobAmputationHumanoidArmorLayer;
import com.astryxion.mobamputation.client.render.MobAmputationZombieVillagerProfessionLayer;
import com.astryxion.mobamputation.client.render.RenderGib;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.minecraft.core.registries.BuiltInRegistries;

@EventBusSubscriber(
   modid = "mobamputation",
   value = {Dist.CLIENT},
   bus = Bus.MOD
)
public final class ClientModEvents {
   private static final Field INNER_ARMOR_MODEL_FIELD = resolveArmorModelField("innerModel");
   private static final Field OUTER_ARMOR_MODEL_FIELD = resolveArmorModelField("outerModel");

   private ClientModEvents() {
   }

   @SubscribeEvent
   public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)ModParticles.RED_BLOOD.get(), (sprites) -> new BloodParticle.Provider(sprites, false));
      event.registerSpriteSet((ParticleType)ModParticles.GREEN_BLOOD.get(), (sprites) -> new BloodParticle.Provider(sprites, true));
   }

   @SubscribeEvent
   public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)ModEntities.GIB.get(), RenderGib::new);
   }

   @SubscribeEvent
   public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
      EntityRendererProvider.Context context = event.getContext();

      for(EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         replaceHumanoidArmorLayer(livingRenderer(event, entityType), context);
      }

      for(net.minecraft.client.resources.PlayerSkin.Model skin : event.getSkins()) {
         replaceHumanoidArmorLayer(event.getSkin(skin), context);
      }

      replaceZombieVillagerProfessionLayer(event, EntityType.ZOMBIE_VILLAGER);
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static LivingEntityRenderer<?, ?> livingRenderer(EntityRenderersEvent.AddLayers event, EntityType<?> entityType) {
      try {
         EntityRenderer<?> renderer = event.getRenderer((EntityType)entityType);
         return renderer instanceof LivingEntityRenderer<?, ?> living ? living : null;
      } catch (ClassCastException var3) {
         return null;
      }
   }

   private static void replaceZombieVillagerProfessionLayer(EntityRenderersEvent.AddLayers event, EntityType<? extends ZombieVillager> entityType) {
      EntityRenderer<? extends ZombieVillager> renderer = event.getRenderer(entityType);
      if (!(renderer instanceof LivingEntityRenderer<?, ?> livingRenderer)) {
         return;
      }

      List<RenderLayer<?, ?>> layers = rendererLayers(livingRenderer);
      if (layers == null) {
         return;
      }

      for(int i = 0; i < layers.size(); ++i) {
         if (layers.get(i) instanceof VillagerProfessionLayer<?, ?>) {
            layers.set(i, new MobAmputationZombieVillagerProfessionLayer((RenderLayerParent<ZombieVillager, ZombieVillagerModel<ZombieVillager>>)renderer, event.getContext().getResourceManager()));
            return;
         }
      }
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static void replaceHumanoidArmorLayer(EntityRenderer<?> renderer, EntityRendererProvider.Context context) {
      if (!(renderer instanceof LivingEntityRenderer<?, ?> livingRenderer)) {
         return;
      }

      List<RenderLayer<?, ?>> layers = rendererLayers(livingRenderer);
      if (layers == null || INNER_ARMOR_MODEL_FIELD == null || OUTER_ARMOR_MODEL_FIELD == null) {
         return;
      }

      for(int i = 0; i < layers.size(); ++i) {
         RenderLayer<?, ?> layer = layers.get(i);
         if (layer.getClass() == HumanoidArmorLayer.class) {
            HumanoidModel<?> innerModel = armorModel((HumanoidArmorLayer<?, ?, ?>)layer, INNER_ARMOR_MODEL_FIELD);
            HumanoidModel<?> outerModel = armorModel((HumanoidArmorLayer<?, ?, ?>)layer, OUTER_ARMOR_MODEL_FIELD);
            if (innerModel != null && outerModel != null) {
               layers.set(i, new MobAmputationHumanoidArmorLayer((RenderLayerParent)livingRenderer, innerModel, outerModel, context.getModelManager()));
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
         return ObfuscationReflectionHelper.findField(HumanoidArmorLayer.class, name);
      } catch (ObfuscationReflectionHelper.UnableToFindFieldException var5) {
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
         return ObfuscationReflectionHelper.findField(LivingEntityRenderer.class, "layers");
      } catch (ObfuscationReflectionHelper.UnableToFindFieldException var4) {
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
