package com.astryxion.mobamputation.common.core;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;

public final class Config {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final boolean DEFAULT_HEADLESS_DEATH = true;
   public static final boolean DEFAULT_TOOL_EFFECT = true;
   public static final int DEFAULT_GIB_CHANCE = 100;
   public static final boolean DEFAULT_ALLOW_PROJECTILE_GIBBING = true;
   public static final boolean DEFAULT_PLAYER_GIBS = false;
   public static final boolean DEFAULT_ENABLE_ARM_AMPUTATION = true;
   public static final boolean DEFAULT_ENABLE_HEAD_AMPUTATION = true;
   public static final boolean DEFAULT_ENABLE_LEG_AMPUTATION = true;
   public static final boolean DEFAULT_ENABLE_ANIMAL_DECAPITATION = false;
   public static final double DEFAULT_HEADLESS_DEATH_DELAY_SECONDS = (double)5.0F;
   public static final int DEFAULT_GIB_TIME = 1000;
   public static final int DEFAULT_GIB_GROUND_TIME = 100;
   public static final int MAX_GIB_LIFETIME_SECONDS = 300;
   public static final double MAX_HEADLESS_DEATH_DELAY_SECONDS = (double)30.0F;
   public static final boolean DEFAULT_BLOOD = true;
   public static final int DEFAULT_BLOOD_COUNT = 20;
   public static final boolean DEFAULT_BLOOD_SPLURT = true;
   public static final boolean DEFAULT_INFINITE_BLOOD_PARTICLES = false;
   public static final boolean DEFAULT_GREEN_BLOOD = false;
   public static final boolean DEFAULT_SHOW_PLAYER_GIBS = true;
   public static final ModConfigSpec COMMON_SPEC;
   public static final ModConfigSpec CLIENT_SPEC;
   public static final Common COMMON;
   public static final Client CLIENT;
   private static ModConfig commonModConfig;
   private static long commonConfigLastModified = Long.MIN_VALUE;
   private static Set<ResourceLocation> cachedMobBlacklist = Set.of();
   private static int cachedMobBlacklistHash = Integer.MIN_VALUE;

   private Config() {
   }

   public static void bindCommonModConfig(ModConfig config) {
      commonModConfig = config;
      touchCommonConfigTimestamp();
      onCommonConfigReload();
   }

   public static void onCommonConfigReload() {
      clearCommonConfigValueCaches();
      clearMobBlacklistCache();
      if (COMMON_SPEC.isLoaded()) {
         LOGGER.info("Mob amputation blacklist: {}", getMobBlacklist());
      }
   }

   public static void clearMobBlacklistCache() {
      cachedMobBlacklistHash = Integer.MIN_VALUE;
      cachedMobBlacklist = Set.of();
   }

