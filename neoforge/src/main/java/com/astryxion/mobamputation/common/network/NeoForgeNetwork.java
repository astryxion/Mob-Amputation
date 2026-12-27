package com.astryxion.mobamputation.common.network;

import com.astryxion.mobamputation.client.core.EventHandlerClient;
import com.astryxion.mobamputation.common.MobAmputation;
import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = MobAmputation.MOD_ID)
public final class NeoForgeNetwork {
   private NeoForgeNetwork() {
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(PacketDetachLimb.TYPE, PacketDetachLimb.STREAM_CODEC, NeoForgeNetwork::handle);
   }

   private static void handle(PacketDetachLimb packet, IPayloadContext context) {
      context.enqueueWork(() -> EventHandlerClient.handleDetachPacket(packet.entityId(), packet.limbId()));
   }
}
