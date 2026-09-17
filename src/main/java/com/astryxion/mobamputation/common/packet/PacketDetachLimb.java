package com.astryxion.mobamputation.common.packet;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;

public class PacketDetachLimb {
   private final int entityId;
   private final int limbId;

   public PacketDetachLimb(int entityId, int limbId) {
      this.entityId = entityId;
      this.limbId = limbId;
   }

   public static void encode(PacketDetachLimb packet, FriendlyByteBuf buffer) {
      buffer.writeVarInt(packet.entityId);
      buffer.writeByte(packet.limbId);
   }

   public static PacketDetachLimb decode(FriendlyByteBuf buffer) {
      return new PacketDetachLimb(buffer.readVarInt(), buffer.readUnsignedByte());
   }

   public static void handle(PacketDetachLimb packet) {
      if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
         Minecraft.getInstance().execute(() -> EventHandlerClient.handleDetachPacket(packet.entityId, packet.limbId));
      }
   }
}
