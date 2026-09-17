package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.gui.MobAmputationConfigScreen;
import com.astryxion.mobamputation.common.network.MobAmputationNetwork;
import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;

public final class ProxyClient implements ClientModInitializer {
   public ProxyClient() {
   }

   @Override
   public void onInitializeClient() {
      init();
      ClientModEvents.register();
      EventHandlerClient.register();
   }

   public static void init() {
      ClientPlayNetworking.registerGlobalReceiver(MobAmputationNetwork.CHANNEL, (client, handler, buffer, responseSender) -> {
         PacketDetachLimb packet = PacketDetachLimb.decode(buffer);
         PacketDetachLimb.handle(packet);
      });
   }

   public static Screen createConfigScreen(Screen parent) {
      return new MobAmputationConfigScreen(parent);
   }
}
