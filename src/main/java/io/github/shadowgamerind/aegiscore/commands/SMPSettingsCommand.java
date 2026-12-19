package io.github.shadowgamerind.aegiscore.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import io.github.shadowgamerind.aegiscore.AegisCore;
import io.github.shadowgamerind.aegiscore.enchantlimits.EnchantLimitManager;
import io.github.shadowgamerind.aegiscore.itemlimits.ItemLimitManager;
import io.github.shadowgamerind.aegiscore.kits.Kit;
import io.github.shadowgamerind.aegiscore.kits.KitManager;
import io.github.shadowgamerind.aegiscore.listeners.EnchantedAppleCooldownListener;
import io.github.shadowgamerind.aegiscore.listeners.HealthDisplayListener;
import io.github.shadowgamerind.aegiscore.listeners.MaceControlListener;
import io.github.shadowgamerind.aegiscore.listeners.MinimapDisableListener;
import io.github.shadowgamerind.aegiscore.listeners.ShieldCooldownListener;
import io.github.shadowgamerind.aegiscore.listeners.TridentCooldownListener;
import io.github.shadowgamerind.aegiscore.listeners.WindChargeCooldownListener;
import io.github.shadowgamerind.aegiscore.maces.MaceManager;
import io.github.shadowgamerind.aegiscore.rituals.RitualManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Difficulty;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;

public class SMPSettingsCommand implements CommandExecutor, Listener {
   private static final String TITLE = "§8SMP Settings";
   private static final String ENCHANT_LIMITS_TITLE = "§8Enchantment Limits";
   private static final String ITEM_LIMITS_TITLE = "§8Item Limits";
   private static final String RITUAL_CRAFTS_TITLE = "§8Ritual Crafts";
   private static final String COOLDOWN_SETTING_TITLE = "§8Set Cooldown Duration";
   private static final String KITS_MANAGER_TITLE = "§8Kit Manager";
   private static final String PEARL_COOLDOWN_TITLE = "§8Pearl Cooldown";
   private static final String MACE_COOLDOWN_TITLE = "§8Mace Cooldown";
   private static final String MACE_LIMIT_TITLE = "§8Mace Limiter";
   private final Map<UUID, String> editingCooldown = new HashMap();
   private final Map<UUID, String> awaitingCustomTime = new HashMap();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (sender instanceof Player player) {
         if (player.isOp()) {
            this.open(player);
            return true;
         }
      }