   private static void clearCommonConfigValueCaches() {
      if (!COMMON_SPEC.isLoaded()) {
         return;
      }

      // Forge caches ConfigValue.get() results. Reloading the toml file does not clear them,
      // so removals from lists (like mobBlacklist) would otherwise stick until restart.
      COMMON.headlessDeath.clearCache();
      COMMON.toolEffect.clearCache();
      COMMON.gibChance.clearCache();
      COMMON.allowProjectileGibbing.clearCache();
      COMMON.playerGibs.clearCache();
      COMMON.enableArmAmputation.clearCache();
      COMMON.enableHeadAmputation.clearCache();
      COMMON.enableLegAmputation.clearCache();
      COMMON.enableAnimalDecapitation.clearCache();
      COMMON.headlessDeathDelaySeconds.clearCache();
      COMMON.gibTime.clearCache();
      COMMON.gibGroundTime.clearCache();
      COMMON.mobBlacklist.clearCache();
      COMMON.projectileList.clearCache();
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
               onCommonConfigReload();
               LOGGER.info("Reloaded mobamputation-common.toml (mob blacklist: {})", getMobBlacklist());
            }
         }
      } catch (IOException | RuntimeException exception) {
         LOGGER.warn("Failed to reload mobamputation-common.toml", exception);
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

   public static boolean isMobBlacklisted(Entity entity) {
      if (entity == null || !COMMON_SPEC.isLoaded()) {
         return false;
      }

      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return id != null && getMobBlacklist().contains(id);
   }

   public static boolean isMobBlacklisted(EntityType<?> entityType) {
      if (entityType == null || !COMMON_SPEC.isLoaded()) {
         return false;
      }

      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
      return id != null && getMobBlacklist().contains(id);
   }

   private static Set<ResourceLocation> getMobBlacklist() {
      if (!COMMON_SPEC.isLoaded()) {
         return Set.of();
      }

      List<? extends String> list = COMMON.mobBlacklist.get();
      int hash = list == null ? 0 : list.hashCode();
      if (hash != cachedMobBlacklistHash) {
         cachedMobBlacklistHash = hash;
         cachedMobBlacklist = compileMobBlacklist(list);
      }

      return cachedMobBlacklist;
   }

   private static Set<ResourceLocation> compileMobBlacklist(List<? extends String> entries) {
      if (entries == null || entries.isEmpty()) {
         return Set.of();
      }

      Set<ResourceLocation> compiled = new HashSet<>();

      for(Object entry : entries) {
         if (entry == null) {
            continue;
         }

         String value = entry.toString().trim();
         if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
         }

         if (!value.isBlank()) {
            ResourceLocation id = ResourceLocation.tryParse(value);
            if (id != null) {
               compiled.add(id);
            } else {
               LOGGER.warn("Ignoring invalid mob blacklist entry '{}'. Use quoted IDs like \"minecraft:zombie\".", entry);
            }
         }
      }

      return Set.copyOf(compiled);
   }

   public static int getAmputatedPartLifetimeSeconds() {
      return Mth.clamp(Math.round((float)(Integer)COMMON.gibGroundTime.get() / 20.0F), 1, 300);
   }

   public static int getDefaultAmputatedPartLifetimeSeconds() {
      return 5;
   }

   public static void setAmputatedPartLifetimeSeconds(int seconds) {
      int clampedSeconds = Mth.clamp(seconds, 1, 300);
      int groundTicks = clampedSeconds * 20;
      COMMON.gibGroundTime.set(groundTicks);
      COMMON.gibTime.set(Math.max(1000, groundTicks + 20));
   }

   public static double getHeadlessDeathDelaySeconds() {
      return Mth.clamp((Double)COMMON.headlessDeathDelaySeconds.get(), (double)0.0F, (double)30.0F);
   }

   public static double getDefaultHeadlessDeathDelaySeconds() {
      return (double)5.0F;
   }

   public static void setHeadlessDeathDelaySeconds(double seconds) {
      double clampedSeconds = Mth.clamp(seconds, (double)0.0F, (double)30.0F);
      COMMON.headlessDeathDelaySeconds.set(clampedSeconds);
      COMMON.headlessDeath.set(clampedSeconds > (double)0.0F);
   }

   public static int getHeadlessDeathDelayTicks(boolean animal) {
      double seconds = getHeadlessDeathDelaySeconds();
      if (seconds <= (double)0.0F) {
         return 0;
      } else {
         double effectiveSeconds = animal ? seconds * (double)0.5F : seconds;
         return Math.max(1, (int)Math.round(effectiveSeconds * (double)20.0F));
      }
   }

   public static OptionalInt getProjectileChance(Entity projectile) {
      String typeId = "";
      if (BuiltInRegistries.ENTITY_TYPE.containsValue(projectile.getType())) {
         typeId = String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()));
      }

      for(String entry : COMMON.projectileList.get()) {
         String trimmed = entry.trim();
         int separator = trimmed.lastIndexOf(61);
         if (separator > 0 && separator < trimmed.length() - 1) {
            String key = trimmed.substring(0, separator).trim();
            OptionalInt chance = parseChance(trimmed.substring(separator + 1).trim());
            if (!chance.isEmpty() && (key.equalsIgnoreCase(typeId) || key.equals(projectile.getClass().getName()) || key.equalsIgnoreCase(projectile.getClass().getSimpleName()))) {
               return chance;
            }
         }
      }

      return OptionalInt.empty();
   }

   private static OptionalInt parseChance(String value) {
      try {
         return OptionalInt.of(Math.max(0, Math.min(100, Integer.parseInt(value))));
      } catch (NumberFormatException var2) {
         return OptionalInt.empty();
      }
   }

   static {
      Pair<Common, ModConfigSpec> commonSpec = (new ModConfigSpec.Builder()).configure(Common::new);
      Pair<Client, ModConfigSpec> clientSpec = (new ModConfigSpec.Builder()).configure(Client::new);
      COMMON = (Common)commonSpec.getLeft();
      CLIENT = (Client)clientSpec.getLeft();
      COMMON_SPEC = (ModConfigSpec)commonSpec.getRight();
      CLIENT_SPEC = (ModConfigSpec)clientSpec.getRight();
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
         this.mobBlacklist = builder.comment("Entity type IDs that cannot be amputated. MUST be quoted strings. Example: [\"minecraft:zombie\", \"minecraft:skeleton\"]. Edits reload automatically while the game is running.").defineListAllowEmpty(List.of("mobBlacklist"), List::of, (entry) -> entry instanceof String || entry instanceof ResourceLocation);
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
