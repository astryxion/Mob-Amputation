package com.astryxion.mobamputation.common.packet;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketDetachLimb(int entityId, int limbId) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PacketDetachLimb> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("mobamputation", "main"));
   public static final StreamCodec<ByteBuf, PacketDetachLimb> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, PacketDetachLimb::entityId, ByteBufCodecs.VAR_INT, PacketDetachLimb::limbId, PacketDetachLimb::new);

   public PacketDetachLimb {
      limbId = limbId & 255;
   }

   public static void handle(PacketDetachLimb packet, IPayloadContext context) {
      context.enqueueWork(() -> EventHandlerClient.handleDetachPacket(packet.entityId(), packet.limbId()));
   }

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
