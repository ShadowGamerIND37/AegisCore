package io.github.shadowgamerind.aegiscore.enchantlimits;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class EnchantLimitManager {
   private static EnchantLimitManager instance;
   private final AegisCore plugin;
   private final Map<Enchantment, Integer> enchantLimits = new HashMap();
   private final Set<String> bypassedItems = new HashSet();
   private final NamespacedKey bypassKey;
   private File limitsFile;
   private FileConfiguration limitsConfig;
   private File bypassFile;
   private FileConfiguration bypassConfig;

   public EnchantLimitManager(AegisCore plugin) {
      this.plugin = plugin;
      this.bypassKey = new NamespacedKey(plugin, "enchantlimit_bypass");
      this.setupFiles();
      this.loadLimits();
      this.loadBypassedItems();
   }

   public static void init(AegisCore plugin) {
      if (instance == null) {
         instance = new EnchantLimitManager(plugin);
      }

   }

   public static EnchantLimitManager get() {
      return instance;
   }

   private void setupFiles() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      this.limitsFile = new File(this.plugin.getDataFolder(), "enchantlimits.yml");
      if (!this.limitsFile.exists()) {
         this.plugin.saveResource("enchantlimits.yml", false);
      }

      this.limitsConfig = YamlConfiguration.loadConfiguration(this.limitsFile);
      this.bypassFile = new File(this.plugin.getDataFolder(), "enchantbypass.yml");
      if (!this.bypassFile.exists()) {
         try {
            this.bypassFile.createNewFile();
         } catch (IOException e) {
            this.plugin.getLogger().severe("Could not create enchantbypass.yml: " + e.getMessage());
         }
      }

      this.bypassConfig = YamlConfiguration.loadConfiguration(this.bypassFile);
   }

   private void loadLimits() {
      this.enchantLimits.clear();
      if (this.limitsConfig.contains("limits")) {
         for(String key : this.limitsConfig.getConfigurationSection("limits").getKeys(false)) {
            try {
               Enchantment enchant = Enchantment.getByKey(NamespacedKey.fromString(key));
               if (enchant != null) {
                  int limit = this.limitsConfig.getInt("limits." + key);
                  this.enchantLimits.put(enchant, limit);
                  Logger var10000 = this.plugin.getLogger();
                  String var10001 = enchant.getKey().getKey();
                  var10000.info("Loaded enchantment limit: " + var10001 + " = " + limit);
               } else {
                  this.plugin.getLogger().warning("Could not find enchantment: " + key);
               }
            } catch (Exception e) {
               this.plugin.getLogger().warning("Failed to load enchantment limit for: " + key + " - " + e.getMessage());
            }
         }
      } else {
         this.plugin.getLogger().info("No enchantment limits found in config");
      }

   }

   private void loadBypassedItems() {
      this.bypassedItems.clear();
      if (this.bypassConfig.contains("items")) {
         this.bypassedItems.addAll(this.bypassConfig.getStringList("items"));
      }

   }

   public boolean setLimit(Enchantment enchantment, int maxLevel) {
      if (enchantment == null) {
         this.plugin.getLogger().warning("Cannot set limit: enchantment is null");
         return false;
      } else {
         String enchantKey = enchantment.getKey().toString();
         this.plugin.getLogger().info("Setting limit for " + enchantKey + " to " + maxLevel);
         if (maxLevel < 0) {
            this.enchantLimits.remove(enchantment);
            this.limitsConfig.set("limits." + enchantKey, (Object)null);
            this.plugin.getLogger().info("Removed limit for " + enchantKey);
         } else {
            this.enchantLimits.put(enchantment, maxLevel);
            this.limitsConfig.set("limits." + enchantKey, maxLevel);
            if (maxLevel == 0) {
               this.plugin.getLogger().info("Banned enchantment: " + enchantKey);
            } else {
               this.plugin.getLogger().info("Set max level for " + enchantKey + " to " + maxLevel);
            }
         }

         try {
            this.limitsConfig.save(this.limitsFile);
            this.plugin.getLogger().info("Saved enchantment limits to file");
         } catch (IOException e) {
            this.plugin.getLogger().severe("Could not save enchantlimits.yml: " + e.getMessage());
         }

         this.applyLimitsToAllItems();
         return true;
      }
   }

   public boolean removeLimit(Enchantment enchantment) {
      if (enchantment != null && this.enchantLimits.containsKey(enchantment)) {
         String enchantKey = enchantment.getKey().toString();
         this.enchantLimits.remove(enchantment);
         this.limitsConfig.set("limits." + enchantKey, (Object)null);

         try {
            this.limitsConfig.save(this.limitsFile);
         } catch (IOException e) {
            this.plugin.getLogger().severe("Could not save enchantlimits.yml: " + e.getMessage());
         }

         this.applyLimitsToAllItems();
         return true;
      } else {
         return false;
      }
   }

   public int getLimit(Enchantment enchantment) {
      return (Integer)this.enchantLimits.getOrDefault(enchantment, -1);
   }

   public Map<Enchantment, Integer> getAllLimits() {
      return new HashMap(this.enchantLimits);
   }

   public boolean isBypassed(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         PersistentDataContainer container = meta.getPersistentDataContainer();
         String itemId = (String)container.get(this.bypassKey, PersistentDataType.STRING);
         return itemId != null && this.bypassedItems.contains(itemId);
      } else {
         return false;
      }
   }

   public boolean addBypass(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         PersistentDataContainer container = meta.getPersistentDataContainer();
         String existingId = (String)container.get(this.bypassKey, PersistentDataType.STRING);
         if (existingId != null && this.bypassedItems.contains(existingId)) {
            return true;
         } else {
            String itemId = UUID.randomUUID().toString();
            container.set(this.bypassKey, PersistentDataType.STRING, itemId);
            item.setItemMeta(meta);
            this.bypassedItems.add(itemId);
            this.bypassConfig.set("items", new ArrayList(this.bypassedItems));

            try {
               this.bypassConfig.save(this.bypassFile);
               this.plugin.getLogger().info("Added bypass for item: " + itemId.substring(0, 8) + "...");
            } catch (IOException e) {
               this.plugin.getLogger().severe("Could not save enchantbypass.yml: " + e.getMessage());
            }

            return true;
         }
      } else {
         this.plugin.getLogger().warning("Cannot add bypass: item is null or has no meta");
         return false;
      }
   }

   public boolean removeBypass(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         PersistentDataContainer container = meta.getPersistentDataContainer();
         String itemId = (String)container.get(this.bypassKey, PersistentDataType.STRING);
         if (itemId != null && this.bypassedItems.contains(itemId)) {
            container.remove(this.bypassKey);
            item.setItemMeta(meta);
            this.bypassedItems.remove(itemId);
            this.bypassConfig.set("items", new ArrayList(this.bypassedItems));

            try {
               this.bypassConfig.save(this.bypassFile);
               this.plugin.getLogger().info("Removed bypass for item: " + itemId.substring(0, 8) + "...");
            } catch (IOException e) {
               this.plugin.getLogger().severe("Could not save enchantbypass.yml: " + e.getMessage());
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public List<String> getBypassedItemIds() {
      return new ArrayList(this.bypassedItems);
   }

   public ItemStack applyLimitsToItem(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         if (this.isBypassed(item)) {
            return item;
         } else {
            ItemMeta meta = item.getItemMeta();
            boolean modified = false;

            for(Map.Entry<Enchantment, Integer> entry : this.enchantLimits.entrySet()) {
               Enchantment enchant = (Enchantment)entry.getKey();
               int maxLevel = (Integer)entry.getValue();
               if (meta.hasEnchant(enchant)) {
                  int currentLevel = meta.getEnchantLevel(enchant);
                  if (maxLevel == 0) {
                     meta.removeEnchant(enchant);
                     modified = true;
                     this.plugin.getLogger().info("Removed banned enchantment " + enchant.getKey().getKey() + " from item");
                  } else if (maxLevel > 0 && currentLevel > maxLevel) {
                     meta.removeEnchant(enchant);
                     meta.addEnchant(enchant, maxLevel, true);
                     modified = true;
                     this.plugin.getLogger().info("Downgraded " + enchant.getKey().getKey() + " from " + currentLevel + " to " + maxLevel);
                  }
               }
            }

            if (modified) {
               item.setItemMeta(meta);
            }

            return item;
         }
      } else {
         return item;
      }
   }

   private void applyLimitsToAllItems() {
      this.plugin.getLogger().info("Applying enchantment limits to all online players...");

      for(Player player : Bukkit.getOnlinePlayers()) {
         for(int i = 0; i < player.getInventory().getSize(); ++i) {
            ItemStack item = player.getInventory().getItem(i);
            if (item != null) {
               ItemStack limited = this.applyLimitsToItem(item);
               if (limited != item) {
                  player.getInventory().setItem(i, limited);
               }
            }
         }

         ItemStack[] armor = player.getInventory().getArmorContents();

         for(int i = 0; i < armor.length; ++i) {
            if (armor[i] != null) {
               ItemStack limited = this.applyLimitsToItem(armor[i]);
               if (limited != armor[i]) {
                  armor[i] = limited;
               }
            }
         }

         player.getInventory().setArmorContents(armor);
         ItemStack offhand = player.getInventory().getItemInOffHand();
         if (offhand != null) {
            ItemStack limited = this.applyLimitsToItem(offhand);
            if (limited != offhand) {
               player.getInventory().setItemInOffHand(limited);
            }
         }

         for(int i = 0; i < player.getEnderChest().getSize(); ++i) {
            ItemStack item = player.getEnderChest().getItem(i);
            if (item != null) {
               ItemStack limited = this.applyLimitsToItem(item);
               if (limited != item) {
                  player.getEnderChest().setItem(i, limited);
               }
            }
         }
      }

      this.plugin.getLogger().info("Applied enchantment limits to all online players' items");
   }
}
