package com.astryxion.mobamputation.platform.services;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public interface INetworkHelper {
   void sendToPlayer(ServerPlayer player, PacketDetachLimb packet);

   void sendToTrackingAndSelf(LivingEntity living, PacketDetachLimb packet);
}
