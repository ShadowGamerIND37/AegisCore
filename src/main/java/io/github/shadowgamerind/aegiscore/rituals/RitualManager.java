package io.github.shadowgamerind.aegiscore.rituals;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

public class RitualManager {
   private static File file;
   private static YamlConfiguration config;
   private static final Map<Material, Integer> ritualCrafts = new HashMap();

   public static void init() {
      file = new File(AegisCore.get().getDataFolder(), "ritualcrafts.yml");
      if (!file.exists()) {
         AegisCore.get().saveResource("ritualcrafts.yml", false);
      }

      config = YamlConfiguration.loadConfiguration(file);
      load();
   }

   private static void load() {
      ritualCrafts.clear();
      if (config.contains("rituals")) {
         for(String key : config.getConfigurationSection("rituals").getKeys(false)) {
            Material mat = Material.matchMaterial(key);
            int time = config.getInt("rituals." + key);
            if (mat != null) {
               ritualCrafts.put(mat, time);
            }
         }

      }
   }

   public static void addRitualCraft(Material mat, int seconds) {
      ritualCrafts.put(mat, seconds);
      config.set("rituals." + mat.name(), seconds);
      save();
   }

   public static boolean isRitualItem(Material mat) {
      return ritualCrafts.containsKey(mat);
   }

   public static int getTime(Material mat) {
      return (Integer)ritualCrafts.getOrDefault(mat, 60);
   }

   public static Map<Material, Integer> getAllRitualCrafts() {
      return new HashMap(ritualCrafts);
   }

   public static boolean removeRitualCraft(Material mat) {
      if (!ritualCrafts.containsKey(mat)) {
         return false;
      } else {
         ritualCrafts.remove(mat);
         config.set("rituals." + mat.name(), (Object)null);
         save();
         return true;
      }
   }

   private static void save() {
      try {
         config.save(file);
      } catch (Exception e) {
         e.printStackTrace();
      }

   }
}
