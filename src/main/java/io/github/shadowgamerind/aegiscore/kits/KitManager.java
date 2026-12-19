package io.github.shadowgamerind.aegiscore.kits;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class KitManager {
   private static KitManager instance;
   private final File kitsFile = new File(AegisCore.get().getDataFolder(), "kits.yml");
   private YamlConfiguration kitsConfig;
   private final Map<String, Kit> kits = new HashMap();
   private final Map<UUID, Map<String, Long>> cooldowns = new HashMap();
   private final Map<UUID, Set<String>> claimedOneTimeKits = new HashMap();

   public KitManager() {
      if (!this.kitsFile.getParentFile().exists()) {
         this.kitsFile.getParentFile().mkdirs();
      }

      this.loadKits();
      this.loadCooldowns();
      this.loadClaimedKits();
      AegisCore.get().getLogger().info("Loaded " + this.kits.size() + " kits from kits.yml");
   }

   public static void init() {
      if (instance == null) {
         instance = new KitManager();
      }

   }

   public static KitManager get() {
      if (instance == null) {
         init();
      }

      return instance;
   }

   private void loadKits() {
      if (!this.kitsFile.exists()) {
         try {
            this.kitsFile.createNewFile();
            AegisCore.get().getLogger().info("Created kits.yml file");
         } catch (IOException e) {
            e.printStackTrace();
            AegisCore.get().getLogger().severe("Failed to create kits.yml file!");
            return;
         }
      }

      this.kitsConfig = YamlConfiguration.loadConfiguration(this.kitsFile);
      ConfigurationSection kitsSection = this.kitsConfig.getConfigurationSection("kits");
      if (kitsSection != null) {
         for(String kitName : kitsSection.getKeys(false)) {
            ConfigurationSection kitSection = kitsSection.getConfigurationSection(kitName);
            if (kitSection != null) {
               Kit kit = new Kit(kitName);
               ConfigurationSection itemsSection = kitSection.getConfigurationSection("items");
               if (itemsSection != null) {
                  for(String slotStr : itemsSection.getKeys(false)) {
                     try {
                        int slot = Integer.parseInt(slotStr);
                        ItemStack item = itemsSection.getItemStack(slotStr);
                        if (item != null && item.getType() != Material.AIR) {
                           kit.setItem(slot, item);
                        }
                     } catch (NumberFormatException var11) {
                        AegisCore.get().getLogger().warning("Invalid slot number in kit '" + kitName + "': " + slotStr);
                     }
                  }
               }

               kit.setFirstJoin(kitSection.getBoolean("first-join", false));
               kit.setOneTimeUse(kitSection.getBoolean("one-time-use", false));
               kit.setRequiresPermission(kitSection.getBoolean("requires-permission", false));
               kit.setCooldown(kitSection.getInt("cooldown", 0));
               this.kits.put(kitName.toLowerCase(), kit);
               AegisCore.get().getLogger().info("Loaded kit: " + kitName + " (" + kit.getItems().size() + " items)");
            }
         }
      }

   }

   private void loadCooldowns() {
      ConfigurationSection cooldownsSection = this.kitsConfig.getConfigurationSection("cooldowns");
      if (cooldownsSection != null) {
         for(String playerId : cooldownsSection.getKeys(false)) {
            try {
               UUID uuid = UUID.fromString(playerId);
               ConfigurationSection playerCooldowns = cooldownsSection.getConfigurationSection(playerId);
               if (playerCooldowns != null) {
                  Map<String, Long> playerMap = new HashMap();

                  for(String kitName : playerCooldowns.getKeys(false)) {
                     playerMap.put(kitName.toLowerCase(), playerCooldowns.getLong(kitName));
                  }

                  this.cooldowns.put(uuid, playerMap);
               }
            } catch (IllegalArgumentException var9) {
               AegisCore.get().getLogger().warning("Invalid UUID in cooldowns: " + playerId);
            }
         }
      }

   }

   private void loadClaimedKits() {
      ConfigurationSection claimedSection = this.kitsConfig.getConfigurationSection("claimed-one-time");
      if (claimedSection != null) {
         for(String playerId : claimedSection.getKeys(false)) {
            try {
               UUID uuid = UUID.fromString(playerId);
               List<String> claimedList = claimedSection.getStringList(playerId);
               Set<String> claimedSet = new HashSet(claimedList);
               this.claimedOneTimeKits.put(uuid, claimedSet);
            } catch (IllegalArgumentException var7) {
               AegisCore.get().getLogger().warning("Invalid UUID in claimed-one-time: " + playerId);
            }
         }
      }

   }

   public void saveKits() {
      this.kitsConfig.set("kits", (Object)null);
      this.kitsConfig.set("cooldowns", (Object)null);
      this.kitsConfig.set("claimed-one-time", (Object)null);

      for(Kit kit : this.kits.values()) {
         String path = "kits." + kit.getName();
         this.kitsConfig.set(path + ".first-join", kit.isFirstJoin());
         this.kitsConfig.set(path + ".one-time-use", kit.isOneTimeUse());
         this.kitsConfig.set(path + ".requires-permission", kit.requiresPermission());
         this.kitsConfig.set(path + ".cooldown", kit.getCooldown());
         Map<Integer, ItemStack> items = kit.getItems();

         for(Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
            this.kitsConfig.set(path + ".items." + String.valueOf(entry.getKey()), entry.getValue());
         }
      }

      for(Map.Entry<UUID, Map<String, Long>> entry : this.cooldowns.entrySet()) {
         String playerPath = "cooldowns." + String.valueOf(entry.getKey());

         for (Map.Entry<String, Long> cooldownEntry : entry.getValue().entrySet()) {
            this.kitsConfig.set(playerPath + "." + cooldownEntry.getKey(), cooldownEntry.getValue());
         }
      }

      for(Map.Entry<UUID, Set<String>> entry : this.claimedOneTimeKits.entrySet()) {
         this.kitsConfig.set("claimed-one-time." + String.valueOf(entry.getKey()), new ArrayList((Collection)entry.getValue()));
      }

      try {
         this.kitsConfig.save(this.kitsFile);
         AegisCore.get().getLogger().info("Saved " + this.kits.size() + " kits to kits.yml");
      } catch (IOException e) {
         e.printStackTrace();
         AegisCore.get().getLogger().severe("Failed to save kits.yml!");
      }

   }

   public void createKit(String name) {
      this.kits.put(name.toLowerCase(), new Kit(name));
      this.saveKits();
      AegisCore.get().getLogger().info("Created new kit: " + name);
   }

   public boolean kitExists(String name) {
      return this.kits.containsKey(name.toLowerCase());
   }

   public Kit getKit(String name) {
      return (Kit)this.kits.get(name.toLowerCase());
   }

   public void deleteKit(String name) {
      String lowerName = name.toLowerCase();
      Kit deletedKit = (Kit)this.kits.remove(lowerName);
      if (deletedKit != null) {
         if (deletedKit.isFirstJoin()) {
            for(Kit kit : this.kits.values()) {
               kit.setFirstJoin(false);
            }

            AegisCore.get().getLogger().info("Removed first join status from deleted kit: " + name);
         }

         for(Map<String, Long> playerCooldowns : this.cooldowns.values()) {
            playerCooldowns.remove(lowerName);
         }

         for(Set<String> playerClaimed : this.claimedOneTimeKits.values()) {
            playerClaimed.remove(lowerName);
         }

         this.saveKits();
         AegisCore.get().getLogger().info("Deleted kit: " + name);
      }

   }

   public List<Kit> getKits() {
      return new ArrayList(this.kits.values());
   }

   public Kit getFirstJoinKit() {
      for(Kit kit : this.kits.values()) {
         if (kit.isFirstJoin()) {
            return kit;
         }
      }

      return null;
   }

   public void setCooldown(Player player, String kitName) {
      UUID uuid = player.getUniqueId();
      Kit kit = this.getKit(kitName);
      if (kit != null && kit.getCooldown() > 0) {
         Map<String, Long> playerCooldowns = (Map)this.cooldowns.computeIfAbsent(uuid, (k) -> new HashMap());
         long cooldownTime = System.currentTimeMillis() + (long)kit.getCooldown() * 1000L;
         playerCooldowns.put(kitName.toLowerCase(), cooldownTime);
         this.saveKits();
      }

   }

   public long getRemainingCooldown(Player player, String kitName) {
      UUID uuid = player.getUniqueId();
      Map<String, Long> playerCooldowns = (Map)this.cooldowns.get(uuid);
      if (playerCooldowns != null && playerCooldowns.containsKey(kitName.toLowerCase())) {
         long cooldownEnd = (Long)playerCooldowns.get(kitName.toLowerCase());
         long remaining = cooldownEnd - System.currentTimeMillis();
         return Math.max(0L, remaining);
      } else {
         return 0L;
      }
   }

   public boolean isOnCooldown(Player player, String kitName) {
      return this.getRemainingCooldown(player, kitName) > 0L;
   }

   public void markKitClaimed(Player player, String kitName) {
      Kit kit = this.getKit(kitName);
      if (kit != null && kit.isOneTimeUse()) {
         UUID uuid = player.getUniqueId();
         Set<String> claimed = (Set)this.claimedOneTimeKits.computeIfAbsent(uuid, (k) -> new HashSet());
         claimed.add(kitName.toLowerCase());
         this.saveKits();
      }

   }

   public boolean hasClaimedKit(Player player, String kitName) {
      UUID uuid = player.getUniqueId();
      Set<String> claimed = (Set)this.claimedOneTimeKits.get(uuid);
      return claimed != null && claimed.contains(kitName.toLowerCase());
   }

   public boolean canClaimKit(Player player, String kitName) {
      Kit kit = this.getKit(kitName);
      if (kit == null) {
         return false;
      } else if (kit.requiresPermission() && !player.hasPermission(kit.getPermission())) {
         return false;
      } else if (kit.isOneTimeUse() && this.hasClaimedKit(player, kitName)) {
         return false;
      } else {
         return !this.isOnCooldown(player, kitName);
      }
   }

   public void applyKitToPlayer(Player player, Kit kit) {
      if (kit == null) {
         player.sendMessage("§cError: Kit not found!");
      } else {
         PlayerInventory inv = player.getInventory();
         Map<Integer, ItemStack> items = kit.getItems();

         for(int slot = 0; slot < 36; ++slot) {
            if (items.containsKey(slot)) {
               inv.setItem(slot, ((ItemStack)items.get(slot)).clone());
            }
         }

         if (items.containsKey(100)) {
            inv.setHelmet(((ItemStack)items.get(100)).clone());
         }

         if (items.containsKey(101)) {
            inv.setChestplate(((ItemStack)items.get(101)).clone());
         }

         if (items.containsKey(102)) {
            inv.setLeggings(((ItemStack)items.get(102)).clone());
         }

         if (items.containsKey(103)) {
            inv.setBoots(((ItemStack)items.get(103)).clone());
         }

         if (items.containsKey(106)) {
            inv.setItemInOffHand(((ItemStack)items.get(106)).clone());
         }

         player.updateInventory();
         this.setCooldown(player, kit.getName());
         this.markKitClaimed(player, kit.getName());
         player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.0F);
         player.sendMessage("§aYou have claimed the §e" + kit.getName() + " §akit!");
         Logger var10000 = AegisCore.get().getLogger();
         String var10001 = kit.getName();
         var10000.info("Applied kit '" + var10001 + "' to player '" + player.getName() + "'");
      }
   }

   public void clearPlayerData(UUID playerId) {
      this.cooldowns.remove(playerId);
      this.claimedOneTimeKits.remove(playerId);
      this.saveKits();
   }

   public void clearAllPlayerData() {
      this.cooldowns.clear();
      this.claimedOneTimeKits.clear();
      this.saveKits();
      AegisCore.get().getLogger().info("Cleared all kit cooldowns and claim data");
   }

   private String formatTime(int seconds) {
      if (seconds < 60) {
         return seconds + "s";
      } else if (seconds < 3600) {
         return seconds / 60 + "m";
      } else {
         return seconds < 86400 ? seconds / 3600 + "h" : seconds / 86400 + "d";
      }
   }
}
