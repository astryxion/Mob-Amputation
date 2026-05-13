package com.astryxion.mobamputation.common.network;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class MobAmputationNetwork {
   private static final String PROTOCOL_VERSION = "1";
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("mobamputation", "main"), () -> "1", "1"::equals, "1"::equals);
   private static int packetIndex;

   private MobAmputationNetwork() {
   }

   public static void init() {
      CHANNEL.messageBuilder(PacketDetachLimb.class, packetIndex++, NetworkDirection.PLAY_TO_CLIENT).encoder(PacketDetachLimb::encode).decoder(PacketDetachLimb::decode).consumerMainThread(PacketDetachLimb::handle).add();
   }
}
