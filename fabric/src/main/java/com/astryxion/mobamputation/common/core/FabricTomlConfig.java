package com.astryxion.mobamputation.common.core;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;

public final class FabricTomlConfig implements Config.ConfigBackend {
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
   public static final ConfigSpec COMMON_SPEC;
   public static final ConfigSpec CLIENT_SPEC;
   public static final Common COMMON;
   public static final Client CLIENT;
   private static Path commonConfigPath;
   private static long commonConfigLastModified = Long.MIN_VALUE;
   private static Set<Identifier> cachedMobBlacklist = Set.of();
   private static int cachedMobBlacklistHash = Integer.MIN_VALUE;

   public static final FabricTomlConfig INSTANCE = new FabricTomlConfig();

   private FabricTomlConfig() {
   }

   @Override
   public Config.Common common() {
      return new Config.Common(
         COMMON.headlessDeath,
         COMMON.toolEffect,
         COMMON.gibChance,
         COMMON.allowProjectileGibbing,
         COMMON.playerGibs,
         COMMON.enableArmAmputation,
         COMMON.enableHeadAmputation,
         COMMON.enableLegAmputation,
         COMMON.enableAnimalDecapitation,
         COMMON.headlessDeathDelaySeconds,
         COMMON.gibTime,
         COMMON.gibGroundTime,
         COMMON.mobBlacklist,
         COMMON.projectileList
      );
   }

   @Override
   public Config.Client client() {
      return new Config.Client(
         CLIENT.blood,
         CLIENT.bloodCount,
         CLIENT.bloodSplurt,
         CLIENT.infiniteBloodParticles,
         CLIENT.greenBlood,
         CLIENT.showPlayerGibs
      );
   }

   @Override
   public Config.Spec commonSpec() {
      return COMMON_SPEC;
   }

   @Override
   public Config.Spec clientSpec() {
      return CLIENT_SPEC;
   }

   @Override
   public void bindCommon() {
      bindCommonModConfig(COMMON_SPEC.path);
   }

   @Override
   public void pollCommonReload() {
      pollCommonConfigReload();
      if (COMMON_SPEC.isLoaded()) {
         Config.onCommonConfigReload();
      }
   }

   public static void bindCommonModConfig(Path config) {
      commonConfigPath = config;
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
      if (commonConfigPath == null || !COMMON_SPEC.isLoaded()) {
         return;
      }

      Path path = commonConfigPath;
      if (path == null || !Files.exists(path)) {
         return;
      }

      try {
         long modified = Files.getLastModifiedTime(path).toMillis();
         if (modified == commonConfigLastModified) {
            return;
         }

         commonConfigLastModified = modified;
         COMMON_SPEC.load();
         onCommonConfigReload();
         LOGGER.info("Reloaded mobamputation-common.toml (mob blacklist: {})", getMobBlacklist());
      } catch (IOException | RuntimeException exception) {
         LOGGER.warn("Failed to reload mobamputation-common.toml", exception);
      }
   }

   private static void touchCommonConfigTimestamp() {
      if (commonConfigPath == null) {
         return;
      }

      Path path = commonConfigPath;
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

      Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return id != null && getMobBlacklist().contains(id);
   }

   public static boolean isMobBlacklisted(EntityType<?> entityType) {
      if (entityType == null || !COMMON_SPEC.isLoaded()) {
         return false;
      }

      Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
      return id != null && getMobBlacklist().contains(id);
   }

