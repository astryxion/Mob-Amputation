package com.astryxion.mobamputation.common.packet;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public class PacketDetachLimb implements CustomPacketPayload {
   public static final Identifier ID = Identifier.fromNamespaceAndPath("mobamputation", "main");
   public static final CustomPacketPayload.Type<PacketDetachLimb> TYPE = new CustomPacketPayload.Type<>(ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketDetachLimb> STREAM_CODEC = StreamCodec.of(PacketDetachLimb::encode, PacketDetachLimb::decode);
   private final int entityId;
   private final int limbId;

   public PacketDetachLimb(int entityId, int limbId) {
      this.entityId = entityId;
      this.limbId = limbId;
   }

   public static void encode(RegistryFriendlyByteBuf buffer, PacketDetachLimb packet) {
      buffer.writeVarInt(packet.entityId);
      buffer.writeByte(packet.limbId);
   }

   public static PacketDetachLimb decode(RegistryFriendlyByteBuf buffer) {
      return new PacketDetachLimb(buffer.readVarInt(), buffer.readUnsignedByte());
   }

   public static void handle(PacketDetachLimb packet) {
      if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
         Minecraft.getInstance().execute(() -> EventHandlerClient.handleDetachPacket(packet.entityId, packet.limbId));
      }
   }

   @Override
   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
