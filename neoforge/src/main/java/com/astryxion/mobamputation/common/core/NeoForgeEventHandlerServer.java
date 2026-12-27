package com.astryxion.mobamputation.common.core;

import com.astryxion.mobamputation.common.MobAmputation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = MobAmputation.MOD_ID)
public final class NeoForgeEventHandlerServer {
   private NeoForgeEventHandlerServer() {
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingIncomingDamageEvent event) {
      EventHandlerServer.onLivingHurt(event.getEntity(), event.getSource(), event.getAmount());
   }

   @SubscribeEvent
   public static void onStartTracking(PlayerEvent.StartTracking event) {
      Player player = event.getEntity();
      if (player instanceof ServerPlayer serverPlayer) {
         EventHandlerServer.onStartTracking(serverPlayer, event.getTarget());
      }
   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         Entity entity = event.getEntity();
         if (entity instanceof LivingEntity) {
            EventHandlerServer.onEntityLeave(entity);
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      EventHandlerServer.onServerTick();
   }

   @SubscribeEvent
   public static void onServerStopping(ServerStoppingEvent event) {
      EventHandlerServer.onServerStopping();
   }
}
