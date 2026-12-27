package com.astryxion.mobamputation.common.core;

import com.astryxion.mobamputation.common.MobAmputation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class NeoForgeConfigEvents {
   private NeoForgeConfigEvents() {
   }

   @EventBusSubscriber(modid = MobAmputation.MOD_ID)
   public static final class ModBus {
      private ModBus() {
      }

      @SubscribeEvent
      public static void onLoad(ModConfigEvent.Loading event) {
         handle(event.getConfig());
      }

      @SubscribeEvent
      public static void onReload(ModConfigEvent.Reloading event) {
         handle(event.getConfig());
      }

      private static void handle(ModConfig config) {
         if (!MobAmputation.MOD_ID.equals(config.getModId())) {
            return;
         }

         if (config.getType() == ModConfig.Type.LOCAL) {
            NeoForgeTomlConfig.bindCommonModConfig(config);
         }

         AmputationRuleConfig.reload();
      }
   }

   @EventBusSubscriber(modid = MobAmputation.MOD_ID)
   public static final class ForgeBus {
      private ForgeBus() {
      }

      @SubscribeEvent
      public static void onServerTick(ServerTickEvent.Post event) {
         ConfigEvents.onServerTick();
      }
   }
}
