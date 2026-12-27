package com.astryxion.mobamputation.platform;

import com.astryxion.mobamputation.platform.services.IPlatformHelper;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class FabricPlatformHelper implements IPlatformHelper {
   @Override
   public Path getConfigDirectory() {
      return FabricLoader.getInstance().getConfigDir();
   }
}
