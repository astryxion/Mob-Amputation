package com.astryxion.mobamputation.client.core;

import com.astryxion.mobamputation.client.gui.MobAmputationConfigScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ProxyClient {
   private ProxyClient() {
   }

   public static void init(ModContainer modContainer) {
      modContainer.registerExtensionPoint(IConfigScreenFactory.class, (minecraft, parent) -> new MobAmputationConfigScreen(parent));
   }
}
