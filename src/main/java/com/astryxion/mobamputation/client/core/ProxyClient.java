package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.gui.MobAmputationConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

public final class ProxyClient {
   private ProxyClient() {
   }

   public static void init() {
      ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new MobAmputationConfigScreen(parent)));
   }
}
