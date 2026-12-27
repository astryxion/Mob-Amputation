package com.astryxion.mobamputation.common.core;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class FabricConfigEvents {
   private FabricConfigEvents() {
   }

   public static void register() {
      Config.bindCommonModConfig();
      AmputationRuleConfig.reload();
      ServerTickEvents.END_SERVER_TICK.register((server) -> com.astryxion.mobamputation.common.core.ConfigEventsHelper.tick());
   }
}
