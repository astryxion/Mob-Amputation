package com.astryxion.mobamputation.common.network;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class MobAmputationNetwork {
   private static final String PROTOCOL_VERSION = "1";
   public static final ResourceLocation CHANNEL = new ResourceLocation("mobamputation", "main");

   private MobAmputationNetwork() {
   }

   public static void init() {
   }

   public static void sendToPlayer(ServerPlayer player, PacketDetachLimb packet) {
      FriendlyByteBuf buffer = PacketByteBufs.create();
      PacketDetachLimb.encode(packet, buffer);
      ServerPlayNetworking.send(player, CHANNEL, buffer);
   }

   public static void sendToTrackingAndSelf(LivingEntity living, PacketDetachLimb packet) {
      for (ServerPlayer player : PlayerLookup.tracking(living)) {
         sendToPlayer(player, packet);
      }

      if (living instanceof ServerPlayer player) {
         sendToPlayer(player, packet);
      }
   }
}
