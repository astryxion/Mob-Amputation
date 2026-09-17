package com.astryxion.mobamputation.common.core;

import com.astryxion.mobamputation.common.MobAmputation;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

public final class ConfigEvents {
   private ConfigEvents() {
   }

   @EventBusSubscriber(
      modid = MobAmputation.MOD_ID,
      bus = Bus.MOD
   )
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

         if (config.getType() == ModConfig.Type.COMMON) {
            Config.bindCommonModConfig(config);
         }

         AmputationRuleConfig.reload();
      }
   }

   @EventBusSubscriber(
      modid = MobAmputation.MOD_ID,
      bus = Bus.GAME
   )
   public static final class ForgeBus {
      private static int tickCounter;

      private ForgeBus() {
      }

      @SubscribeEvent
      public static void onServerTick(ServerTickEvent.Post event) {
            ++tickCounter;
            if (tickCounter >= 20) {
               tickCounter = 0;
               Config.pollCommonConfigReload();
               AmputationRuleConfig.ensureLoaded();
            }
      }
   }
}
