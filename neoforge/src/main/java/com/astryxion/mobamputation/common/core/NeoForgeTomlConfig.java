package com.astryxion.mobamputation.common.core;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;

public final class NeoForgeTomlConfig implements Config.ConfigBackend {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final NeoForgeTomlConfig INSTANCE = new NeoForgeTomlConfig();
   public static final ModConfigSpec COMMON_SPEC;
   public static final ModConfigSpec CLIENT_SPEC;
   public static final Common COMMON;
   public static final Client CLIENT;
   private static ModConfig commonModConfig;
   private static long commonConfigLastModified = Long.MIN_VALUE;

   static {
      Pair<Common, ModConfigSpec> commonSpec = (new ModConfigSpec.Builder()).configure(Common::new);
      Pair<Client, ModConfigSpec> clientSpec = (new ModConfigSpec.Builder()).configure(Client::new);
      COMMON = commonSpec.getLeft();
      CLIENT = clientSpec.getLeft();
      COMMON_SPEC = commonSpec.getRight();
      CLIENT_SPEC = clientSpec.getRight();
   }

   private NeoForgeTomlConfig() {
   }

   public static void bindCommonModConfig(ModConfig config) {
      commonModConfig = config;
      touchCommonConfigTimestamp();
      Config.onCommonConfigReload();
   }

   public static void pollCommonConfigReload() {
      if (commonModConfig == null || !COMMON_SPEC.isLoaded()) {
         return;
      }

      Path path = commonModConfig.getFullPath();
      if (path == null || !Files.exists(path)) {
         return;
      }

      try {
         long modified = Files.getLastModifiedTime(path).toMillis();
         if (modified == commonConfigLastModified) {
            return;
         }

         commonConfigLastModified = modified;
         var loadedConfig = commonModConfig.getLoadedConfig();
         if (loadedConfig != null) {
            Object data = loadedConfig.config();
            if (data instanceof CommentedFileConfig fileConfig) {
               fileConfig.load();
               Config.onCommonConfigReload();
               LOGGER.info("Reloaded mobamputation-local.toml (mob blacklist updated)");
            }
         }
      } catch (IOException | RuntimeException exception) {
         LOGGER.warn("Failed to reload mobamputation-local.toml", exception);
      }
   }

   private static void touchCommonConfigTimestamp() {
      if (commonModConfig == null) {
         return;
      }

      Path path = commonModConfig.getFullPath();
      if (path == null || !Files.exists(path)) {
         return;
      }

      try {
         commonConfigLastModified = Files.getLastModifiedTime(path).toMillis();
      } catch (IOException ignored) {
         commonConfigLastModified = Long.MIN_VALUE;
      }
   }

   @Override
   public Config.Common common() {
      return new Config.Common(
         wrap(COMMON.headlessDeath),
         wrap(COMMON.toolEffect),
         wrap(COMMON.gibChance),
         wrap(COMMON.allowProjectileGibbing),
         wrap(COMMON.playerGibs),
         wrap(COMMON.enableArmAmputation),
         wrap(COMMON.enableHeadAmputation),
         wrap(COMMON.enableLegAmputation),
         wrap(COMMON.enableAnimalDecapitation),
         wrap(COMMON.headlessDeathDelaySeconds),
         wrap(COMMON.gibTime),
         wrap(COMMON.gibGroundTime),
         wrap(COMMON.mobBlacklist),
         wrap(COMMON.projectileList)
      );
   }

   @Override
   public Config.Client client() {
      return new Config.Client(
         wrap(CLIENT.blood),
         wrap(CLIENT.bloodCount),
         wrap(CLIENT.bloodSplurt),
         wrap(CLIENT.infiniteBloodParticles),
         wrap(CLIENT.greenBlood),
         wrap(CLIENT.showPlayerGibs)
      );
   }

   @Override
   public Config.Spec commonSpec() {
      return new SpecAdapter(COMMON_SPEC);
   }

   @Override
   public Config.Spec clientSpec() {
      return new SpecAdapter(CLIENT_SPEC);
   }

   @Override
   public void bindCommon() {
   }

   @Override
   public void pollCommonReload() {
      pollCommonConfigReload();
   }

   private static <T> Config.Value<T> wrap(ModConfigSpec.ConfigValue<T> value) {
      return new ValueAdapter<>(value);
   }

   private record SpecAdapter(ModConfigSpec spec) implements Config.Spec {
      @Override
      public boolean isLoaded() {
         return this.spec.isLoaded();
      }

      @Override
      public void save() {
         this.spec.save();
      }
   }

   private record ValueAdapter<T>(ModConfigSpec.ConfigValue<T> value) implements Config.Value<T> {
      @Override
      public T get() {
         return this.value.get();
      }

      @Override
      public void set(T newValue) {
         this.value.set(newValue);
      }

      @Override
      public void clearCache() {
         this.value.clearCache();
      }
   }

