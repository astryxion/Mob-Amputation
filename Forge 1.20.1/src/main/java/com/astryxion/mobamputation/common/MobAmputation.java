package com.astryxion.mobamputation.common;

import com.astryxion.mobamputation.client.core.ProxyClient;
import com.astryxion.mobamputation.common.core.AmputationRuleConfig;
import com.astryxion.mobamputation.common.core.Config;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.init.ModParticles;
import com.astryxion.mobamputation.common.network.MobAmputationNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("mobamputation")
public class MobAmputation {
   public static final String MOD_ID = "mobamputation";

   public MobAmputation() {
      ModEntities.ENTITY_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
      ModParticles.PARTICLES.register(FMLJavaModLoadingContext.get().getModEventBus());
      ModLoadingContext.get().registerConfig(Type.COMMON, Config.COMMON_SPEC);
      ModLoadingContext.get().registerConfig(Type.CLIENT, Config.CLIENT_SPEC);
      AmputationRuleConfig.ensureLoaded();
      MobAmputationNetwork.init();
      DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ProxyClient::init);
   }
}
