package com.astryxion.mobamputation.common.core;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class ConfigEvents {
   private ConfigEvents() {
   }

   public static void register() {
      ConfigEvents.ForgeBus.register();
      ConfigEvents.ModBus.handleCommon();
   }

   public static final class ModBus {
      private ModBus() {
      }

      private static void handleCommon() {
         Config.bindCommonModConfig(Config.COMMON_SPEC.path);
         AmputationRuleConfig.reload();
      }
   }

   public static final class ForgeBus {
      private static int tickCounter;

      private ForgeBus() {
      }

      public static void register() {
         ServerTickEvents.END_SERVER_TICK.register((server) -> {
            ++tickCounter;
            if (tickCounter >= 20) {
               tickCounter = 0;
               Config.pollCommonConfigReload();
               AmputationRuleConfig.ensureLoaded();
            }
         });
      }
   }
}
