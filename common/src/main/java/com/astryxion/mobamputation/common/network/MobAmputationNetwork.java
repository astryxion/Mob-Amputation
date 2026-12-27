package com.astryxion.mobamputation.common.network;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import com.astryxion.mobamputation.platform.Services;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class MobAmputationNetwork {
   private MobAmputationNetwork() {
   }

   public static void sendToPlayer(ServerPlayer player, PacketDetachLimb packet) {
      Services.NETWORK.sendToPlayer(player, packet);
   }

   public static void sendToTrackingAndSelf(LivingEntity living, PacketDetachLimb packet) {
      Services.NETWORK.sendToTrackingAndSelf(living, packet);
   }
}
