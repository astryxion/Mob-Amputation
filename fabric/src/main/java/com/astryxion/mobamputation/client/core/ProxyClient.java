package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.gui.MobAmputationConfigScreen;
import com.astryxion.mobamputation.client.particle.BloodParticle;
import com.astryxion.mobamputation.client.render.RenderGib;
import com.astryxion.mobamputation.common.entity.GibEntity;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public final class ProxyClient implements ClientModInitializer {
   public ProxyClient() {
   }

   @Override
   public void onInitializeClient() {
      ClientPlayNetworking.registerGlobalReceiver(PacketDetachLimb.TYPE, (packet, context) -> {
         EventHandlerClient.handleDetachPacket(packet.entityId(), packet.limbId());
      });
      ParticleProviderRegistry.getInstance().register(ModParticles.RED_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, false));
      ParticleProviderRegistry.getInstance().register(ModParticles.GREEN_BLOOD, (sprites) -> new BloodParticle.Provider(sprites, true));
      EntityRendererProvider<GibEntity> gibRenderer = RenderGib::new;
      Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Identifier.fromNamespaceAndPath("mobamputation", "gib"), gibRenderer);
      LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
         ClientModEvents.replaceLayers(entityType, renderer, context);
      });
      ClientTickEvents.START_CLIENT_TICK.register((client) -> EventHandlerClient.onClientTickPre());
      ClientTickEvents.END_CLIENT_TICK.register((client) -> EventHandlerClient.onClientTick());
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> EventHandlerClient.onLogout());
   }

   public static Screen createConfigScreen(Screen parent) {
      return new MobAmputationConfigScreen(parent);
   }
}
