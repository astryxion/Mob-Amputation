package com.astryxion.mobamputation.common;

import com.astryxion.mobamputation.common.core.AmputationRuleConfig;
import com.astryxion.mobamputation.common.core.Config;
import com.astryxion.mobamputation.common.core.EventHandlerServer;
import com.astryxion.mobamputation.common.core.FabricConfigEvents;
import com.astryxion.mobamputation.common.core.FabricTomlConfig;
import com.astryxion.mobamputation.common.entity.GibEntity;
import com.astryxion.mobamputation.common.init.BloodParticleType;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class FabricMobAmputation implements ModInitializer {
   @Override
   public void onInitialize() {
      Config.bootstrap(FabricTomlConfig.INSTANCE);
      Identifier gibId = Identifier.fromNamespaceAndPath(MobAmputation.MOD_ID, "gib");
      ModEntities.GIB = Registry.register(
         BuiltInRegistries.ENTITY_TYPE,
         gibId,
         EntityType.Builder.<GibEntity>of(GibEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, gibId))
      );
      ModParticles.RED_BLOOD = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MobAmputation.MOD_ID, "red_blood"), new BloodParticleType());
      ModParticles.GREEN_BLOOD = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MobAmputation.MOD_ID, "green_blood"), new BloodParticleType());
      AmputationRuleConfig.ensureLoaded();
      PayloadTypeRegistry.clientboundPlay().register(PacketDetachLimb.TYPE, PacketDetachLimb.STREAM_CODEC);
      EntityTrackingEvents.START_TRACKING.register((entity, player) -> EventHandlerServer.onStartTracking(player, entity));
      ServerTickEvents.END_SERVER_TICK.register((server) -> EventHandlerServer.onServerTick());
      ServerLifecycleEvents.SERVER_STOPPING.register((server) -> EventHandlerServer.onServerStopping());
      FabricConfigEvents.register();
   }
}
