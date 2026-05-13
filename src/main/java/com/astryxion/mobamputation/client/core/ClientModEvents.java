package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.particle.BloodParticle;
import com.astryxion.mobamputation.client.render.MobAmputationZombieVillagerProfessionLayer;
import com.astryxion.mobamputation.client.render.RenderGib;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

@EventBusSubscriber(
   modid = "mobamputation",
   value = {Dist.CLIENT},
   bus = Bus.MOD
)
public final class ClientModEvents {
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
      replaceZombieVillagerProfessionLayer(event, EntityType.ZOMBIE_VILLAGER);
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