   private static Set<Identifier> getMobBlacklist() {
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

   private static Set<Identifier> compileMobBlacklist(List<? extends String> entries) {
      if (entries == null || entries.isEmpty()) {
         return Set.of();
      }

      Set<Identifier> compiled = new HashSet<>();

      for(Object entry : entries) {
         if (entry == null) {
            continue;
         }

         String value = entry.toString().trim();
         if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
         }

         if (!value.isBlank()) {
            Identifier id = Identifier.tryParse(value);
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
      return Math.clamp(Math.round((float)(Integer)COMMON.gibGroundTime.get() / 20.0F), 1, 300);
   }

   public static int getDefaultAmputatedPartLifetimeSeconds() {
      return 5;
   }

   public static void setAmputatedPartLifetimeSeconds(int seconds) {
      int clampedSeconds = Math.clamp(seconds, 1, 300);
      int groundTicks = clampedSeconds * 20;
      COMMON.gibGroundTime.set(groundTicks);
      COMMON.gibTime.set(Math.max(1000, groundTicks + 20));
   }

   public static double getHeadlessDeathDelaySeconds() {
      return Math.clamp((Double)COMMON.headlessDeathDelaySeconds.get(), (double)0.0F, (double)30.0F);
   }

   public static double getDefaultHeadlessDeathDelaySeconds() {
      return (double)5.0F;
   }

   public static void setHeadlessDeathDelaySeconds(double seconds) {
      double clampedSeconds = Math.clamp(seconds, (double)0.0F, (double)30.0F);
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
      if (BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()) != null) {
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
      Path configDir = FabricLoader.getInstance().getConfigDir();
      Builder commonBuilder = new Builder(configDir.resolve("mobamputation-common.toml"));
      COMMON = new Common(commonBuilder);
      COMMON_SPEC = commonBuilder.build();
      Builder clientBuilder = new Builder(configDir.resolve("mobamputation-client.toml"));
      CLIENT = new Client(clientBuilder);
      CLIENT_SPEC = clientBuilder.build();
      COMMON_SPEC.loadOrCreate();
      CLIENT_SPEC.loadOrCreate();
      bindCommonModConfig(COMMON_SPEC.path);
   }

   public static final class Common {
      public final BooleanValue headlessDeath;
      public final BooleanValue toolEffect;
      public final IntValue gibChance;
      public final BooleanValue allowProjectileGibbing;
      public final BooleanValue playerGibs;
      public final BooleanValue enableArmAmputation;
      public final BooleanValue enableHeadAmputation;
      public final BooleanValue enableLegAmputation;
      public final BooleanValue enableAnimalDecapitation;
      public final DoubleValue headlessDeathDelaySeconds;
      public final IntValue gibTime;
      public final IntValue gibGroundTime;
      public final ConfigValue<List<? extends String>> mobBlacklist;
      public final ConfigValue<List<? extends String>> projectileList;

      private Common(Builder builder) {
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
      public final BooleanValue blood;
      public final IntValue bloodCount;
      public final BooleanValue bloodSplurt;
      public final BooleanValue infiniteBloodParticles;
      public final BooleanValue greenBlood;
      public final BooleanValue showPlayerGibs;

      private Client(Builder builder) {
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

   public static final class ConfigSpec implements Config.Spec {
      final Path path;
      private final List<SpecEntry> entries;
      private boolean loaded;

      private ConfigSpec(Path path, List<SpecEntry> entries) {
         this.path = path;
         this.entries = entries;
      }

      public boolean isLoaded() {
         return this.loaded;
      }

      public void save() {
         try {
            Files.createDirectories(this.path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(this.path, StandardCharsets.UTF_8)) {
               String currentSection = null;
               for (SpecEntry entry : this.entries) {
                  if (currentSection == null || !currentSection.equals(entry.section)) {
                     if (currentSection != null) {
                        writer.newLine();
                     }
                     writer.write("[" + entry.section + "]");
                     writer.newLine();
                     currentSection = entry.section;
                  }
                  if (entry.comment != null && !entry.comment.isBlank()) {
                     for (String line : entry.comment.split("\n", -1)) {
                        writer.write("# " + line);
                        writer.newLine();
                     }
                  }
                  writer.write(entry.key + " = " + entry.current.toToml());
                  writer.newLine();
               }
            }
            this.loaded = true;
         } catch (IOException exception) {
            LOGGER.warn("Failed to save {}", this.path, exception);
         }
      }

      private void loadOrCreate() {
         if (!Files.exists(this.path)) {
            this.save();
            return;
         }
         this.load();
      }

      private void load() {
         try {
            Map<String, String> values = readToml(this.path);
            for (SpecEntry entry : this.entries) {
               String raw = values.get(entry.section + "." + entry.key);
               if (raw != null) {
                  entry.current.parse(raw);
               }
            }
            this.loaded = true;
         } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Failed to load {}", this.path, exception);
            this.loaded = true;
         }
      }
   }

   public static final class BooleanValue extends ConfigValue<Boolean> {
      private BooleanValue(boolean value) {
         super(value);
      }
   }

   public static final class IntValue extends ConfigValue<Integer> {
      private final int min;
      private final int max;

      private IntValue(int value, int min, int max) {
         super(value);
         this.min = min;
         this.max = max;
      }

      @Override
      public void set(Integer value) {
         super.set(Math.clamp(value, this.min, this.max));
      }

      @Override
      void parse(String raw) {
         this.set(Integer.parseInt(raw.trim()));
      }
   }

   public static final class DoubleValue extends ConfigValue<Double> {
      private final double min;
      private final double max;

      private DoubleValue(double value, double min, double max) {
         super(value);
         this.min = min;
         this.max = max;
      }

      @Override
      public void set(Double value) {
         super.set(Math.clamp(value, this.min, this.max));
      }

      @Override
      void parse(String raw) {
         this.set(Double.parseDouble(raw.trim()));
      }
   }

   public static class ConfigValue<T> implements Config.Value<T> {
      protected T value;

      private ConfigValue(T value) {
         this.value = value;
      }

      public T get() {
         return this.value;
      }

      public void set(T value) {
         this.value = value;
      }

      public void clearCache() {
      }

      void parse(String raw) {
         String trimmed = raw.trim();
         if (this.value instanceof Boolean) {
            this.value = (T) Boolean.valueOf(trimmed);
         } else if (this.value instanceof List) {
            this.value = (T) parseStringList(trimmed);
         } else {
            this.value = (T) trimmed;
         }
      }

      String toToml() {
         if (this.value instanceof String string) {
            return "\"" + string.replace("\"", "\\\"") + "\"";
         }
         if (this.value instanceof List<?> list) {
            StringBuilder builder = new StringBuilder("[");
            boolean first = true;
            for (Object entry : list) {
               if (!first) {
                  builder.append(", ");
               }
               first = false;
               builder.append("\"").append(String.valueOf(entry).replace("\"", "\\\"")).append("\"");
            }
            builder.append("]");
            return builder.toString();
         }
         return String.valueOf(this.value);
      }
   }

   private static final class Builder {
      private final Path path;
      private final List<SpecEntry> entries = new ArrayList<>();
      private String section = "";
      private String pendingComment = "";

      private Builder(Path path) {
         this.path = path;
      }

      private Builder push(String section) {
         this.section = section;
         return this;
      }

      private Builder pop() {
         this.section = "";
         return this;
      }

      private Builder comment(String comment) {
         this.pendingComment = comment;
         return this;
      }

      private BooleanValue define(String key, boolean defaultValue) {
         BooleanValue value = new BooleanValue(defaultValue);
         this.add(key, value);
         return value;
      }

      private IntValue defineInRange(String key, int defaultValue, int min, int max) {
         IntValue value = new IntValue(defaultValue, min, max);
         this.add(key, value);
         return value;
      }

      private DoubleValue defineInRange(String key, double defaultValue, double min, double max) {
         DoubleValue value = new DoubleValue(defaultValue, min, max);
         this.add(key, value);
         return value;
      }

      private ConfigValue<List<? extends String>> defineList(String key, List<? extends String> defaultValue, java.util.function.Predicate<Object> validator) {
         ConfigValue<List<? extends String>> value = new ConfigValue<>(new ArrayList<>(defaultValue));
         this.add(key, value);
         return value;
      }

      private ConfigValue<List<? extends String>> defineListAllowEmpty(List<String> path, java.util.function.Supplier<List<? extends String>> defaultSupplier, java.util.function.Predicate<Object> validator) {
         return this.defineList(path.get(path.size() - 1), defaultSupplier.get(), validator);
      }

      private void add(String key, ConfigValue<?> value) {
         this.entries.add(new SpecEntry(this.section, key, this.pendingComment, value));
         this.pendingComment = "";
      }

      private ConfigSpec build() {
         return new ConfigSpec(this.path, List.copyOf(this.entries));
      }
   }

   private static final class SpecEntry {
      private final String section;
      private final String key;
      private final String comment;
      private final ConfigValue<?> current;

      private SpecEntry(String section, String key, String comment, ConfigValue<?> current) {
         this.section = section;
         this.key = key;
         this.comment = comment;
         this.current = current;
      }
   }

   private static Map<String, String> readToml(Path path) throws IOException {
      Map<String, String> values = new LinkedHashMap<>();
      String section = "";
      try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
         String line;
         while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
               continue;
            }
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
               section = trimmed.substring(1, trimmed.length() - 1).trim();
               continue;
            }
            int separator = trimmed.indexOf('=');
            if (separator <= 0) {
               continue;
            }
            String key = trimmed.substring(0, separator).trim();
            String value = trimmed.substring(separator + 1).trim();
            values.put(section + "." + key, value);
         }
      }
      return values;
   }

   private static List<String> parseStringList(String raw) {
      String trimmed = raw.trim();
      if (trimmed.equals("[]") || trimmed.isEmpty()) {
         return new ArrayList<>();
      }
      if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
         trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
      }
      if (trimmed.isEmpty()) {
         return new ArrayList<>();
      }
      List<String> result = new ArrayList<>();
      StringBuilder current = new StringBuilder();
      boolean inQuotes = false;
      for (int i = 0; i < trimmed.length(); ++i) {
         char character = trimmed.charAt(i);
         if (character == '"') {
            inQuotes = !inQuotes;
            continue;
         }
         if (character == ',' && !inQuotes) {
            String entry = current.toString().trim();
            if (!entry.isEmpty()) {
               result.add(entry);
            }
            current.setLength(0);
         } else {
            current.append(character);
         }
      }
      String entry = current.toString().trim();
      if (!entry.isEmpty()) {
         result.add(entry);
      }
      return result;
   }
}
