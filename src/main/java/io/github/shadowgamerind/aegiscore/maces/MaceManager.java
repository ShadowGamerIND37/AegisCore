package io.github.shadowgamerind.aegiscore.maces;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MaceManager {
   private static MaceManager instance;
   private final File macesFile = new File(AegisCore.get().getDataFolder(), "maces.yml");
   private YamlConfiguration macesConfig;
   private final Map<UUID, String> owners = new LinkedHashMap();

   public MaceManager() {
      if (!this.macesFile.getParentFile().exists()) {
         this.macesFile.getParentFile().mkdirs();
      }

      this.load();
   }

   public static void init() {
      if (instance == null) {
         instance = new MaceManager();
      }

   }

   public static MaceManager get() {
      if (instance == null) {
         init();
      }

      return instance;
   }

   private void load() {
      if (!this.macesFile.exists()) {
         try {
            this.macesFile.createNewFile();
         } catch (IOException e) {
            e.printStackTrace();
            return;
         }
      }

      this.macesConfig = YamlConfiguration.loadConfiguration(this.macesFile);
      this.owners.clear();
      ConfigurationSection section = this.macesConfig.getConfigurationSection("owners");
      if (section != null) {
         for(String key : section.getKeys(false)) {
            try {
               UUID uuid = UUID.fromString(key);
               String name = section.getString(key + ".name", key);
               this.owners.put(uuid, name);
            } catch (IllegalArgumentException var6) {
            }
         }
      }

   }

   public void save() {
      this.macesConfig.set("owners", (Object)null);

      for(Map.Entry<UUID, String> entry : this.owners.entrySet()) {
         this.macesConfig.set("owners." + String.valueOf(entry.getKey()) + ".name", entry.getValue());
      }

      try {
         this.macesConfig.save(this.macesFile);
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   public int getMaxMaces() {
      return AegisCore.get().getConfig().getInt("mace-limit-count", 5);
   }

   public boolean isLimitEnabled() {
      return AegisCore.get().getConfig().getBoolean("mace-limit");
   }

   public int countMacesInWorld() {
      int count = 0;

      for(Player player : Bukkit.getOnlinePlayers()) {
         count += this.countMacesInInventory(player.getInventory());
      }

      for(World world : Bukkit.getWorlds()) {
         for(Item entity : world.getEntitiesByClass(Item.class)) {
            if (entity.getItemStack().getType() == Material.MACE) {
               count += entity.getItemStack().getAmount();
            }
         }
      }

      return count;
   }

   public int countMacesInInventory(Inventory inv) {
      int count = 0;

      for(ItemStack item : inv.getContents()) {
         if (item != null && item.getType() == Material.MACE) {
            count += item.getAmount();
         }
      }

      return count;
   }

   public boolean isAtLimit() {
      return this.isLimitEnabled() && this.countMacesInWorld() >= this.getMaxMaces();
   }

   public void rebuildOwners() {
      this.owners.clear();

      for(Player player : Bukkit.getOnlinePlayers()) {
         int count = this.countMacesInInventory(player.getInventory());
         if (count > 0) {
            this.owners.put(player.getUniqueId(), player.getName());
         }
      }

      this.save();
   }

   public Map<UUID, String> getOwners() {
      return Collections.unmodifiableMap(this.owners);
   }

   public String getStatusSummary() {
      int current = this.countMacesInWorld();
      int max = this.getMaxMaces();
      return current + " / " + max + " maces in world";
   }
}
