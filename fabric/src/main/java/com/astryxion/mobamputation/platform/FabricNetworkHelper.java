package com.astryxion.mobamputation.platform;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import com.astryxion.mobamputation.platform.services.INetworkHelper;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public class FabricNetworkHelper implements INetworkHelper {
   @Override
   public void sendToPlayer(ServerPlayer player, PacketDetachLimb packet) {
      ServerPlayNetworking.send(player, packet);
   }

   @Override
   public void sendToTrackingAndSelf(LivingEntity living, PacketDetachLimb packet) {
      for (ServerPlayer player : PlayerLookup.tracking(living)) {
         sendToPlayer(player, packet);
      }

      if (living instanceof ServerPlayer player) {
         sendToPlayer(player, packet);
      }
   }
}
