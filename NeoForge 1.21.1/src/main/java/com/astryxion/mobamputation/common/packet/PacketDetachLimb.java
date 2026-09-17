package com.astryxion.mobamputation.common.packet;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketDetachLimb implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PacketDetachLimb> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("mobamputation", "main"));
   public static final StreamCodec<FriendlyByteBuf, PacketDetachLimb> STREAM_CODEC = StreamCodec.of(PacketDetachLimb::encode, PacketDetachLimb::decode);
   private final int entityId;
   private final int limbId;

   public PacketDetachLimb(int entityId, int limbId) {
      this.entityId = entityId;
      this.limbId = limbId;
   }

   public static void encode(FriendlyByteBuf buffer, PacketDetachLimb packet) {
      buffer.writeVarInt(packet.entityId);
      buffer.writeByte(packet.limbId);
   }

   public static PacketDetachLimb decode(FriendlyByteBuf buffer) {
      return new PacketDetachLimb(buffer.readVarInt(), buffer.readUnsignedByte());
   }

   public static void handle(PacketDetachLimb packet, IPayloadContext context) {
      context.enqueueWork(() -> EventHandlerClient.handleDetachPacket(packet.entityId, packet.limbId));
   }

   @Override
   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
