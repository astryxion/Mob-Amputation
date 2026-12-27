package com.astryxion.mobamputation.common.core;

public final class ConfigEvents {
   private static int tickCounter;

   private ConfigEvents() {
   }

   public static void onServerTick() {
      ++tickCounter;
      if (tickCounter >= 20) {
         tickCounter = 0;
         Config.pollCommonConfigReload();
         AmputationRuleConfig.ensureLoaded();
      }
   }
}
