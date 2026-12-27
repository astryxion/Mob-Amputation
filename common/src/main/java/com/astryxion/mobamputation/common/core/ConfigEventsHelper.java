package com.astryxion.mobamputation.common.core;

public final class ConfigEventsHelper {
   private ConfigEventsHelper() {
   }

   public static void tick() {
      ConfigEvents.onServerTick();
   }
}
