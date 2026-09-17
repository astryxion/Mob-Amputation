package com.astryxion.mobamputation.common;

import com.astryxion.mobamputation.common.core.AmputationRuleConfig;
import com.astryxion.mobamputation.common.core.ConfigEvents;
import com.astryxion.mobamputation.common.core.EventHandlerServer;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import com.astryxion.mobamputation.common.network.MobAmputationNetwork;
import net.fabricmc.api.ModInitializer;

public class MobAmputation implements ModInitializer {
   public static final String MOD_ID = "mobamputation";

   @Override
   public void onInitialize() {
      ModEntities.register();
      ModParticles.register();
      AmputationRuleConfig.ensureLoaded();
      MobAmputationNetwork.init();
      EventHandlerServer.register();
      ConfigEvents.register();
   }
}
