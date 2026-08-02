package com.astryxion.mobamputation.common.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

public final class AmputationRuleConfig {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
   private static final Path CONFIG_PATH;
   private static volatile RulesFile rules;
   private static volatile boolean loaded;
   private static volatile long lastModifiedMillis = Long.MIN_VALUE;

   private AmputationRuleConfig() {
   }

   public static void ensureLoaded() {
      reloadIfChanged();
   }

   public static synchronized void reload() {
      loaded = false;
      lastModifiedMillis = Long.MIN_VALUE;
      load();
   }

   public static OptionalInt resolveChance(ItemStack stack) {
      ensureLoaded();
      if (!stack.isEmpty() && !rules.allowAnyItem) {
         OptionalInt var10000;
         switch (rules.mode()) {
            case WHITELIST -> var10000 = resolveWhitelistChance(stack);
            case BLACKLIST -> var10000 = matchesAny(stack) ? OptionalInt.of(0) : OptionalInt.empty();
            default -> throw new IncompatibleClassChangeError();
         }

         return var10000;
      } else {
         return OptionalInt.empty();
      }
   }

   private static OptionalInt resolveWhitelistChance(ItemStack stack) {
      for(CompiledRule rule : rules.compiledRules) {
         if (rule.matches(stack)) {
            return OptionalInt.of(rule.chancePercent());
         }
      }

      return OptionalInt.of(0);
   }

   private static boolean matchesAny(ItemStack stack) {
      for(CompiledRule rule : rules.compiledRules) {
         if (rule.matches(stack)) {
            return true;
         }
      }

      return false;
   }

   private static synchronized void reloadIfChanged() {
      try {
         if (Files.notExists(CONFIG_PATH, new LinkOption[0])) {
            if (!loaded) {
               load();
            }

            return;
         }

         long modified = Files.getLastModifiedTime(CONFIG_PATH).toMillis();
         if (!loaded || modified != lastModifiedMillis) {
            loaded = false;
            load();
         }
      } catch (IOException exception) {
         if (!loaded) {
            LOGGER.warn("Failed to check amputation rules timestamp at {}. Falling back to load.", CONFIG_PATH, exception);
            load();
         }
      }
   }

   private static synchronized void load() {
      if (!loaded) {
         try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.notExists(CONFIG_PATH, new LinkOption[0])) {
               writeDefaults();
               rules = AmputationRuleConfig.RulesFile.defaults();
               lastModifiedMillis = Files.getLastModifiedTime(CONFIG_PATH).toMillis();
               loaded = true;
               return;
            }

            Reader reader = Files.newBufferedReader(CONFIG_PATH);

            try {
               RulesFile parsed = (RulesFile)GSON.fromJson(reader, RulesFile.class);
               rules = parsed == null ? AmputationRuleConfig.RulesFile.defaults() : parsed.sanitized();
            } catch (Throwable var4) {
               if (reader != null) {
                  try {
                     reader.close();
                  } catch (Throwable var3) {
                     var4.addSuppressed(var3);
                  }
               }

               throw var4;
            }

            if (reader != null) {
               reader.close();
            }

            lastModifiedMillis = Files.getLastModifiedTime(CONFIG_PATH).toMillis();
         } catch (JsonParseException | IOException exception) {
            LOGGER.warn("Failed to load amputation rules from {}. Falling back to defaults.", CONFIG_PATH, exception);
            rules = AmputationRuleConfig.RulesFile.defaults();
            lastModifiedMillis = Long.MIN_VALUE;
         }

         loaded = true;
      }
   }

   private static void writeDefaults() throws IOException {
      Writer writer = Files.newBufferedWriter(CONFIG_PATH);

      try {
         GSON.toJson(AmputationRuleConfig.RulesFile.defaults(), writer);
      } catch (Throwable var4) {
         if (writer != null) {
            try {
               writer.close();
            } catch (Throwable var3) {
               var4.addSuppressed(var3);
            }
         }

         throw var4;
      }

      if (writer != null) {
         writer.close();
      }

   }

   static {
      CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("mobamputation").resolve("amputation_rules.json");
      rules = AmputationRuleConfig.RulesFile.defaults();
   }

   private static enum Mode {
      WHITELIST,
      BLACKLIST;

      private static Mode parse(String value) {
         if (value == null) {
            return BLACKLIST;
         } else {
            return "whitelist".equalsIgnoreCase(value) ? WHITELIST : BLACKLIST;
         }
      }

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{WHITELIST, BLACKLIST};
      }
   }

   private static record CompiledRule(ResourceLocation itemId, TagKey<Item> itemTag, int chancePercent) {
      private boolean matches(ItemStack stack) {
         if (this.itemId != null) {
            return this.itemId.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
         } else {
            return this.itemTag != null && stack.is(this.itemTag);
         }
      }
   }

   private static final class RulesFile {
      private String mode = "blacklist";
      private boolean allowAnyItem = true;
      private List<RuleEntry> items = new ArrayList();
      private transient Mode parsedMode;
      private transient List<CompiledRule> compiledRules;

      private RulesFile() {
         this.parsedMode = AmputationRuleConfig.Mode.BLACKLIST;
         this.compiledRules = List.of();
      }

      private static RulesFile defaults() {
         RulesFile defaults = new RulesFile();
         defaults.parsedMode = AmputationRuleConfig.Mode.BLACKLIST;
         defaults.compiledRules = List.of();
         return defaults;
      }

      private RulesFile sanitized() {
         this.parsedMode = AmputationRuleConfig.Mode.parse(this.mode);
         this.compiledRules = compileRules(this.items);
         return this;
      }

      private static List<CompiledRule> compileRules(List<RuleEntry> entries) {
         if (entries != null && !entries.isEmpty()) {
            List<CompiledRule> compiled = new ArrayList();

            for(RuleEntry entry : entries) {
               if (entry != null) {
                  int chancePercent = Mth.clamp((int)Math.round(entry.chance * (double)100.0F), 0, 100);
                  if (entry.id != null && !entry.id.isBlank()) {
                     ResourceLocation itemId = ResourceLocation.tryParse(entry.id.trim());
                     if (itemId != null) {
                        compiled.add(new CompiledRule(itemId, (TagKey)null, chancePercent));
                     } else {
                        AmputationRuleConfig.LOGGER.warn("Ignoring invalid amputation rule item id '{}'", entry.id);
                     }
                  } else if (entry.tag != null && !entry.tag.isBlank()) {
                     String normalizedTag = entry.tag.startsWith("#") ? entry.tag.substring(1) : entry.tag;
                     ResourceLocation tagId = ResourceLocation.tryParse(normalizedTag);
                     if (tagId != null) {
                        compiled.add(new CompiledRule((ResourceLocation)null, TagKey.create(Registries.ITEM, tagId), chancePercent));
                     } else {
                        AmputationRuleConfig.LOGGER.warn("Ignoring invalid amputation rule item tag '{}'", entry.tag);
                     }
                  }
               }
            }

            return List.copyOf(compiled);
         } else {
            return List.of();
         }
      }

      private Mode mode() {
         return this.parsedMode == null ? AmputationRuleConfig.Mode.parse(this.mode) : this.parsedMode;
      }
   }

   private static final class RuleEntry {
      private String id;
      private String tag;
      @SerializedName("chance")
      private double chance = (double)1.0F;
   }
}
