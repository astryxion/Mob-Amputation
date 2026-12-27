package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.common.MobAmputation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = MobAmputation.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeEventHandlerClient {
   private NeoForgeEventHandlerClient() {
   }

   @SubscribeEvent
   public static void onClientTickPreEvent(ClientTickEvent.Pre event) {
      EventHandlerClient.onClientTickPre();
   }

   @SubscribeEvent
   public static void onClientTickEvent(ClientTickEvent.Post event) {
      EventHandlerClient.onClientTick();
   }

   @SubscribeEvent
   public static void onLogoutEvent(ClientPlayerNetworkEvent.LoggingOut event) {
      EventHandlerClient.onLogout();
   }
}
