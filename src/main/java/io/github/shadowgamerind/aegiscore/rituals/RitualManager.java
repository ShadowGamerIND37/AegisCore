package io.github.shadowgamerind.aegiscore.rituals;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class RitualManager {
   private static File file;
   private static YamlConfiguration config;
   private static final Map<Material, Integer> ritualCrafts = new HashMap<>();

   private RitualManager() {
   }

   public static void init() {
      AegisCore plugin = AegisCore.get();
      file = new File(plugin.getDataFolder(), "ritualcrafts.yml");
      if (!file.exists()) {
         plugin.saveResource("ritualcrafts.yml", false);
      }
      config = YamlConfiguration.loadConfiguration(file);
      load();
   }

   private static void load() {
      ritualCrafts.clear();
      if (config == null) {
         return;
      }

      ConfigurationSection section = config.getConfigurationSection("rituals");
      if (section == null) {
         return;
      }
      for (String key : section.getKeys(false)) {
         Material material = Material.matchMaterial(key);
         int seconds = section.getInt(key, -1);
         if (material == null || !material.isItem()) {
            AegisCore.get().getLogger().warning("Ignoring invalid ritual item in ritualcrafts.yml: " + key);
         } else if (!isValidDuration(seconds)) {
            AegisCore.get().getLogger().warning("Ignoring invalid ritual duration for " + key + "; expected 1 to 86400 seconds.");
         } else {
            ritualCrafts.put(material, seconds);
         }
      }
   }

   public static void addRitualCraft(Material material, int seconds) {
      if (material == null || !material.isItem()) {
         throw new IllegalArgumentException("Ritual crafts must be items.");
      }
      if (!isValidDuration(seconds)) {
         throw new IllegalArgumentException("Ritual duration must be between 1 and 86400 seconds.");
      }
      ritualCrafts.put(material, seconds);
      config.set("rituals." + material.name(), seconds);
      save();
   }

   public static boolean isRitualItem(Material material) {
      return ritualCrafts.containsKey(material);
   }

   public static boolean isValidDuration(int seconds) {
      return seconds >= 1 && seconds <= 86_400;
   }

   public static int getTime(Material material) {
      return ritualCrafts.getOrDefault(material, 60);
   }

   public static Map<Material, Integer> getAllRitualCrafts() {
      return Collections.unmodifiableMap(new HashMap<>(ritualCrafts));
   }

   public static boolean removeRitualCraft(Material material) {
      if (material == null || ritualCrafts.remove(material) == null) {
         return false;
      }
      config.set("rituals." + material.name(), null);
      save();
      return true;
   }

   private static void save() {
      try {
         config.save(file);
      } catch (IOException exception) {
         AegisCore.get().getLogger().log(java.util.logging.Level.SEVERE, "Could not save ritualcrafts.yml.", exception);
      }
   }
}
