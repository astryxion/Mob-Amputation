package com.astryxion.mobamputation.common;

import com.astryxion.mobamputation.client.core.ProxyClient;
import com.astryxion.mobamputation.common.core.AmputationRuleConfig;
import com.astryxion.mobamputation.common.core.Config;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import com.astryxion.mobamputation.common.network.MobAmputationNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("mobamputation")
public class MobAmputation {
   public static final String MOD_ID = "mobamputation";

   public MobAmputation(IEventBus modEventBus, ModContainer modContainer) {
      ModEntities.ENTITY_TYPES.register(modEventBus);
      ModParticles.PARTICLES.register(modEventBus);
      modContainer.registerConfig(Type.COMMON, Config.COMMON_SPEC);
      modContainer.registerConfig(Type.CLIENT, Config.CLIENT_SPEC);
      AmputationRuleConfig.ensureLoaded();
      MobAmputationNetwork.init(modEventBus);
      if (FMLEnvironment.dist == Dist.CLIENT) {
         ProxyClient.init(modContainer);
      }
   }
}
