package com.astryxion.mobamputation.common.network;

import com.astryxion.mobamputation.common.MobAmputation;
import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = MobAmputation.MOD_ID, bus = Bus.MOD)
public final class MobAmputationNetwork {
   private MobAmputationNetwork() {
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(PacketDetachLimb.TYPE, PacketDetachLimb.STREAM_CODEC, PacketDetachLimb::handle);
   }

   public static void sendToPlayer(ServerPlayer player, PacketDetachLimb packet) {
      PacketDistributor.sendToPlayer(player, packet);
   }

   public static void sendToTrackingAndSelf(Entity entity, PacketDetachLimb packet) {
      PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, packet);
   }
}
