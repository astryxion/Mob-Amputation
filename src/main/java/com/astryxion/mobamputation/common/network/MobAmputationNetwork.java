package com.astryxion.mobamputation.common.network;

import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class MobAmputationNetwork {
   private static final String PROTOCOL_VERSION = "1";

   private MobAmputationNetwork() {
   }

   public static void init(IEventBus modEventBus) {
      modEventBus.addListener(MobAmputationNetwork::registerPayloads);
   }

   private static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
      registrar.playToClient(PacketDetachLimb.TYPE, PacketDetachLimb.STREAM_CODEC, PacketDetachLimb::handle);
   }
}
