package com.astryxion.mobamputation.common.core;

import com.mojang.logging.LogUtils;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
   public static ConfigBackend BACKEND;
   public static Spec COMMON_SPEC;
   public static Spec CLIENT_SPEC;
   public static Common COMMON;
   public static Client CLIENT;
   private static Set<Identifier> cachedMobBlacklist = Set.of();
   private static int cachedMobBlacklistHash = Integer.MIN_VALUE;

   private Config() {
   }

   public static void bootstrap(ConfigBackend backend) {
      BACKEND = backend;
      COMMON = backend.common();
      CLIENT = backend.client();
      COMMON_SPEC = backend.commonSpec();
      CLIENT_SPEC = backend.clientSpec();
   }

   public static void bindCommonModConfig() {
      BACKEND.bindCommon();
      onCommonConfigReload();
   }

   public static void onCommonConfigReload() {
      clearCommonConfigValueCaches();
      clearMobBlacklistCache();
      if (COMMON_SPEC != null && COMMON_SPEC.isLoaded()) {
         LOGGER.info("Mob amputation blacklist: {}", getMobBlacklist());
      }
   }

   public static void clearMobBlacklistCache() {
      cachedMobBlacklistHash = Integer.MIN_VALUE;
      cachedMobBlacklist = Set.of();
   }

   private static void clearCommonConfigValueCaches() {
      if (COMMON_SPEC == null || !COMMON_SPEC.isLoaded()) {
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
      if (BACKEND != null) {
         BACKEND.pollCommonReload();
      }
   }

   public static boolean isMobBlacklisted(Entity entity) {
      if (entity == null || COMMON_SPEC == null || !COMMON_SPEC.isLoaded()) {
         return false;
      }

      Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return id != null && getMobBlacklist().contains(id);
   }

   public static boolean isMobBlacklisted(EntityType<?> entityType) {
      if (entityType == null || COMMON_SPEC == null || !COMMON_SPEC.isLoaded()) {
         return false;
      }

      Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
      return id != null && getMobBlacklist().contains(id);
   }

   private static Set<Identifier> getMobBlacklist() {
      if (COMMON_SPEC == null || !COMMON_SPEC.isLoaded()) {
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

      for (Object entry : entries) {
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
      Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType());
      if (key != null) {
         typeId = String.valueOf(key);
      }

      for (String entry : COMMON.projectileList.get()) {
         String trimmed = entry.trim();
         int separator = trimmed.lastIndexOf(61);
         if (separator > 0 && separator < trimmed.length() - 1) {
            String keyName = trimmed.substring(0, separator).trim();
            OptionalInt chance = parseChance(trimmed.substring(separator + 1).trim());
            if (!chance.isEmpty() && (keyName.equalsIgnoreCase(typeId) || keyName.equals(projectile.getClass().getName()) || keyName.equalsIgnoreCase(projectile.getClass().getSimpleName()))) {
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

   public interface Spec {
      boolean isLoaded();

      void save();
   }

   public interface Value<T> {
      T get();

      void set(T value);

      default void clearCache() {
      }
   }

   public static final class Common {
      public final Value<Boolean> headlessDeath;
      public final Value<Boolean> toolEffect;
      public final Value<Integer> gibChance;
      public final Value<Boolean> allowProjectileGibbing;
      public final Value<Boolean> playerGibs;
      public final Value<Boolean> enableArmAmputation;
      public final Value<Boolean> enableHeadAmputation;
      public final Value<Boolean> enableLegAmputation;
      public final Value<Boolean> enableAnimalDecapitation;
      public final Value<Double> headlessDeathDelaySeconds;
      public final Value<Integer> gibTime;
      public final Value<Integer> gibGroundTime;
      public final Value<List<? extends String>> mobBlacklist;
      public final Value<List<? extends String>> projectileList;

      public Common(
         Value<Boolean> headlessDeath,
         Value<Boolean> toolEffect,
         Value<Integer> gibChance,
         Value<Boolean> allowProjectileGibbing,
         Value<Boolean> playerGibs,
         Value<Boolean> enableArmAmputation,
         Value<Boolean> enableHeadAmputation,
         Value<Boolean> enableLegAmputation,
         Value<Boolean> enableAnimalDecapitation,
         Value<Double> headlessDeathDelaySeconds,
         Value<Integer> gibTime,
         Value<Integer> gibGroundTime,
         Value<List<? extends String>> mobBlacklist,
         Value<List<? extends String>> projectileList
      ) {
         this.headlessDeath = headlessDeath;
         this.toolEffect = toolEffect;
         this.gibChance = gibChance;
         this.allowProjectileGibbing = allowProjectileGibbing;
         this.playerGibs = playerGibs;
         this.enableArmAmputation = enableArmAmputation;
         this.enableHeadAmputation = enableHeadAmputation;
         this.enableLegAmputation = enableLegAmputation;
         this.enableAnimalDecapitation = enableAnimalDecapitation;
         this.headlessDeathDelaySeconds = headlessDeathDelaySeconds;
         this.gibTime = gibTime;
         this.gibGroundTime = gibGroundTime;
         this.mobBlacklist = mobBlacklist;
         this.projectileList = projectileList;
      }
   }

   public static final class Client {
      public final Value<Boolean> blood;
      public final Value<Integer> bloodCount;
      public final Value<Boolean> bloodSplurt;
      public final Value<Boolean> infiniteBloodParticles;
      public final Value<Boolean> greenBlood;
      public final Value<Boolean> showPlayerGibs;

      public Client(
         Value<Boolean> blood,
         Value<Integer> bloodCount,
         Value<Boolean> bloodSplurt,
         Value<Boolean> infiniteBloodParticles,
         Value<Boolean> greenBlood,
         Value<Boolean> showPlayerGibs
      ) {
         this.blood = blood;
         this.bloodCount = bloodCount;
         this.bloodSplurt = bloodSplurt;
         this.infiniteBloodParticles = infiniteBloodParticles;
         this.greenBlood = greenBlood;
         this.showPlayerGibs = showPlayerGibs;
      }
   }

   public interface ConfigBackend {
      Common common();

      Client client();

      Spec commonSpec();

      Spec clientSpec();

      void bindCommon();

      void pollCommonReload();
   }
}
