package com.astryxion.mobamputation.platform;

import com.astryxion.mobamputation.platform.services.IPlatformHelper;
import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;

public class NeoForgePlatformHelper implements IPlatformHelper {
   @Override
   public Path getConfigDirectory() {
      return FMLPaths.CONFIGDIR.get();
   }
}