   public static final class Common {
      public final ModConfigSpec.BooleanValue headlessDeath;
      public final ModConfigSpec.BooleanValue toolEffect;
      public final ModConfigSpec.IntValue gibChance;
      public final ModConfigSpec.BooleanValue allowProjectileGibbing;
      public final ModConfigSpec.BooleanValue playerGibs;
      public final ModConfigSpec.BooleanValue enableArmAmputation;
      public final ModConfigSpec.BooleanValue enableHeadAmputation;
      public final ModConfigSpec.BooleanValue enableLegAmputation;
      public final ModConfigSpec.BooleanValue enableAnimalDecapitation;
      public final ModConfigSpec.DoubleValue headlessDeathDelaySeconds;
      public final ModConfigSpec.IntValue gibTime;
      public final ModConfigSpec.IntValue gibGroundTime;
      public final ModConfigSpec.ConfigValue<List<? extends String>> mobBlacklist;
      public final ModConfigSpec.ConfigValue<List<? extends String>> projectileList;

      private Common(ModConfigSpec.Builder builder) {
         builder.push("gameplay");
         this.headlessDeath = builder.comment("If true, mobs that lose their head die after the original 40-99 tick delay (about 2-5 seconds).").define("headlessDeath", true);
         this.toolEffect = builder.comment("Use the original tool-based detach chances for melee and the original 33% fallback for projectiles.").define("toolEffect", true);
         this.gibChance = builder.comment("Fallback detachment chance when toolEffect is disabled or no projectile override is present.").defineInRange("gibChance", 100, 0, 100);
         this.allowProjectileGibbing = builder.comment("Allow arrows and other projectiles to detach limbs.").define("allowProjectileGibbing", true);
         this.playerGibs = builder.comment("Allow players to be dismembered. Off by default because arm amputation clears the held item in that hand.").define("playerGibs", false);
         this.enableArmAmputation = builder.comment("Enable arm amputation.").define("enableArmAmputation", true);
         this.enableHeadAmputation = builder.comment("Enable head amputation.").define("enableHeadAmputation", true);
         this.enableLegAmputation = builder.comment("Enable leg amputation.").define("enableLegAmputation", true);
         this.enableAnimalDecapitation = builder.comment("Enable head-only decapitation for supported vanilla animals.").define("enableAnimalDecapitation", false);
         this.headlessDeathDelaySeconds = builder.comment("Delayed death after decapitation in seconds. Set to 0 to disable. Animals use half this value.").defineInRange("headlessDeathDelaySeconds", (double)5.0F, (double)0.0F, (double)30.0F);
         this.gibTime = builder.comment("Lifetime in ticks for detached gibs. Used by the server to despawn gib entities.").defineInRange("gibTime", 1000, 0, 20000);
         this.gibGroundTime = builder.comment("Time in ticks that a gib can remain on the ground before fading/despawning.").defineInRange("gibGroundTime", 100, 0, 20000);
         this.mobBlacklist = builder.comment("Entity type IDs that cannot be amputated. MUST be quoted strings. Example: [\"minecraft:zombie\", \"minecraft:skeleton\"]. Edits reload automatically while the game is running.").defineListAllowEmpty(List.of("mobBlacklist"), List::of, (entry) -> entry instanceof String || entry instanceof Identifier);
         this.projectileList = builder.comment("Optional per-projectile chances, for example minecraft:arrow=33 or net.minecraft.world.entity.projectile.ThrownTrident=100.").defineList("projectileList", List.of(), (entry) -> entry instanceof String);
         builder.pop();
      }
   }

   public static final class Client {
      public final ModConfigSpec.BooleanValue blood;
      public final ModConfigSpec.IntValue bloodCount;
      public final ModConfigSpec.BooleanValue bloodSplurt;
      public final ModConfigSpec.BooleanValue infiniteBloodParticles;
      public final ModConfigSpec.BooleanValue greenBlood;
      public final ModConfigSpec.BooleanValue showPlayerGibs;

      private Client(ModConfigSpec.Builder builder) {
         builder.push("client");
         this.blood = builder.comment("Render blood particles on dismemberment.").define("blood", true);
         this.bloodCount = builder.comment("Amount of particles per blood burst.").defineInRange("bloodCount", 20, 1, 1000);
         this.bloodSplurt = builder.comment("Spawn occasional extra blood spurts from the wound while the mob is still alive.").define("bloodSplurt", true);
         this.infiniteBloodParticles = builder.comment("Keeps blood particles spawning indefinitely. May reduce FPS.").define("infiniteBloodParticles", false);
         this.greenBlood = builder.comment("Use green blood for non-player mobs.").define("greenBlood", false);
         this.showPlayerGibs = builder.comment("Render detached limbs for other players when the server allows it.").define("showPlayerGibs", true);
         builder.pop();
      }
   }
}
