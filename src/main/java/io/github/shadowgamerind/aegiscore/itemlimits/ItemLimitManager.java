package io.github.shadowgamerind.aegiscore.itemlimits;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ItemLimitManager {
   private static File file;
   private static FileConfiguration config;
   private static final Map<Material, Integer> limits = new HashMap();

   public static void init() {
      file = new File(AegisCore.get().getDataFolder(), "itemlimits.yml");
      if (!file.exists()) {
         try {
            file.createNewFile();
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      config = YamlConfiguration.loadConfiguration(file);
      loadLimits();
   }

   public static void loadLimits() {
      limits.clear();

      for(String key : config.getKeys(false)) {
         Material mat = Material.getMaterial(key);
         if (mat != null) {
            limits.put(mat, config.getInt(key));
         }
      }

   }

   public static void saveLimits() {
      for(Map.Entry<Material, Integer> entry : limits.entrySet()) {
         config.set(((Material)entry.getKey()).name(), entry.getValue());
      }

      try {
         config.save(file);
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   public static void setLimit(Material material, int amount) {
      limits.put(material, amount);
      saveLimits();
   }

   public static void removeLimit(Material material) {
      limits.remove(material);
      config.set(material.name(), (Object)null);
      saveLimits();
   }

   public static Integer getLimit(Material material) {
      return (Integer)limits.get(material);
   }

   public static Map<Material, Integer> getAllLimits() {
      return Collections.unmodifiableMap(limits);
   }
}
