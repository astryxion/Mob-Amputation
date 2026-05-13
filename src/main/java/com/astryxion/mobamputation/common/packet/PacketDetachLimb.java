package com.astryxion.mobamputation.common.packet;

import java.util.function.Supplier;
import com.astryxion.mobamputation.client.core.EventHandlerClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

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

   public static void handle(PacketDetachLimb packet, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EventHandlerClient.handleDetachPacket(packet.entityId, packet.limbId)));
      context.setPacketHandled(true);
   }
}
