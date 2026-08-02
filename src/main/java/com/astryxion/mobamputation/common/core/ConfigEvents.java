package com.astryxion.mobamputation.common.core;

import com.astryxion.mobamputation.common.MobAmputation;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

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
      bus = Bus.FORGE
   )
   public static final class ForgeBus {
      private static int tickCounter;

      private ForgeBus() {
      }

      @SubscribeEvent
      public static void onServerTick(TickEvent.ServerTickEvent event) {
         if (event.phase == Phase.END) {
            ++tickCounter;
            if (tickCounter >= 20) {
               tickCounter = 0;
               Config.pollCommonConfigReload();
               AmputationRuleConfig.ensureLoaded();
            }
         }
      }
   }
}
