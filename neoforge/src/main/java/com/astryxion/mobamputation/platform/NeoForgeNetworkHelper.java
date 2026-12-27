package com.astryxion.mobamputation.platform;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import com.astryxion.mobamputation.platform.services.INetworkHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgeNetworkHelper implements INetworkHelper {
   @Override
   public void sendToPlayer(ServerPlayer player, PacketDetachLimb packet) {
      PacketDistributor.sendToPlayer(player, packet);
   }

   @Override
   public void sendToTrackingAndSelf(LivingEntity living, PacketDetachLimb packet) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(living, packet);
   }
}
