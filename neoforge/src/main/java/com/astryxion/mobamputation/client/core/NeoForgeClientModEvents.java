package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.particle.BloodParticle;
import com.astryxion.mobamputation.client.render.RenderGib;
import com.astryxion.mobamputation.common.MobAmputation;
import com.astryxion.mobamputation.common.init.NeoForgeRegistration;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;
import net.neoforged.neoforge.resource.NeoForgeReloadListeners;

@EventBusSubscriber(
   modid = MobAmputation.MOD_ID,
   value = {Dist.CLIENT}
)
public final class NeoForgeClientModEvents {
   public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(MobAmputation.MOD_ID);
   public static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(MobAmputation.MOD_ID);

   static {
      ENTITY_RENDERERS.registerRenderer(NeoForgeRegistration.GIB, RenderGib::new);
      PARTICLE_PROVIDERS.registerSpriteRegistration(NeoForgeRegistration.RED_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, false));
      PARTICLE_PROVIDERS.registerSpriteRegistration(NeoForgeRegistration.GREEN_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, true));
   }

   private NeoForgeClientModEvents() {
   }

   public static void register(IEventBus modEventBus) {
      ENTITY_RENDERERS.register(modEventBus);
      PARTICLE_PROVIDERS.register(modEventBus);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
      event.addDependency(NeoForgeReloadListeners.ENTITY_ANIMATIONS, VanillaClientListeners.MODELS);
   }

   @SubscribeEvent
   public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
      EntityRendererProvider.Context context = event.getContext();

      for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         EntityRenderer<?, ?> renderer = event.getRenderer(entityType);
         if (renderer != null) {
            ClientModEvents.replaceLayers(entityType, renderer, context);
         }
      }

      for (var skin : event.getSkins()) {
         EntityRenderer<?, ?> playerRenderer = event.getPlayerRenderer(skin);
         if (playerRenderer != null) {
            ClientModEvents.replaceHumanoidLayers(playerRenderer, context);
         }
      }

      EntityRenderer<?, ?> zombieVillagerRenderer = event.getRenderer(EntityTypes.ZOMBIE_VILLAGER);
      if (zombieVillagerRenderer != null) {
         ClientModEvents.replaceLayers(EntityTypes.ZOMBIE_VILLAGER, zombieVillagerRenderer, context);
      }
   }
}
