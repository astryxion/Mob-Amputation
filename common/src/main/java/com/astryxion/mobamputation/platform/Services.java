package com.astryxion.mobamputation.platform;

import com.astryxion.mobamputation.platform.services.INetworkHelper;
import com.astryxion.mobamputation.platform.services.IPlatformHelper;
import java.util.ServiceLoader;

public final class Services {
   public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
   public static final INetworkHelper NETWORK = load(INetworkHelper.class);

   private Services() {
   }

   public static <T> T load(Class<T> clazz) {
      return ServiceLoader.load(clazz, Services.class.getClassLoader())
         .findFirst()
         .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
   }
}