      sender.sendMessage("§cYou must be an operator to use this command.");
      return true;
   }

   private void open(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8SMP Settings");

      for(int i = 0; i < 54; ++i) {
         int row = i / 9;
         int col = i % 9;
         if ((row == 0 || row == 5 || col == 0 || col == 8) && (row != 0 || col != 0) && (row != 0 || col != 8) && (row != 5 || col != 0) && (row != 5 || col != 8)) {
            gui.setItem(i, this.createGlassPane());
         }
      }

      gui.setItem(0, this.createEnchantLimitsButton());
      gui.setItem(8, this.createItemLimitsButton());
      gui.setItem(10, this.getMaceControlItem());
      gui.setItem(11, this.getMaceLimiterItem());
      gui.setItem(12, this.toggle("PvP", "pvp-enabled", Material.DIAMOND_SWORD));
      gui.setItem(13, this.togglePotion("Debuff Ban", "debuff-ban", Material.SPLASH_POTION, Color.fromRGB(78, 147, 49)));
      gui.setItem(14, this.toggle("Tier II Potion Ban", "level-2-potions-disabled", Material.BREWING_STAND));
      gui.setItem(15, this.toggle("Tipped Arrow Ban", "tipped-arrow-ban", Material.ARROW));
      gui.setItem(16, this.getEnderPearlControlItem());
      gui.setItem(19, this.toggle("Spectator on Death", "spectator-on-death", Material.ENDER_EYE));
      gui.setItem(20, this.toggle("Health Display", "health-display", Material.RED_DYE));
      gui.setItem(21, this.toggle("One Player Sleep", "one-player-sleep", Material.WHITE_BED));
      gui.setItem(22, this.toggle("Bed Bombing Ban", "bed-bombing-disabled", Material.RED_BED));
      gui.setItem(23, this.toggle("End Portal Ban", "end-disabled", Material.END_PORTAL_FRAME));
      gui.setItem(24, this.toggle("Nether Portal Ban", "nether-disabled", Material.NETHER_BRICK));
      gui.setItem(25, this.toggle("Warden Heart", "warden-heart", Material.ECHO_SHARD));
      gui.setItem(28, this.togglePotion("Invisible Deaths", "invisible-deaths", Material.POTION, Color.fromRGB(220, 230, 255)));
      gui.setItem(29, this.toggle("Netherite Armour Ban", "netherite-armor-disabled", Material.NETHERITE_CHESTPLATE));
      gui.setItem(30, this.toggle("Netherite Tools Ban", "netherite-tools-disabled", Material.NETHERITE_SWORD));
      gui.setItem(31, this.toggle("CPVP Ban", "cpvp-ban", Material.END_CRYSTAL));
      gui.setItem(32, this.toggle("String Duper Revival", "string-duper-revival", Material.STRING));
      gui.setItem(33, this.getDifficultyCycler(player.getWorld()));
      gui.setItem(34, this.getWeatherCycler(player.getWorld()));
      gui.setItem(37, this.toggle("Instant Restock", "instant-restock", Material.EMERALD));
      gui.setItem(38, this.toggle("Minimap Disabled", "minimap-disabled", Material.MAP));
      gui.setItem(39, this.getEnchantedAppleCooldownItem());
      gui.setItem(40, this.getTridentCooldownItem());
      gui.setItem(41, this.getShieldCooldownItem());
      gui.setItem(42, this.getWindChargeCooldownItem());
      gui.setItem(43, this.toggle("TNT Minecart Ban", "tnt-minecart-ban", Material.TNT_MINECART));
      gui.setItem(45, this.createRitualCraftsButton());
      gui.setItem(53, this.createKitsButton());
      gui.setItem(48, this.createArrowButton("Previous", false));
      gui.setItem(49, this.nav(Material.BARRIER, "§cClose"));
      gui.setItem(50, this.createArrowButton("Next", true));
      player.openInventory(gui);
   }

   private ItemStack createGlassPane() {
      ItemStack pane = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
      ItemMeta meta = pane.getItemMeta();
      meta.setDisplayName(" ");
      pane.setItemMeta(meta);
      return pane;
   }

   private void fillEmpty(Inventory gui) {
      ItemStack pane = this.createGlassPane();

      for(int i = 0; i < gui.getSize(); ++i) {
         if (gui.getItem(i) == null) {
            gui.setItem(i, pane);
         }
      }

   }

   private ItemStack createArrowButton(String direction, boolean isNext) {
      ItemStack arrow = new ItemStack(Material.ARROW);
      ItemMeta meta = arrow.getItemMeta();
      if (isNext) {
         meta.setDisplayName("§aNext Page");
         meta.setLore(Arrays.asList("§7Click to go to next page", "§7Future feature - Page 2"));
      } else {
         meta.setDisplayName("§aPrevious Page");
         meta.setLore(Arrays.asList("§7Click to go to previous page", "§7Future feature - Page 1"));
      }

      arrow.setItemMeta(meta);
      return arrow;
   }

   private ItemStack createEnchantLimitsButton() {
      ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§6§lEnchantment Limits");
      Map<Enchantment, Integer> limits = EnchantLimitManager.get().getAllLimits();
      List<String> lore = new ArrayList();
      lore.add("§7View and manage all enchantment limits");
      lore.add("§7Set maximum levels or ban enchantments");
      lore.add("");
      if (limits.isEmpty()) {
         lore.add("§7No enchantment limits configured");
         lore.add("§7Click to open empty management panel");
      } else {
         lore.add("§7Currently configured (" + limits.size() + "):");
         int count = 0;

         for(Map.Entry<Enchantment, Integer> entry : limits.entrySet()) {
            if (count >= 3) {
               int var10001 = limits.size();
               lore.add("§7... and " + (var10001 - 3) + " more");
               break;
            }

            String enchantName = this.getEnchantName((Enchantment)entry.getKey());
            int limit = (Integer)entry.getValue();
            if (limit == 0) {
               lore.add("§8- §c✗ " + enchantName);
            } else {
               lore.add("§8- §a✓ " + enchantName + " §7(§eLvl " + limit + "§7)");
            }

            ++count;
         }
      }

      lore.add("");
      lore.add("§eClick to open management panel");
      meta.setLore(lore);
      meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createItemLimitsButton() {
      ItemStack item = new ItemStack(Material.NAME_TAG);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§6§lItem Limits");
      Map<Material, Integer> limits = ItemLimitManager.getAllLimits();
      List<String> lore = new ArrayList();
      lore.add("§7Control maximum items per player inventory");
      lore.add("§7Prevent hoarding of specific resources");
      lore.add("");
      if (limits.isEmpty()) {
         lore.add("§7No item limits configured");
         lore.add("§7Click to open empty management panel");
      } else {
         lore.add("§7Currently configured (" + limits.size() + "):");
         int count = 0;

         for(Map.Entry<Material, Integer> entry : limits.entrySet()) {
            if (count >= 3) {
               int var10001 = limits.size();
               lore.add("§7... and " + (var10001 - 3) + " more");
               break;
            }

            String itemName = this.formatMaterialName((Material)entry.getKey());
            int limit = (Integer)entry.getValue();
            lore.add("§8- §a" + itemName + " §7(§eMax: " + limit + "§7)");
            ++count;
         }
      }

      lore.add("");
      lore.add("§eClick to open management panel");
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createRitualCraftsButton() {
      ItemStack item = new ItemStack(Material.BEACON);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§5§lRitual Crafts");
      Map<Material, Integer> ritualCrafts = RitualManager.getAllRitualCrafts();
      List<String> lore = new ArrayList();
      lore.add("§7Manage items that trigger ritual events");
      lore.add("§7When crafted, starts a timed ritual");
      lore.add("");
      if (ritualCrafts.isEmpty()) {
         lore.add("§7No ritual crafts configured");
         lore.add("§7Use §d/ritualcrafts <seconds> §7to add");
      } else {
         lore.add("§7Currently configured (" + ritualCrafts.size() + "):");
         int count = 0;

         for(Map.Entry<Material, Integer> entry : ritualCrafts.entrySet()) {
            if (count >= 3) {
               int var10001 = ritualCrafts.size();
               lore.add("§7... and " + (var10001 - 3) + " more");
               break;
            }

            String itemName = this.formatMaterialName((Material)entry.getKey());
            int duration = (Integer)entry.getValue();
            lore.add("§8- §5" + itemName + " §7(§d" + duration + "s§7)");
            ++count;
         }
      }

      lore.add("");
      lore.add("§eClick to open management panel");
      meta.setLore(lore);
      meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createKitsButton() {
      ItemStack item = new ItemStack(Material.CHEST);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§6§lKit Manager");
      List<Kit> kits = KitManager.get().getKits();
      List<String> lore = new ArrayList();
      lore.add("§7Create and manage player kits");
      lore.add("§7Set first join, cooldowns, and more");
      lore.add("");
      if (kits.isEmpty()) {
         lore.add("§7No kits have been created");
         lore.add("§7Use §e/smpkits create <name> §7to start");
      } else {
         lore.add("§7Currently configured (" + kits.size() + "):");
         int count = 0;

         for(Kit kit : kits) {
            if (count >= 3) {
               int var8 = kits.size();
               lore.add("§7... and " + (var8 - 3) + " more");
               break;
            }

            String var10001 = kit.getName();
            lore.add("§8- §e" + var10001 + (kit.isFirstJoin() ? " §a[First]" : "") + (kit.isOneTimeUse() ? " §c[1x]" : ""));
            ++count;
         }
      }

      lore.add("");
      lore.add("§eClick to open management panel");
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getEnderPearlControlItem() {
      boolean banned = AegisCore.get().getConfig().getBoolean("ender-pearls-disabled");
      boolean cooldownEnabled = AegisCore.get().getConfig().getBoolean("pearl-cooldown");
      int cooldownSeconds = AegisCore.get().getConfig().getInt("pearl-cooldown-seconds", 15);
      String colour;
      if (banned && cooldownEnabled) {
         colour = "§e§l";
      } else if (banned) {
         colour = "§a§l";
      } else if (cooldownEnabled) {
         colour = "§5§l";
      } else {
         colour = "§c§l";
      }

      ItemStack item = new ItemStack(Material.ENDER_PEARL);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(colour + "Ender Pearl Control");
      List<String> lore = new ArrayList();
      lore.add("§7Ban: " + (banned ? "§aENABLED" : "§cDISABLED"));
      String var10001 = cooldownEnabled ? "§aENABLED §7(§e" + cooldownSeconds + "s§7)" : "§cDISABLED";
      lore.add("§7Cooldown: " + var10001);
      lore.add("");
      lore.add("§7Left Click §8| §cToggle ban");
      lore.add("§7Right Click §8| §eManage cooldown");
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private void openMaceCooldownGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 27, "§8Mace Cooldown");
      boolean enabled = AegisCore.get().getConfig().getBoolean("mace-cooldown");
      int currentCooldown = AegisCore.get().getConfig().getInt("mace-cooldown-seconds", 15);
      ItemStack toggleItem = new ItemStack(Material.MACE);
      ItemMeta toggleMeta = toggleItem.getItemMeta();
      toggleMeta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Mace Cooldown");
      toggleMeta.setLore(Arrays.asList("§7Adds a cooldown between mace hits", "§7(Only applies when ban is OFF)", "", "§7Current: " + (enabled ? "§aENABLED" : "§cDISABLED"), "", "§eClick to toggle"));
      toggleItem.setItemMeta(toggleMeta);
      gui.setItem(4, toggleItem);
      int[] durations = new int[]{5, 10, 15, 20, 30, 45, 60};
      int[] slots = new int[]{10, 11, 12, 13, 14, 15, 16};

      for(int i = 0; i < durations.length; ++i) {
         ItemStack durationItem = new ItemStack(Material.CLOCK);
         ItemMeta durationMeta = durationItem.getItemMeta();
         boolean isCurrent = durations[i] == currentCooldown;
         durationMeta.setDisplayName((isCurrent ? "§a▶ " : "§7") + durations[i] + " seconds");
         List<String> lore = new ArrayList();
         lore.add("§7Click to set cooldown to §e" + durations[i] + " seconds");
         if (isCurrent) {
            lore.add("§aCurrently selected");
         }

         durationMeta.setLore(lore);
         durationItem.setItemMeta(durationMeta);
         gui.setItem(slots[i], durationItem);
      }

      ItemStack customButton = new ItemStack(Material.WRITABLE_BOOK);
      ItemMeta customMeta = customButton.getItemMeta();
      customMeta.setDisplayName("§eCustom Time...");
      customMeta.setLore(Arrays.asList("§7Type a custom duration in chat", "§7e.g. §f30§7, §f5m§7, §f2h§7, §f1d", "", "§eClick to enter custom time"));
      customButton.setItemMeta(customMeta);
      gui.setItem(18, customButton);
      ItemStack backButton = new ItemStack(Material.ARROW);
      ItemMeta backMeta = backButton.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(List.of("§7Return to SMP Settings"));
      backButton.setItemMeta(backMeta);
      gui.setItem(22, backButton);
      this.editingCooldown.put(player.getUniqueId(), "Mace Cooldown");
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private void handleMaceCooldownGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               this.editingCooldown.remove(p.getUniqueId());
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (name.equals("Mace Cooldown")) {
               boolean newVal = !AegisCore.get().getConfig().getBoolean("mace-cooldown");
               AegisCore.get().getConfig().set("mace-cooldown", newVal);
               AegisCore.get().saveConfig();
               if (!newVal) {
                  MaceControlListener.clearAllCooldowns();
               }

               this.playToggleSound(p, newVal);
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openMaceCooldownGUI(p));
            } else if (name.equals("Custom Time...")) {
               this.awaitingCustomTime.put(p.getUniqueId(), "Mace Cooldown");
               p.closeInventory();
               p.sendMessage("§eType a custom mace cooldown in chat (e.g. §f30§e, §f5m§e, §f2h§e, §f1d§e):");
            } else if (item.getType() == Material.CLOCK) {
               String cleanName = ChatColor.stripColor(item.getItemMeta().getDisplayName()).replace("▶ ", "").replace(" seconds", "");

               try {
                  int duration = Integer.parseInt(cleanName);
                  AegisCore.get().getConfig().set("mace-cooldown-seconds", duration);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aMace cooldown set to §e" + duration + " seconds");
                  this.playToggleSound(p, true);
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openMaceCooldownGUI(p));
               } catch (NumberFormatException var8) {
                  p.sendMessage("§cInvalid duration");
               }
            }
         }
      }

   }

   private void openPearlCooldownGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 27, "§8Pearl Cooldown");
      boolean enabled = AegisCore.get().getConfig().getBoolean("pearl-cooldown");
      int currentCooldown = AegisCore.get().getConfig().getInt("pearl-cooldown-seconds", 15);
      ItemStack toggleItem = new ItemStack(Material.ENDER_PEARL);
      ItemMeta toggleMeta = toggleItem.getItemMeta();
      toggleMeta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Pearl Cooldown");
      toggleMeta.setLore(Arrays.asList("§7Adds a cooldown between pearl throws", "§7(Only applies when ban is OFF)", "", "§7Current: " + (enabled ? "§aENABLED" : "§cDISABLED"), "", "§eClick to toggle"));
      toggleItem.setItemMeta(toggleMeta);
      gui.setItem(4, toggleItem);
      int[] durations = new int[]{5, 10, 15, 20, 30, 45, 60};
      int[] slots = new int[]{10, 11, 12, 13, 14, 15, 16};

      for(int i = 0; i < durations.length; ++i) {
         ItemStack durationItem = new ItemStack(Material.CLOCK);
         ItemMeta durationMeta = durationItem.getItemMeta();
         boolean isCurrent = durations[i] == currentCooldown;
         durationMeta.setDisplayName((isCurrent ? "§a▶ " : "§7") + durations[i] + " seconds");
         List<String> lore = new ArrayList();
         lore.add("§7Click to set cooldown to §e" + durations[i] + " seconds");
         if (isCurrent) {
            lore.add("§aCurrently selected");
         }

         durationMeta.setLore(lore);
         durationItem.setItemMeta(durationMeta);
         gui.setItem(slots[i], durationItem);
      }

      ItemStack customButton = new ItemStack(Material.WRITABLE_BOOK);
      ItemMeta customMeta = customButton.getItemMeta();
      customMeta.setDisplayName("§eCustom Time...");
      customMeta.setLore(Arrays.asList("§7Type a custom duration in chat", "§7e.g. §f30§7, §f5m§7, §f2h§7, §f1d", "", "§eClick to enter custom time"));
      customButton.setItemMeta(customMeta);
      gui.setItem(18, customButton);
      ItemStack backButton = new ItemStack(Material.ARROW);
      ItemMeta backMeta = backButton.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(List.of("§7Return to SMP Settings"));
      backButton.setItemMeta(backMeta);
      gui.setItem(22, backButton);
      this.editingCooldown.put(player.getUniqueId(), "Pearl Cooldown");
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private void handlePearlCooldownGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               this.editingCooldown.remove(p.getUniqueId());
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (name.equals("Pearl Cooldown")) {
               boolean newVal = !AegisCore.get().getConfig().getBoolean("pearl-cooldown");
               AegisCore.get().getConfig().set("pearl-cooldown", newVal);
               AegisCore.get().saveConfig();
               this.playToggleSound(p, newVal);
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openPearlCooldownGUI(p));
            } else if (name.equals("Custom Time...")) {
               this.awaitingCustomTime.put(p.getUniqueId(), "Pearl Cooldown");
               p.closeInventory();
               p.sendMessage("§eType a custom pearl cooldown in chat (e.g. §f30§e, §f5m§e, §f2h§e, §f1d§e):");
            } else if (item.getType() == Material.CLOCK) {
               String cleanName = ChatColor.stripColor(item.getItemMeta().getDisplayName()).replace("▶ ", "").replace(" seconds", "");

               try {
                  int duration = Integer.parseInt(cleanName);
                  AegisCore.get().getConfig().set("pearl-cooldown-seconds", duration);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aPearl cooldown set to §e" + duration + " seconds");
                  this.playToggleSound(p, true);
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openPearlCooldownGUI(p));
               } catch (NumberFormatException var8) {
                  p.sendMessage("§cInvalid duration");
               }
            }
         }
      }

   }

   @EventHandler
   public void onPlayerChat(AsyncPlayerChatEvent e) {
      Player p = e.getPlayer();
      if (this.awaitingCustomTime.containsKey(p.getUniqueId())) {
         e.setCancelled(true);
         String cooldownName = (String)this.awaitingCustomTime.remove(p.getUniqueId());
         String input = e.getMessage().trim();
         if (cooldownName.equals("__mace_limit__")) {
            int parsedValue;
            try {
               parsedValue = Integer.parseInt(input);
            } catch (NumberFormatException var7) {
               parsedValue = -1;
            }
            final int parsedLimit = parsedValue;

            if (parsedLimit < 0) {
               p.sendMessage("§cInvalid number. Enter 0 or higher.");
               this.awaitingCustomTime.put(p.getUniqueId(), cooldownName);
            } else {
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> {
                  final int limit = parsedLimit;
                  AegisCore.get().getConfig().set("mace-limit-count", limit);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aMace limit set to §e" + limit);
                  this.openMaceLimiterGUI(p);
               });
            }

            return;
         }

         int seconds = this.parseTimeInput(input);
         if (seconds <= 0) {
            Bukkit.getScheduler().runTask(AegisCore.get(), () -> p.sendMessage("§cInvalid time. Use a number, optionally followed by s/m/h/d."));
            this.awaitingCustomTime.put(p.getUniqueId(), cooldownName);
         } else {
            Bukkit.getScheduler().runTask(AegisCore.get(), () -> {
               if (cooldownName.equals("Pearl Cooldown")) {
                  AegisCore.get().getConfig().set("pearl-cooldown-seconds", seconds);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aPearl cooldown set to §e" + seconds + " seconds");
                  this.openPearlCooldownGUI(p);
               } else if (cooldownName.equals("Mace Cooldown")) {
                  AegisCore.get().getConfig().set("mace-cooldown-seconds", seconds);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aMace cooldown set to §e" + seconds + " seconds");
                  this.openMaceCooldownGUI(p);
               } else if (cooldownName.equals("__mace_limit__")) {
                  AegisCore.get().getConfig().set("mace-limit-count", seconds);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aMace limit set to §e" + seconds);
                  this.openMaceLimiterGUI(p);
               } else {
                  String configKey = this.getCooldownConfigKey(cooldownName);
                  if (!configKey.isEmpty()) {
                     AegisCore.get().getConfig().set(configKey, seconds);
                     AegisCore.get().saveConfig();
                     p.sendMessage("§a" + cooldownName + " set to §e" + seconds + " seconds");
                     this.editingCooldown.put(p.getUniqueId(), cooldownName);
                     this.openCooldownSettingGUI(p, cooldownName);
                  }
               }

            });
         }
      }

   }

   private int parseTimeInput(String input) {
      if (input != null && !input.isEmpty()) {
         char last = Character.toLowerCase(input.charAt(input.length() - 1));
         String numStr;
         int multiplier;
         if (last == 'h') {
            numStr = input.substring(0, input.length() - 1);
            multiplier = 3600;
         } else if (last == 'd') {
            numStr = input.substring(0, input.length() - 1);
            multiplier = 86400;
         } else if (last == 'm') {
            numStr = input.substring(0, input.length() - 1);
            multiplier = 60;
         } else if (last == 's') {
            numStr = input.substring(0, input.length() - 1);
            multiplier = 1;
         } else {
            numStr = input;
            multiplier = 1;
         }

         try {
            int val = Integer.parseInt(numStr.trim());
            return val > 0 ? val * multiplier : -1;
         } catch (NumberFormatException var6) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private ItemStack togglePotion(String name, String key, Material mat, Color color) {
      boolean enabled = AegisCore.get().getConfig().getBoolean(key);
      ItemStack item = new ItemStack(mat);
      PotionMeta meta = (PotionMeta)item.getItemMeta();
      meta.setColor(color);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + name);
      meta.setLore(Arrays.asList("§7Current: " + (enabled ? "§aENABLED" : "§cDISABLED"), "", "§eClick to toggle"));
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack toggle(String name, String key, Material mat) {
      boolean enabled = AegisCore.get().getConfig().getBoolean(key);
      ItemStack item = new ItemStack(mat);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + name);
      meta.setLore(Arrays.asList("§7Current: " + (enabled ? "§aENABLED" : "§cDISABLED"), "", "§eClick to toggle"));
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getMaceControlItem() {
      boolean banned = AegisCore.get().getConfig().getBoolean("mace-ban");
      boolean cooldownEnabled = AegisCore.get().getConfig().getBoolean("mace-cooldown");
      int cooldownSeconds = AegisCore.get().getConfig().getInt("mace-cooldown-seconds", 15);
      String colour;
      if (banned && cooldownEnabled) {
         colour = "§e§l";
      } else if (banned) {
         colour = "§a§l";
      } else if (cooldownEnabled) {
         colour = "§5§l";
      } else {
         colour = "§c§l";
      }

      ItemStack item = new ItemStack(Material.MACE);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(colour + "Mace Control");
      List<String> lore = new ArrayList();
      lore.add("§7Ban: " + (banned ? "§aENABLED" : "§cDISABLED"));
      String var10001 = cooldownEnabled ? "§aENABLED §7(§e" + cooldownSeconds + "s§7)" : "§cDISABLED";
      lore.add("§7Cooldown: " + var10001);
      lore.add("");
      lore.add("§7Left Click §8| §cToggle ban");
      lore.add("§7Right Click §8| §eManage cooldown");
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getMaceLimiterItem() {
      boolean enabled = AegisCore.get().getConfig().getBoolean("mace-limit");
      int max = AegisCore.get().getConfig().getInt("mace-limit-count", 5);
      int current = MaceManager.get().countMacesInWorld();
      ItemStack item = new ItemStack(Material.HEAVY_CORE);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Mace Limiter");
      List<String> lore = new ArrayList();
      lore.add("§7Limits how many maces can exist");
      lore.add("§7in the world at once.");
      lore.add("");
      lore.add("§7Status: " + (enabled ? "§aENABLED" : "§cDISABLED"));
      if (enabled) {
         lore.add("§7Maces: §e" + current + " §7/ §e" + max);
      }

      lore.add("");
      lore.add("§eClick to manage");
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private void openMaceLimiterGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 45, "§8Mace Limiter");
      boolean enabled = AegisCore.get().getConfig().getBoolean("mace-limit");
      int max = AegisCore.get().getConfig().getInt("mace-limit-count", 5);
      int current = MaceManager.get().countMacesInWorld();
      ItemStack status = new ItemStack(Material.HEAVY_CORE);
      ItemMeta statusMeta = status.getItemMeta();
      statusMeta.setDisplayName("§6§lMace Limiter");
      statusMeta.setLore(Arrays.asList("§7Status: " + (enabled ? "§aENABLED" : "§cDISABLED"), "§7Maces in world: §e" + current + " §7/ §e" + max, "", "§eLeft Click: Toggle on/off", "§eRight Click: Set max count via chat"));
      status.setItemMeta(statusMeta);
      gui.setItem(4, status);
      int[] counts = new int[]{0, 1, 2, 3, 5, 8, 10};
      int[] countSlots = new int[]{19, 20, 21, 22, 23, 24, 25};

      for(int i = 0; i < counts.length; ++i) {
         ItemStack countItem = new ItemStack(Material.MACE);
         ItemMeta countMeta = countItem.getItemMeta();
         boolean isCurrent = counts[i] == max;
         countMeta.setDisplayName((isCurrent ? "§a▶ " : "§7") + "Max: " + counts[i]);
         countMeta.setLore(Arrays.asList("§7Allow up to §e" + counts[i] + (counts[i] == 0 ? " §7maces (none allowed)" : " §7maces in the world"), isCurrent ? "§aCurrently selected" : "", "§eClick to select"));
         countItem.setItemMeta(countMeta);
         gui.setItem(countSlots[i], countItem);
      }

      Map<UUID, String> owners = MaceManager.get().getOwners();
      int ownerSlot = 28;
      if (owners.isEmpty()) {
         ItemStack customBtn = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
         ItemMeta customMeta = customBtn.getItemMeta();
         customMeta.setDisplayName("§7No mace owners tracked");
         customBtn.setItemMeta(customMeta);
         gui.setItem(ownerSlot, customBtn);
      } else {
         for(Map.Entry<UUID, String> entry : owners.entrySet()) {
            if (ownerSlot > 35) {
               break;
            }

            ItemStack ownerItem = new ItemStack(Material.PLAYER_HEAD);
            ItemMeta ownerMeta = ownerItem.getItemMeta();
            ownerMeta.setDisplayName("§e" + (String)entry.getValue());
            ownerMeta.setLore(List.of("§7Holds a mace", "§8UUID: " + String.valueOf(entry.getKey())));
            ownerItem.setItemMeta(ownerMeta);
            gui.setItem(ownerSlot++, ownerItem);
         }
      }

      ItemStack customBtn = new ItemStack(Material.WRITABLE_BOOK);
      ItemMeta customMeta = customBtn.getItemMeta();
      customMeta.setDisplayName("§eCustom Limit...");
      customMeta.setLore(Arrays.asList("§7Type a custom max in chat", "§eClick to set"));
      customBtn.setItemMeta(customMeta);
      gui.setItem(38, customBtn);
      ItemStack ownerItem = new ItemStack(Material.ARROW);
      ItemMeta ownerMeta = ownerItem.getItemMeta();
      ownerMeta.setDisplayName("§fBack");
      ownerMeta.setLore(List.of("§7Return to SMP Settings"));
      ownerItem.setItemMeta(ownerMeta);
      gui.setItem(40, ownerItem);
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private void handleMaceLimiterGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (name.equals("Mace Limiter")) {
               if (e.getClick() == ClickType.LEFT) {
                  boolean newVal = !AegisCore.get().getConfig().getBoolean("mace-limit");
                  AegisCore.get().getConfig().set("mace-limit", newVal);
                  AegisCore.get().saveConfig();
                  this.playToggleSound(p, newVal);
               } else if (e.getClick() == ClickType.RIGHT) {
                  this.awaitingCustomTime.put(p.getUniqueId(), "__mace_limit__");
                  p.closeInventory();
                  p.sendMessage("§eType the maximum number of maces allowed:");
                  return;
               }

               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openMaceLimiterGUI(p));
            } else if (name.equals("Custom Limit...")) {
               this.awaitingCustomTime.put(p.getUniqueId(), "__mace_limit__");
               p.closeInventory();
               p.sendMessage("§eType the maximum number of maces allowed:");
            } else if (item.getType() == Material.MACE && name.startsWith("Max: ")) {
               String numStr = name.replace("Max: ", "").trim();

               try {
                  int count = Integer.parseInt(numStr);
                  AegisCore.get().getConfig().set("mace-limit-count", count);
                  AegisCore.get().saveConfig();
                  p.sendMessage("§aMace limit set to §e" + count);
                  this.playToggleSound(p, true);
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openMaceLimiterGUI(p));
               } catch (NumberFormatException var8) {
                  p.sendMessage("§cInvalid number");
               }
            }
         }
      }

   }

   private ItemStack getEnchantedAppleCooldownItem() {
      boolean enabled = AegisCore.get().getConfig().getBoolean("enchanted-apple-cooldown");
      int cooldownSeconds = AegisCore.get().getConfig().getInt("enchanted-apple-cooldown-time", 30);
      ItemStack item = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Enchanted Apple Cooldown");
      List<String> lore = new ArrayList();
      lore.add("§7Limits how often players can eat");
      lore.add("§7enchanted golden apples");
      lore.add("");
      lore.add("§7Left Click §8| §aToggle");
      lore.add("§7Right Click §8| §eChange Duration");
      lore.add("");
      if (enabled) {
         lore.add("§a✓ Currently §aENABLED");
         lore.add("§fDuration: §e" + cooldownSeconds + " seconds");
         lore.add("§7Shows vanilla cooldown bar");
         lore.add("§7Prevents consumption during cooldown");
      } else {
         lore.add("§c✗ Currently §cDISABLED");
         lore.add("§7No limit on enchanted apple usage");
      }

      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getTridentCooldownItem() {
      boolean enabled = AegisCore.get().getConfig().getBoolean("trident-cooldown", false);
      int cooldownSeconds = AegisCore.get().getConfig().getInt("trident-cooldown-seconds", 15);
      ItemStack item = new ItemStack(Material.TRIDENT);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Trident Cooldown");
      List<String> lore = new ArrayList();
      lore.add("§7Adds cooldown to Riptide enchantment");
      lore.add("§7Limits rapid trident flying");
      lore.add("");
      lore.add("§7Left Click §8| §aToggle");
      lore.add("§7Right Click §8| §eChange Duration");
      lore.add("");
      if (enabled) {
         lore.add("§a✓ Currently §aENABLED");
         lore.add("§fDuration: §e" + cooldownSeconds + " seconds");
         lore.add("§7Applies when using Riptide");
         lore.add("§7Blocks usage during cooldown");
      } else {
         lore.add("§c✗ Currently §cDISABLED");
         lore.add("§7No limit on Riptide usage");
      }

      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getShieldCooldownItem() {
      boolean enabled = AegisCore.get().getConfig().getBoolean("shield-cooldown", false);
      int cooldownSeconds = AegisCore.get().getConfig().getInt("shield-cooldown-seconds", 5);
      ItemStack item = new ItemStack(Material.SHIELD);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Shield Cooldown");
      List<String> lore = new ArrayList();
      lore.add("§7Changes shield disable time after axe hit");
      lore.add("§7Replaces vanilla 5-second duration");
      lore.add("");
      lore.add("§7Left Click §8| §aToggle");
      lore.add("§7Right Click §8| §eChange Duration");
      lore.add("");
      if (enabled) {
         lore.add("§a✓ Currently §aENABLED");
         lore.add("§fDisable Time: §e" + cooldownSeconds + " seconds");
         lore.add("§7Vanilla: 5s, Custom: " + cooldownSeconds + "s");
         lore.add("§7Applies when shield is axe-stunned");
      } else {
         lore.add("§c✗ Currently §cDISABLED");
         lore.add("§7Vanilla 5-second disable");
      }

      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getWindChargeCooldownItem() {
      boolean enabled = AegisCore.get().getConfig().getBoolean("windcharge-cooldown", false);
      int cooldownSeconds = AegisCore.get().getConfig().getInt("windcharge-cooldown-seconds", 2);
      ItemStack item = new ItemStack(Material.WIND_CHARGE);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a§l" : "§c§l") + "Wind Charge Cooldown");
      List<String> lore = new ArrayList();
      lore.add("§7Adds cooldown to wind charge throws");
      lore.add("§7Limits rapid mobility and knockback");
      lore.add("");
      lore.add("§7Left Click §8| §aToggle");
      lore.add("§7Right Click §8| §eChange Duration");
      lore.add("");
      if (enabled) {
         lore.add("§a✓ Currently §aENABLED");
         lore.add("§fDuration: §e" + cooldownSeconds + " seconds");
         lore.add("§7Applies when throwing wind charge");
         lore.add("§7Blocks usage during cooldown");
      } else {
         lore.add("§c✗ Currently §cDISABLED");
         lore.add("§7No limit on wind charge usage");
      }

      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack nav(Material mat, String name) {
      ItemStack item = new ItemStack(mat);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(name);
      meta.setLore(Arrays.asList("§7Close the SMP Settings menu", "", "§eClick to close"));
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getDifficultyCycler(World world) {
      Difficulty difficulty = world.getDifficulty();
      Material icon = Material.COMPASS;
      String current = this.getDifficultyName(difficulty);
      ItemStack item = new ItemStack(icon);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§6§lDifficulty Cycler");
      String[] var10001 = new String[]{"§7Change world difficulty for all players", "", "§fCurrent Difficulty: §e" + current, null, null, null};
      String var10004 = this.getNextDifficulty(difficulty);
      var10001[3] = "§7Next: §a" + var10004;
      var10001[4] = "";
      var10001[5] = "§eClick to cycle difficulty";
      meta.setLore(Arrays.asList(var10001));
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack getWeatherCycler(World world) {
      Material icon = Material.SNOWBALL;
      boolean hasStorm = world.hasStorm();
      boolean isThundering = world.isThundering();
      String current = this.getWeatherName(hasStorm, isThundering);
      ItemStack item = new ItemStack(icon);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§6§lWeather Cycler");
      String[] var10001 = new String[]{"§7Control world weather conditions", "", "§fCurrent Weather: §e" + current, null, null, null, null, null};
      String var10004 = this.getNextWeather(hasStorm, isThundering);
      var10001[3] = "§7Next: §a" + var10004;
      var10001[4] = "";
      var10001[5] = "§7Cycles: §fClear §8→ §9Rain §8→ §5Storm §8→ §fClear";
      var10001[6] = "";
      var10001[7] = "§eClick to cycle weather";
      meta.setLore(Arrays.asList(var10001));
      item.setItemMeta(meta);
      return item;
   }

   private String getDifficultyName(Difficulty difficulty) {
      String var10000;
      switch (difficulty) {
         case PEACEFUL -> var10000 = "§aPeaceful";
         case EASY -> var10000 = "§eEasy";
         case NORMAL -> var10000 = "§6Normal";
         case HARD -> var10000 = "§cHard";
         default -> var10000 = "Unknown";
      }

      return var10000;
   }

   private String getNextDifficulty(Difficulty current) {
      String var10000;
      switch (current) {
         case PEACEFUL -> var10000 = "§eEasy";
         case EASY -> var10000 = "§6Normal";
         case NORMAL -> var10000 = "§cHard";
         case HARD -> var10000 = "§aPeaceful";
         default -> var10000 = "§6Normal";
      }

      return var10000;
   }

   private String getWeatherName(boolean hasStorm, boolean isThundering) {
      if (!hasStorm) {
         return "§fClear";
      } else {
         return isThundering ? "§5Thunderstorm" : "§9Rain";
      }
   }

   private String getNextWeather(boolean hasStorm, boolean isThundering) {
      if (!hasStorm) {
         return "§9Rain";
      } else {
         return hasStorm && !isThundering ? "§5Thunderstorm" : "§fClear";
      }
   }

   private String getEnchantName(Enchantment enchant) {
      String key = enchant.getKey().getKey();
      String[] parts = key.split("_");
      StringBuilder name = new StringBuilder();

      for(String part : parts) {
         if (!part.isEmpty()) {
            name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase()).append(" ");
         }
      }

      return name.toString().trim();
   }

   private String formatMaterialName(Material material) {
      String name = material.name().toLowerCase().replace("_", " ");
      String[] words = name.split(" ");
      StringBuilder result = new StringBuilder();

      for(String word : words) {
         if (!word.isEmpty()) {
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
         }
      }

      return result.toString().trim();
   }

   @EventHandler
   public void onClick(InventoryClickEvent e) {
      String title = ChatColor.stripColor(e.getView().getTitle());
      if (title.equals(ChatColor.stripColor("§8SMP Settings"))) {
         this.handleMainGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Enchantment Limits"))) {
         this.handleEnchantLimitsGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Item Limits"))) {
         this.handleItemLimitsGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Ritual Crafts"))) {
         this.handleRitualCraftsGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Set Cooldown Duration"))) {
         this.handleCooldownSettingClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Kit Manager"))) {
         this.handleKitsManagerGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Pearl Cooldown"))) {
         this.handlePearlCooldownGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Mace Cooldown"))) {
         this.handleMaceCooldownGUIClick(e);
      } else if (title.equals(ChatColor.stripColor("§8Mace Limiter"))) {
         this.handleMaceLimiterGUIClick(e);
      }

   }

   private void handleMainGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Close")) {
               p.closeInventory();
            } else if (!name.equals("Next Page") && !name.equals("Previous Page")) {
               if (name.equals("Enchantment Limits")) {
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openEnchantLimitsGUI(p));
                  this.playToggleSound(p, true);
               } else if (name.equals("Item Limits")) {
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openItemLimitsGUI(p));
                  this.playToggleSound(p, true);
               } else if (name.equals("Ritual Crafts")) {
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openRitualCraftsGUI(p));
                  this.playToggleSound(p, true);
               } else if (name.equals("Kit Manager")) {
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openKitsManagerGUI(p));
                  this.playToggleSound(p, true);
               } else if (name.equals("Difficulty Cycler")) {
                  AegisCore.get().cycleDifficultyClick();
                  this.playToggleSound(p, true);
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
               } else if (name.equals("Weather Cycler")) {
                  AegisCore.get().cycleWeatherClick();
                  this.playToggleSound(p, true);
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
               } else if (name.equals("Mace Control")) {
                  if (e.getClick() == ClickType.LEFT) {
                     boolean enabled = this.toggleConfig("Mace Control");
                     this.playToggleSound(p, enabled);
                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
                  } else if (e.getClick() == ClickType.RIGHT) {
                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openMaceCooldownGUI(p));
                     this.playToggleSound(p, true);
                  }

               } else if (name.equals("Mace Limiter")) {
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openMaceLimiterGUI(p));
                  this.playToggleSound(p, true);
               } else if (name.equals("Ender Pearl Control")) {
                  if (e.getClick() == ClickType.LEFT) {
                     boolean enabled = this.toggleConfig("Ender Pearl Control");
                     this.playToggleSound(p, enabled);
                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
                  } else if (e.getClick() == ClickType.RIGHT) {
                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openPearlCooldownGUI(p));
                     this.playToggleSound(p, true);
                  }

               } else if (name.contains("Cooldown")) {
                  if (e.getClick() == ClickType.LEFT) {
                     boolean enabled = this.toggleConfig(name);
                     this.playToggleSound(p, enabled);
                     if (name.equals("Enchanted Apple Cooldown") && !enabled) {
                        EnchantedAppleCooldownListener.clearAllCooldowns();
                     }

                     if (name.equals("Trident Cooldown") && !enabled) {
                        TridentCooldownListener.clearAllCooldowns();
                     }

                     if (name.equals("Shield Cooldown") && !enabled) {
                        ShieldCooldownListener.clearAllCooldowns();
                     }

                     if (name.equals("Wind Charge Cooldown") && !enabled) {
                        WindChargeCooldownListener.clearAllCooldowns();
                     }

                     if (name.equals("Mace Cooldown") && !enabled) {
                        MaceControlListener.clearAllCooldowns();
                     }

                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
                  } else if (e.getClick() == ClickType.RIGHT) {
                     this.editingCooldown.put(p.getUniqueId(), name);
                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openCooldownSettingGUI(p, name));
                     this.playToggleSound(p, true);
                  }
               } else if (e.isLeftClick()) {
                  boolean enabled = this.toggleConfig(name);
                  this.playToggleSound(p, enabled);
                  if (name.equals("End Portal Ban")) {
                     p.sendMessage(enabled ? "§cEND access closed." : "§aEND access opened.");
                  } else if (name.equals("Nether Portal Ban")) {
                     p.sendMessage(enabled ? "§cNETHER access closed." : "§aNETHER access opened.");
                  }

                  if (name.equals("Minimap Disabled")) {
                     MinimapDisableListener.setEnabled(enabled);
                  }

                  HealthDisplayListener.updateHealthDisplay();
                  Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
               }
            } else {
               p.sendMessage("§eFuture feature: Multiple pages coming soon!");
               this.playToggleSound(p, true);
            }
         }
      }
   }

   private void openKitsManagerGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Kit Manager");
      List<Kit> kits = KitManager.get().getKits();
      int slot = 0;

      for(Kit kit : kits) {
         if (slot >= 45) {
            break;
         }

         ItemStack kitIcon = new ItemStack(Material.CHEST);
         ItemMeta meta = kitIcon.getItemMeta();
         String var10001 = kit.getName();
         meta.setDisplayName("§e" + var10001);
         List<String> lore = new ArrayList();
         lore.add("§7Click to edit this kit");
         lore.add("");
         lore.add(kit.isFirstJoin() ? "§a✓ First Join Kit" : "§7First Join: §c✗");
         lore.add(kit.isOneTimeUse() ? "§a✓ One Time Use" : "§7One Time: §c✗");
         if (kit.getCooldown() > 0) {
            var10001 = this.formatTime(kit.getCooldown());
            lore.add("§7Cooldown: §e" + var10001);
         } else {
            lore.add("§7Cooldown: §eNone");
         }

         lore.add("§7Items: §e" + kit.getItems().size());
         lore.add("");
         lore.add("§eClick to edit");
         meta.setLore(lore);
         kitIcon.setItemMeta(meta);
         gui.setItem(slot, kitIcon);
         ++slot;
      }

      ItemStack createButton = new ItemStack(Material.EMERALD);
      ItemMeta createMeta = createButton.getItemMeta();
      createMeta.setDisplayName("§aCreate New Kit");
      createMeta.setLore(Arrays.asList("§7Create a new kit from scratch", "", "§eClick to create"));
      createButton.setItemMeta(createMeta);
      gui.setItem(49, createButton);
      ItemStack kitIcon = new ItemStack(Material.ARROW);
      ItemMeta meta = kitIcon.getItemMeta();
      meta.setDisplayName("§fBack");
      meta.setLore(Arrays.asList("§7Return to SMP Settings"));
      kitIcon.setItemMeta(meta);
      gui.setItem(45, kitIcon);
      player.openInventory(gui);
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

   private void handleKitsManagerGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (name.equals("Create New Kit")) {
               p.closeInventory();
               p.sendMessage("§eUse §f/smpkits create <name> §eto create a new kit");
            } else if (item.getType() == Material.CHEST) {
               String displayName = item.getItemMeta().getDisplayName();
               String kitName = ChatColor.stripColor(displayName.replace("§e", ""));
               p.closeInventory();
               p.performCommand("kit edit " + kitName);
            }
         }
      }

   }

   private void openCooldownSettingGUI(Player player, String cooldownName) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 27, "§8Set Cooldown Duration");
      String configKey = this.getCooldownConfigKey(cooldownName);
      int currentCooldown = AegisCore.get().getConfig().getInt(configKey, this.getDefaultCooldown(cooldownName));
      ItemStack info = new ItemStack(Material.PAPER);
      ItemMeta infoMeta = info.getItemMeta();
      infoMeta.setDisplayName("§6" + cooldownName);
      List<String> infoLore = new ArrayList();
      infoLore.add("§7Current duration: §e" + currentCooldown + " seconds");
      infoLore.add("");
      if (cooldownName.contains("Shield")) {
         infoLore.add("§7Changes axe stun duration for shields");
         infoLore.add("§7Vanilla default: 5 seconds");
         infoLore.add("§7Set to 5 for vanilla behavior");
      } else if (cooldownName.contains("Wind Charge")) {
         infoLore.add("§7Very short cooldowns for mobility");
         infoLore.add("§7Recommended: 1-5 seconds");
      } else if (cooldownName.contains("Mace")) {
         infoLore.add("§7Medium cooldowns for weapon balance");
         infoLore.add("§7Recommended: 5-30 seconds");
      } else if (cooldownName.contains("Trident")) {
         infoLore.add("§7Medium cooldowns for mobility");
         infoLore.add("§7Recommended: 10-30 seconds");
      } else if (cooldownName.contains("Enchanted Apple")) {
         infoLore.add("§7Long cooldowns for powerful items");
         infoLore.add("§7Recommended: 30-120 seconds");
      }

      infoLore.add("");
      infoLore.add("§7Click a button to set duration");
      infoMeta.setLore(infoLore);
      info.setItemMeta(infoMeta);
      gui.setItem(4, info);
      int[] slots = new int[]{10, 11, 12, 13, 14, 15, 16};
      int[] durations;
      if (cooldownName.contains("Shield")) {
         durations = new int[]{1, 2, 3, 4, 5, 8, 10};
      } else if (cooldownName.contains("Wind Charge")) {
         durations = new int[]{1, 2, 3, 4, 5, 7, 10};
      } else {
         durations = new int[]{5, 10, 15, 20, 30, 45, 60};
      }

      for(int i = 0; i < durations.length; ++i) {
         ItemStack durationItem = new ItemStack(Material.CLOCK);
         ItemMeta durationMeta = durationItem.getItemMeta();
         boolean isCurrent = durations[i] == currentCooldown;
         durationMeta.setDisplayName((isCurrent ? "§a▶ " : "§7") + durations[i] + " seconds");
         List<String> lore = new ArrayList();
         lore.add("§7Click to set cooldown to");
         lore.add("§e" + durations[i] + " seconds");
         if (cooldownName.contains("Shield")) {
            lore.add("§7Total disable time (replaces 5s vanilla)");
         }

         if (isCurrent) {
            lore.add("§aCurrently selected");
         }

         durationMeta.setLore(lore);
         durationItem.setItemMeta(durationMeta);
         gui.setItem(slots[i], durationItem);
      }

      ItemStack customButton = new ItemStack(Material.WRITABLE_BOOK);
      ItemMeta customMeta = customButton.getItemMeta();
      customMeta.setDisplayName("§eCustom Time...");
      customMeta.setLore(Arrays.asList("§7Type a custom duration in chat", "§7e.g. §f30§7, §f5m§7, §f2h§7, §f1d", "", "§eClick to enter custom time"));
      customButton.setItemMeta(customMeta);
      gui.setItem(18, customButton);
      ItemStack backButton = new ItemStack(Material.ARROW);
      ItemMeta backMeta = backButton.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(List.of("§7Return to SMP Settings"));
      backButton.setItemMeta(backMeta);
      gui.setItem(22, backButton);
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private void handleCooldownSettingClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               this.editingCooldown.remove(p.getUniqueId());
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (name.equals("Custom Time...")) {
               String displayName = (String)this.editingCooldown.get(p.getUniqueId());
               if (displayName != null) {
                  this.awaitingCustomTime.put(p.getUniqueId(), displayName);
                  p.closeInventory();
                  p.sendMessage("§eType a custom duration in chat (e.g. §f30§e, §f5m§e, §f2h§e, §f1d§e):");
               }
            } else if (item.getType() == Material.CLOCK) {
               String displayName = item.getItemMeta().getDisplayName();
               String cleanName = ChatColor.stripColor(displayName).replace("▶ ", "").replace(" seconds", "");

               try {
                  int duration = Integer.parseInt(cleanName);
                  String cooldownName = (String)this.editingCooldown.get(p.getUniqueId());
                  if (cooldownName != null) {
                     String configKey = this.getCooldownConfigKey(cooldownName);
                     AegisCore.get().getConfig().set(configKey, duration);
                     AegisCore.get().saveConfig();
                     p.sendMessage("§a" + cooldownName + " duration set to §e" + duration + " seconds");
                     if (cooldownName.equals("Trident Cooldown")) {
                        TridentCooldownListener.clearAllCooldowns();
                     } else if (cooldownName.equals("Shield Cooldown")) {
                        ShieldCooldownListener.clearAllCooldowns();
                     } else if (cooldownName.equals("Wind Charge Cooldown")) {
                        WindChargeCooldownListener.clearAllCooldowns();
                     } else if (cooldownName.equals("Enchanted Apple Cooldown")) {
                        EnchantedAppleCooldownListener.clearAllCooldowns();
                     }

                     this.editingCooldown.remove(p.getUniqueId());
                     Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
                  }
               } catch (NumberFormatException var11) {
                  p.sendMessage("§cInvalid duration");
               }
            }
         }
      }

   }

   private String getCooldownConfigKey(String cooldownName) {
      String var10000;
      switch (cooldownName) {
         case "Mace Cooldown" -> var10000 = "mace-cooldown-seconds";
         case "Enchanted Apple Cooldown" -> var10000 = "enchanted-apple-cooldown-time";
         case "Trident Cooldown" -> var10000 = "trident-cooldown-seconds";
         case "Shield Cooldown" -> var10000 = "shield-cooldown-seconds";
         case "Wind Charge Cooldown" -> var10000 = "windcharge-cooldown-seconds";
         case "Pearl Cooldown" -> var10000 = "pearl-cooldown-seconds";
         default -> var10000 = "";
      }

      return var10000;
   }

   private int getDefaultCooldown(String cooldownName) {
      byte var10000;
      switch (cooldownName) {
         case "Mace Cooldown" -> var10000 = 15;
         case "Enchanted Apple Cooldown" -> var10000 = 30;
         case "Trident Cooldown" -> var10000 = 15;
         case "Shield Cooldown" -> var10000 = 5;
         case "Wind Charge Cooldown" -> var10000 = 2;
         case "Pearl Cooldown" -> var10000 = 15;
         default -> var10000 = 10;
      }

      return var10000;
   }

   private void handleEnchantLimitsGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()) {
               ItemMeta meta = item.getItemMeta();
               if (meta.hasLore()) {
                  List<String> lore = meta.getLore();
                  if (lore.size() > 0 && ((String)lore.get(lore.size() - 1)).contains("Click to remove")) {
                     String displayName = meta.getDisplayName();
                     String stripped = ChatColor.stripColor(displayName);
                     String enchantName;
                     if (stripped.contains(" (Banned)")) {
                        enchantName = stripped.replace(" (Banned)", "").trim();
                     } else if (stripped.contains(" (Max: ")) {
                        enchantName = stripped.substring(0, stripped.indexOf(" (Max: ")).trim();
                     } else {
                        enchantName = stripped.trim();
                     }

                     for(Enchantment enchant : Enchantment.values()) {
                        if (this.getEnchantName(enchant).equals(enchantName)) {
                           EnchantLimitManager.get().removeLimit(enchant);
                           p.sendMessage("§aRemoved limit for " + enchantName);
                           Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openEnchantLimitsGUI(p));
                           break;
                        }
                     }
                  }
               }
            }
         }
      }

   }

   private void handleItemLimitsGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (item.hasItemMeta()) {
               ItemMeta meta = item.getItemMeta();
               if (meta.hasLore()) {
                  List<String> lore = meta.getLore();
                  if (lore.size() > 0 && ((String)lore.get(lore.size() - 1)).contains("Click to remove")) {
                     String displayName = meta.getDisplayName();
                     String strippedName = ChatColor.stripColor(displayName);
                     String itemName;
                     if (strippedName.contains(" (Banned)")) {
                        itemName = strippedName.replace(" (Banned)", "");
                     } else if (strippedName.contains(" (Max: ")) {
                        itemName = strippedName.substring(0, strippedName.indexOf(" (Max: "));
                     } else {
                        itemName = strippedName;
                     }

                     itemName = itemName.trim();
                     boolean found = false;

                     for(Material material : Material.values()) {
                        if (this.formatMaterialName(material).equals(itemName)) {
                           ItemLimitManager.removeLimit(material);
                           p.sendMessage("§aRemoved limit for " + itemName);
                           Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openItemLimitsGUI(p));
                           found = true;
                           break;
                        }
                     }

                     if (!found) {
                        p.sendMessage("§cCould not find item: " + itemName);
                     }
                  }
               }
            }
         }
      }

   }

   private void handleRitualCraftsGUIClick(InventoryClickEvent e) {
      e.setCancelled(true);
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player p) {
         ItemStack item = e.getCurrentItem();
         if (item != null && item.hasItemMeta()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Back")) {
               Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.open(p));
            } else if (item.hasItemMeta()) {
               ItemMeta meta = item.getItemMeta();
               if (meta.hasLore()) {
                  List<String> lore = meta.getLore();
                  if (lore.size() > 0 && ((String)lore.get(lore.size() - 1)).contains("Click to remove")) {
                     String displayName = meta.getDisplayName();
                     String strippedName = ChatColor.stripColor(displayName);
                     String itemName;
                     if (strippedName.contains(" (")) {
                        itemName = strippedName.substring(0, strippedName.indexOf(" ("));
                     } else {
                        itemName = strippedName;
                     }

                     itemName = itemName.trim();
                     boolean found = false;

                     for(Material material : Material.values()) {
                        if (this.formatMaterialName(material).equals(itemName)) {
                           if (RitualManager.removeRitualCraft(material)) {
                              p.sendMessage("§aRemoved ritual craft for " + itemName);
                           } else {
                              p.sendMessage("§cFailed to remove ritual craft for " + itemName);
                           }

                           Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.openRitualCraftsGUI(p));
                           found = true;
                           break;
                        }
                     }

                     if (!found) {
                        p.sendMessage("§cCould not find item: " + itemName);
                     }
                  }
               }
            }
         }
      }

   }

   private void openEnchantLimitsGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Enchantment Limits");
      Map<Enchantment, Integer> limits = EnchantLimitManager.get().getAllLimits();
      int slot = 0;

      for(Map.Entry<Enchantment, Integer> entry : limits.entrySet()) {
         if (slot >= 45) {
            break;
         }

         ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
         ItemMeta meta = item.getItemMeta();
         Enchantment enchant = (Enchantment)entry.getKey();
         int limit = (Integer)entry.getValue();
         String enchantName = this.getEnchantName(enchant);
         List<String> lore = new ArrayList();
         if (limit == 0) {
            meta.setDisplayName("§c" + enchantName + " §7(Banned)");
            lore.add("§7Status: §cBanned");
            lore.add("§7This enchantment is completely disabled");
            lore.add("§7Cannot be applied to any items");
         } else {
            meta.setDisplayName("§a" + enchantName + " §7(Max: §e" + limit + "§7)");
            lore.add("§7Status: §aLimited");
            lore.add("§7Maximum level allowed: §e" + limit);
            lore.add("§7Higher levels will be reduced");
            meta.addEnchant(enchant, Math.min(limit, enchant.getMaxLevel()), true);
            meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
         }

         lore.add("");
         lore.add("§eClick to remove limit");
         meta.setLore(lore);
         item.setItemMeta(meta);
         gui.setItem(slot, item);
         ++slot;
      }

      ItemStack backButton = new ItemStack(Material.ARROW);
      ItemMeta backMeta = backButton.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(List.of("§7Return to SMP Settings"));
      backButton.setItemMeta(backMeta);
      gui.setItem(49, backButton);
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private void openItemLimitsGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Item Limits");
      Map<Material, Integer> limits = ItemLimitManager.getAllLimits();
      int slot = 0;

      for(Map.Entry<Material, Integer> entry : limits.entrySet()) {
         if (slot >= 45) {
            break;
         }

         Material material = (Material)entry.getKey();
         int limit = (Integer)entry.getValue();
         ItemStack item = new ItemStack(material);
         ItemMeta meta = item.getItemMeta();
         String itemName = this.formatMaterialName(material);
         meta.setDisplayName("§a" + itemName + " §7(Max: §e" + limit + "§7)");
         List<String> lore = new ArrayList();
         lore.add("§7Maximum per player: §e" + limit + " items");
         lore.add("§7Excess items will be dropped");
         lore.add("§7Applies to all inventories");
         lore.add("");
         lore.add("§eClick to remove limit");
         meta.setLore(lore);
         item.setItemMeta(meta);
         gui.setItem(slot, item);
         ++slot;
      }

      ItemStack backButton = new ItemStack(Material.ARROW);
      ItemMeta backMeta = backButton.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(List.of("§7Return to SMP Settings"));
      backButton.setItemMeta(backMeta);
      gui.setItem(49, backButton);
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private void openRitualCraftsGUI(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Ritual Crafts");
      Map<Material, Integer> ritualCrafts = RitualManager.getAllRitualCrafts();
      int slot = 0;

      for(Map.Entry<Material, Integer> entry : ritualCrafts.entrySet()) {
         if (slot >= 45) {
            break;
         }

         Material material = (Material)entry.getKey();
         int duration = (Integer)entry.getValue();
         ItemStack item = new ItemStack(material);
         ItemMeta meta = item.getItemMeta();
         String itemName = this.formatMaterialName(material);
         meta.setDisplayName("§5" + itemName + " §7(" + duration + " seconds)");
         List<String> lore = new ArrayList();
         lore.add("§7Ritual Duration: §d" + duration + " seconds");
         lore.add("§7When crafted, starts a timed ritual");
         lore.add("§7All players see boss bar and location");
         lore.add("");
         lore.add("§eClick to remove from ritual crafts");
         meta.setLore(lore);
         item.setItemMeta(meta);
         gui.setItem(slot, item);
         ++slot;
      }

      ItemStack backButton = new ItemStack(Material.ARROW);
      ItemMeta backMeta = backButton.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(List.of("§7Return to SMP Settings"));
      backButton.setItemMeta(backMeta);
      gui.setItem(49, backButton);
      this.fillEmpty(gui);
      player.openInventory(gui);
   }

   private boolean toggleConfig(String name) {
      String var10000;
      switch (name) {
         case "Mace Control" -> var10000 = "mace-ban";
         case "Mace Cooldown" -> var10000 = "mace-cooldown";
         case "PvP" -> var10000 = "pvp-enabled";
         case "Debuff Ban" -> var10000 = "debuff-ban";
         case "Tier II Potion Ban" -> var10000 = "level-2-potions-disabled";
         case "Tipped Arrow Ban" -> var10000 = "tipped-arrow-ban";
         case "Ender Pearl Control" -> var10000 = "ender-pearls-disabled";
         case "Pearl Cooldown" -> var10000 = "pearl-cooldown";
         case "TNT Minecart Ban" -> var10000 = "tnt-minecart-ban";
         case "Spectator on Death" -> var10000 = "spectator-on-death";
         case "Health Display" -> var10000 = "health-display";
         case "One Player Sleep" -> var10000 = "one-player-sleep";
         case "Bed Bombing Ban" -> var10000 = "bed-bombing-disabled";
         case "End Portal Ban" -> var10000 = "end-disabled";
         case "Nether Portal Ban" -> var10000 = "nether-disabled";
         case "Warden Heart" -> var10000 = "warden-heart";
         case "Invisible Deaths" -> var10000 = "invisible-deaths";
         case "Netherite Armour Ban" -> var10000 = "netherite-armor-disabled";
         case "Netherite Tools Ban" -> var10000 = "netherite-tools-disabled";
         case "CPVP Ban" -> var10000 = "cpvp-ban";
         case "String Duper Revival" -> var10000 = "string-duper-revival";
         case "Instant Restock" -> var10000 = "instant-restock";
         case "Minimap Disabled" -> var10000 = "minimap-disabled";
         case "Enchanted Apple Cooldown" -> var10000 = "enchanted-apple-cooldown";
         case "Trident Cooldown" -> var10000 = "trident-cooldown";
         case "Shield Cooldown" -> var10000 = "shield-cooldown";
         case "Wind Charge Cooldown" -> var10000 = "windcharge-cooldown";
         default -> var10000 = null;
      }

      if (var10000 == null) {
         return false;
      } else {
         boolean newValue = !AegisCore.get().getConfig().getBoolean(var10000);
         AegisCore.get().getConfig().set(var10000, newValue);
         AegisCore.get().saveConfig();
         return newValue;
      }
   }

   private void playToggleSound(Player p, boolean enabled) {
      p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, enabled ? 1.8F : 0.6F);
   }
}
