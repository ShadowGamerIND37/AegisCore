package io.github.shadowgamerind.aegiscore.itemlimits;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public final class ItemLimitManager {
   private static File file;
   private static FileConfiguration config;
   private static final Map<Material, Integer> limits = new HashMap<>();

   private ItemLimitManager() {
   }

   public static void init() {
      File dataFolder = AegisCore.get().getDataFolder();
      if (!dataFolder.exists() && !dataFolder.mkdirs()) {
         AegisCore.get().getLogger().severe("Could not create the AegisCore data folder.");
         return;
      }

      file = new File(dataFolder, "itemlimits.yml");
      if (!file.exists()) {
         try {
            if (!file.createNewFile()) {
               AegisCore.get().getLogger().warning("Could not create itemlimits.yml; using an empty item-limit list.");
            }
         } catch (IOException exception) {
            AegisCore.get().getLogger().log(Level.SEVERE, "Could not create itemlimits.yml.", exception);
            return;
         }
      }

      config = YamlConfiguration.loadConfiguration(file);
      loadLimits();
   }

   public static void loadLimits() {
      limits.clear();
      if (config == null) {
         return;
      }

      for (String key : config.getKeys(false)) {
         Material material = Material.matchMaterial(key);
         if (material == null || !material.isItem()) {
            AegisCore.get().getLogger().warning("Ignoring invalid item-limit material in itemlimits.yml: " + key);
            continue;
         }

         int amount = config.getInt(key, -1);
         if (amount < 0) {
            AegisCore.get().getLogger().warning("Ignoring negative item limit for " + key + ". Use /itemlimit remove while holding the item to clear a limit.");
            continue;
         }
         limits.put(material, amount);
      }
   }

   public static void saveLimits() {
      if (config == null || file == null) {
         AegisCore.get().getLogger().warning("Item limits are not initialized; cannot save changes.");
         return;
      }

      for (String key : config.getKeys(false)) {
         config.set(key, null);
      }
      limits.forEach((material, amount) -> config.set(material.name(), amount));

      try {
         config.save(file);
      } catch (IOException exception) {
         AegisCore.get().getLogger().log(Level.SEVERE, "Could not save itemlimits.yml.", exception);
      }
   }

   public static void setLimit(Material material, int amount) {
      if (material == null || !material.isItem()) {
         throw new IllegalArgumentException("Item limits require a valid item material.");
      }
      if (amount < 0) {
         throw new IllegalArgumentException("Item limit must be zero or greater; remove it to disable the limit.");
      }
      limits.put(material, amount);
      saveLimits();
   }

   public static void removeLimit(Material material) {
      if (material == null) {
         return;
      }
      limits.remove(material);
      if (config != null) {
         config.set(material.name(), null);
      }
      saveLimits();
   }

   public static Integer getLimit(Material material) {
      return limits.get(material);
   }

   public static Map<Material, Integer> getAllLimits() {
      return Collections.unmodifiableMap(new HashMap<>(limits));
   }
}
