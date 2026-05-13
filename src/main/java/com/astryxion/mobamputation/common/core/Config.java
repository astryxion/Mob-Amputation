package com.astryxion.mobamputation.common.core;

import java.util.List;
import java.util.OptionalInt;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;

public final class Config {
   public static final boolean DEFAULT_HEADLESS_DEATH = true;
   public static final boolean DEFAULT_TOOL_EFFECT = true;
   public static final int DEFAULT_GIB_CHANCE = 100;
   public static final boolean DEFAULT_ALLOW_PROJECTILE_GIBBING = true;
   public static final boolean DEFAULT_PLAYER_GIBS = true;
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
   public static final ForgeConfigSpec COMMON_SPEC;
   public static final ForgeConfigSpec CLIENT_SPEC;
   public static final Common COMMON;
   public static final Client CLIENT;

   private Config() {
   }

   public static int getAmputatedPartLifetimeSeconds() {
      return Mth.clamp(Math.round((float)(Integer)CLIENT.gibGroundTime.get() / 20.0F), 1, 300);
   }

   public static int getDefaultAmputatedPartLifetimeSeconds() {
      return 5;
   }

   public static void setAmputatedPartLifetimeSeconds(int seconds) {
      int clampedSeconds = Mth.clamp(seconds, 1, 300);
      int groundTicks = clampedSeconds * 20;
      CLIENT.gibGroundTime.set(groundTicks);
      CLIENT.gibTime.set(Math.max(1000, groundTicks + 20));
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
      if (ForgeRegistries.ENTITY_TYPES.containsValue(projectile.getType())) {
         typeId = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(projectile.getType()));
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
      Pair<Common, ForgeConfigSpec> commonSpec = (new ForgeConfigSpec.Builder()).configure(Common::new);
      Pair<Client, ForgeConfigSpec> clientSpec = (new ForgeConfigSpec.Builder()).configure(Client::new);
      COMMON = (Common)commonSpec.getLeft();
      CLIENT = (Client)clientSpec.getLeft();
      COMMON_SPEC = (ForgeConfigSpec)commonSpec.getRight();
      CLIENT_SPEC = (ForgeConfigSpec)clientSpec.getRight();
   }

   public static final class Common {
      public final ForgeConfigSpec.BooleanValue headlessDeath;
      public final ForgeConfigSpec.BooleanValue toolEffect;
      public final ForgeConfigSpec.IntValue gibChance;
      public final ForgeConfigSpec.BooleanValue allowProjectileGibbing;
      public final ForgeConfigSpec.BooleanValue playerGibs;
      public final ForgeConfigSpec.BooleanValue enableArmAmputation;
      public final ForgeConfigSpec.BooleanValue enableHeadAmputation;
      public final ForgeConfigSpec.BooleanValue enableLegAmputation;
      public final ForgeConfigSpec.BooleanValue enableAnimalDecapitation;
      public final ForgeConfigSpec.DoubleValue headlessDeathDelaySeconds;
      public final ForgeConfigSpec.ConfigValue<List<? extends String>> projectileList;

      private Common(ForgeConfigSpec.Builder builder) {
         builder.push("gameplay");
         this.headlessDeath = builder.comment("If true, mobs that lose their head die after the original 40-99 tick delay (about 2-5 seconds).").define("headlessDeath", true);
         this.toolEffect = builder.comment("Use the original tool-based detach chances for melee and the original 33% fallback for projectiles.").define("toolEffect", true);
         this.gibChance = builder.comment("Fallback detachment chance when toolEffect is disabled or no projectile override is present.").defineInRange("gibChance", 100, 0, 100);
         this.allowProjectileGibbing = builder.comment("Allow arrows and other projectiles to detach limbs.").define("allowProjectileGibbing", true);
         this.playerGibs = builder.comment("Allow other players to be visually dismembered as well.").define("playerGibs", true);
         this.enableArmAmputation = builder.comment("Enable arm amputation.").define("enableArmAmputation", true);
         this.enableHeadAmputation = builder.comment("Enable head amputation.").define("enableHeadAmputation", true);
         this.enableLegAmputation = builder.comment("Enable leg amputation.").define("enableLegAmputation", true);
         this.enableAnimalDecapitation = builder.comment("Enable head-only decapitation for supported vanilla animals.").define("enableAnimalDecapitation", false);
         this.headlessDeathDelaySeconds = builder.comment("Delayed death after decapitation in seconds. Set to 0 to disable. Animals use half this value.").defineInRange("headlessDeathDelaySeconds", (double)5.0F, (double)0.0F, (double)30.0F);
         this.projectileList = builder.comment("Optional per-projectile chances, for example minecraft:arrow=33 or net.minecraft.world.entity.projectile.ThrownTrident=100.").defineList("projectileList", List.of(), (entry) -> entry instanceof String);
         builder.pop();
      }
   }

   public static final class Client {
      public final ForgeConfigSpec.IntValue gibTime;
      public final ForgeConfigSpec.IntValue gibGroundTime;
      public final ForgeConfigSpec.BooleanValue blood;
      public final ForgeConfigSpec.IntValue bloodCount;
      public final ForgeConfigSpec.BooleanValue bloodSplurt;
      public final ForgeConfigSpec.BooleanValue infiniteBloodParticles;
      public final ForgeConfigSpec.BooleanValue greenBlood;
      public final ForgeConfigSpec.BooleanValue showPlayerGibs;

      private Client(ForgeConfigSpec.Builder builder) {
         builder.push("client");
         this.gibTime = builder.comment("Lifetime in ticks for detached gibs.").defineInRange("gibTime", 1000, 0, 20000);
         this.gibGroundTime = builder.comment("Time in ticks that a gib can remain on the ground before fading.").defineInRange("gibGroundTime", 100, 0, 20000);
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
