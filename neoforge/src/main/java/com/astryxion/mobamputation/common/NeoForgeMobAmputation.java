package com.astryxion.mobamputation.common;

import com.astryxion.mobamputation.client.core.NeoForgeClientModEvents;
import com.astryxion.mobamputation.client.core.ProxyClient;
import com.astryxion.mobamputation.common.core.AmputationRuleConfig;
import com.astryxion.mobamputation.common.core.Config;
import com.astryxion.mobamputation.common.core.NeoForgeTomlConfig;
import com.astryxion.mobamputation.common.init.NeoForgeRegistration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("mobamputation")
public class NeoForgeMobAmputation {
   public NeoForgeMobAmputation(IEventBus modEventBus, ModContainer modContainer) {
      Config.bootstrap(NeoForgeTomlConfig.INSTANCE);
      NeoForgeRegistration.register(modEventBus);
      if (FMLEnvironment.getDist() == Dist.CLIENT) {
         NeoForgeClientModEvents.register(modEventBus);
      }
      modContainer.registerConfig(ModConfig.Type.LOCAL, NeoForgeTomlConfig.COMMON_SPEC);
      modContainer.registerConfig(ModConfig.Type.CLIENT, NeoForgeTomlConfig.CLIENT_SPEC);
      AmputationRuleConfig.ensureLoaded();
      modEventBus.addListener((FMLCommonSetupEvent event) -> NeoForgeRegistration.bind());
      modEventBus.addListener((FMLClientSetupEvent event) -> ProxyClient.init(modContainer));
   }
}
