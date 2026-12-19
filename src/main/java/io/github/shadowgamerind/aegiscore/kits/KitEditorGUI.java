package io.github.shadowgamerind.aegiscore.kits;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class KitEditorGUI implements Listener {
   private static final String KIT_CREATION_TITLE = "§8Create Kit: ";
   private static final String KIT_EDITOR_TITLE = "§8Edit Kit: ";
   private static final String DELETE_CONFIRM_TITLE = "§cConfirm Delete";
   private static final String COOLDOWN_SELECTOR_TITLE = "§8Set Cooldown";
   private static final Map<UUID, String> playerEditingKit = new HashMap();
   private static final Map<UUID, Boolean> playerCreatingKit = new HashMap();
   private static final Map<UUID, String> awaitingCustomCooldown = new HashMap();

   public static void openKitCreation(Player player, String kitName) {
      playerEditingKit.put(player.getUniqueId(), kitName);
      playerCreatingKit.put(player.getUniqueId(), true);
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Create Kit: " + kitName);
      setupKitGUI(gui, (Kit)null, kitName);
      player.openInventory(gui);
      player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.0F);
   }

   public static void openKitEditor(Player player, String kitName) {
      playerEditingKit.put(player.getUniqueId(), kitName);
      playerCreatingKit.put(player.getUniqueId(), false);
      Kit kit = KitManager.get().getKit(kitName);
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Edit Kit: " + kitName);
      setupKitGUI(gui, kit, kitName);
      player.openInventory(gui);
      player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.0F);
   }

   private static void setupKitGUI(Inventory gui, Kit kit, String kitName) {
      gui.clear();
      if (kit != null) {
         for(Map.Entry<Integer, ItemStack> entry : kit.getItems().entrySet()) {
            int slot = (Integer)entry.getKey();
            ItemStack item = (ItemStack)entry.getValue();
            int guiSlot = mapKitSlotToGUI(slot);
            if (guiSlot >= 0 && guiSlot < 45) {
               gui.setItem(guiSlot, item.clone());
            }
         }
      }

      gui.setItem(45, createButton("Save Kit", Material.EMERALD, Arrays.asList("§7Save the current kit configuration", "", "§eClick to save")));
      boolean isFirstJoin = kit != null && kit.isFirstJoin();
      gui.setItem(46, createToggleButton("First Join", isFirstJoin, Material.GRASS_BLOCK, Arrays.asList("§7Give this kit to players on first join", "", "§7Current: " + (isFirstJoin ? "§aENABLED" : "§cDISABLED"), "", "§eClick to toggle")));
      boolean isOneTime = kit != null && kit.isOneTimeUse();
      gui.setItem(47, createToggleButton("One Time Use", isOneTime, Material.BARRIER, Arrays.asList("§7Players can only claim this kit once", "", "§7Current: " + (isOneTime ? "§aENABLED" : "§cDISABLED"), "", "§eClick to toggle")));
      int cooldown = kit != null ? kit.getCooldown() : 0;
      gui.setItem(48, createCooldownButton(cooldown));
      boolean requiresPermission = kit != null && kit.requiresPermission();
      gui.setItem(49, createToggleButton("Permission Required", requiresPermission, Material.PAPER, Arrays.asList("§7Requires permission to claim this kit", kit != null ? "§7Permission: §e" + kit.getPermission() : "§7Permission: §eaegiscore.kit." + kitName.toLowerCase(), "", "§7Current: " + (requiresPermission ? "§aENABLED" : "§cDISABLED"), "", requiresPermission ? "§7Add to LuckPerms:" : "", requiresPermission ? "§f/lp user <player> permission set " + (kit != null ? kit.getPermission() : "aegiscore.kit." + kitName.toLowerCase()) : "", "", "§eClick to toggle")));
      if (kit != null) {
         gui.setItem(50, createButton("Delete Kit", Material.TNT, Arrays.asList("§cDelete this kit permanently", "", "§eClick to delete")));
      } else {
         gui.setItem(50, createButton("Cancel", Material.RED_WOOL, Arrays.asList("§cCancel kit creation", "", "§eClick to cancel")));
      }

      gui.setItem(53, createButton("Exit", Material.ARROW, Arrays.asList("§7Exit without saving", "", "§eClick to exit")));
      ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
      ItemMeta paneMeta = pane.getItemMeta();
      paneMeta.setDisplayName(" ");
      pane.setItemMeta(paneMeta);

      for(int i = 41; i <= 44; ++i) {
         gui.setItem(i, pane);
      }

      for(int i = 51; i <= 52; ++i) {
         gui.setItem(i, pane);
      }

   }

   private static ItemStack createButton(String name, Material material, List<String> lore) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§e" + name);
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private static ItemStack createToggleButton(String name, boolean enabled, Material material, List<String> lore) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName((enabled ? "§a" : "§c") + name);
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private static ItemStack createCooldownButton(int cooldown) {
      ItemStack item = new ItemStack(Material.CLOCK);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName("§6Cooldown: §e" + formatTime(cooldown));
      List<String> lore = new ArrayList();
      lore.add("§7Set cooldown before players can");
      lore.add("§7claim this kit again");
      lore.add("");
      lore.add("§7Current: §e" + formatTime(cooldown));
      lore.add("§7(0 = no cooldown)");
      lore.add("");
      lore.add("§eClick to change");
      meta.setLore(lore);
      item.setItemMeta(meta);
      return item;
   }

   private static int mapKitSlotToGUI(int kitSlot) {
      if (kitSlot >= 0 && kitSlot < 36) {
         return kitSlot;
      } else {
         switch (kitSlot) {
            case 100:
               return 36;
            case 101:
               return 37;
            case 102:
               return 38;
            case 103:
               return 39;
            case 104:
            case 105:
            default:
               return -1;
            case 106:
               return 40;
         }
      }
   }

   private static int mapGUISlotToKit(int guiSlot) {
      if (guiSlot >= 0 && guiSlot < 36) {
         return guiSlot;
      } else {
         switch (guiSlot) {
            case 36 -> {
               return 100;
            }
            case 37 -> {
               return 101;
            }
            case 38 -> {
               return 102;
            }
            case 39 -> {
               return 103;
            }
            case 40 -> {
               return 106;
            }
            default -> {
               return -1;
            }
         }
      }
   }

   private static String extractKitNameFromTitle(String title) {
      String stripped = ChatColor.stripColor(title);
      if (stripped.startsWith("Create Kit: ")) {
         return stripped.substring("Create Kit: ".length());
      } else {
         return stripped.startsWith("Edit Kit: ") ? stripped.substring("Edit Kit: ".length()) : null;
      }
   }

   @EventHandler
   public void onClick(InventoryClickEvent e) {
      if (e.getWhoClicked() instanceof Player) {
         Player player = (Player)e.getWhoClicked();
         String title = e.getView().getTitle();
         String strippedTitle = ChatColor.stripColor(title);
         if (!strippedTitle.startsWith("Create Kit: ") && !strippedTitle.startsWith("Edit Kit: ")) {
            if (strippedTitle.equals("Confirm Delete")) {
               this.handleDeleteConfirmation(e, player);
            } else if (strippedTitle.equals("Set Cooldown")) {
               this.handleCooldownSelector(e, player);
            }
         } else {
            this.handleKitEditorClick(e, player, title);
         }

      }
   }

   private void handleKitEditorClick(InventoryClickEvent e, Player player, String title) {
      String kitName = extractKitNameFromTitle(title);
      if (kitName == null) {
         player.sendMessage("§cError: Could not determine kit name from GUI!");
         player.closeInventory();
      } else {
         Boolean isCreating = (Boolean)playerCreatingKit.get(player.getUniqueId());
         if (isCreating == null) {
            isCreating = !KitManager.get().kitExists(kitName);
         }

         int slot = e.getRawSlot();
         if (slot < 0 || slot >= 41) {
            if (slot < 54) {
               e.setCancelled(true);
               ItemStack item = e.getCurrentItem();
               if (item != null && item.hasItemMeta()) {
                  String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
                  if (!name.equals("Exit") && !name.equals("Cancel")) {
                     if (name.equals("Save Kit")) {
                        this.saveKitFromGUI(player, e.getInventory(), kitName, isCreating);
                     } else if (name.contains("First Join")) {
                        this.toggleFirstJoin(player, kitName, isCreating);
                     } else if (name.contains("One Time Use")) {
                        this.toggleOneTimeUse(player, kitName, isCreating);
                     } else if (name.contains("Cooldown")) {
                        this.openCooldownSelector(player, kitName);
                     } else if (name.contains("Permission Required")) {
                        this.togglePermissionRequired(player, kitName, isCreating);
                     } else if (name.contains("Delete Kit")) {
                        this.openDeleteConfirmation(player, kitName);
                     }
                  } else {
                     player.closeInventory();
                     this.cleanupPlayerData(player);
                     player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 1.0F, 1.0F);
                  }
               }
            }
         }
      }
   }

   private void saveKitFromGUI(Player player, Inventory gui, String kitName, boolean isCreating) {
      Kit kit;
      if (isCreating) {
         if (KitManager.get().kitExists(kitName)) {
            player.sendMessage("§cA kit with that name already exists!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
         }

         KitManager.get().createKit(kitName);
         kit = KitManager.get().getKit(kitName);
         playerCreatingKit.put(player.getUniqueId(), false);
      } else {
         kit = KitManager.get().getKit(kitName);
      }

      if (kit == null) {
         player.sendMessage("§cError: Could not find or create kit!");
         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         kit.clearItems();

         for(int guiSlot = 0; guiSlot <= 40; ++guiSlot) {
            ItemStack item = gui.getItem(guiSlot);
            if (item != null && item.getType() != Material.GRAY_STAINED_GLASS_PANE && item.getType() != Material.AIR) {
               int kitSlot = mapGUISlotToKit(guiSlot);
               if (kitSlot != -1) {
                  kit.setItem(kitSlot, item.clone());
               }
            }
         }

         KitManager.get().saveKits();
         this.cleanupPlayerData(player);
         player.closeInventory();
         Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> {
            player.sendMessage("§aKit '" + kitName + "' saved successfully!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
         }, 1L);
      }
   }

   private void toggleFirstJoin(Player player, String kitName, boolean isCreating) {
      if (isCreating) {
         player.sendMessage("§cYou must save the kit first before setting First Join!");
         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         Kit kit = KitManager.get().getKit(kitName);
         if (kit == null) {
            player.sendMessage("§cError: Kit not found!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         } else {
            if (!kit.isFirstJoin()) {
               for(Kit otherKit : KitManager.get().getKits()) {
                  if (!otherKit.getName().equals(kitName)) {
                     otherKit.setFirstJoin(false);
                  }
               }
            }

            kit.setFirstJoin(!kit.isFirstJoin());
            KitManager.get().saveKits();
            String var10001 = kit.isFirstJoin() ? "§aENABLED" : "§cDISABLED";
            player.sendMessage("§aFirst Join set to: " + var10001);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, kit.isFirstJoin() ? 1.5F : 0.8F);
            Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> openKitEditor(player, kitName), 1L);
         }
      }
   }

   private void toggleOneTimeUse(Player player, String kitName, boolean isCreating) {
      if (isCreating) {
         player.sendMessage("§cYou must save the kit first before setting One Time Use!");
         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         Kit kit = KitManager.get().getKit(kitName);
         if (kit == null) {
            player.sendMessage("§cError: Kit not found!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         } else {
            kit.setOneTimeUse(!kit.isOneTimeUse());
            KitManager.get().saveKits();
            String var10001 = kit.isOneTimeUse() ? "§aENABLED" : "§cDISABLED";
            player.sendMessage("§aOne Time Use set to: " + var10001);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, kit.isOneTimeUse() ? 1.5F : 0.8F);
            Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> openKitEditor(player, kitName), 1L);
         }
      }
   }

   private void togglePermissionRequired(Player player, String kitName, boolean isCreating) {
      if (isCreating) {
         player.sendMessage("§cYou must save the kit first before setting Permission Required!");
         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         Kit kit = KitManager.get().getKit(kitName);
         if (kit == null) {
            player.sendMessage("§cError: Kit not found!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         } else {
            kit.setRequiresPermission(!kit.requiresPermission());
            KitManager.get().saveKits();
            player.sendMessage("§aPermission Required set to: " + (kit.requiresPermission() ? "§aENABLED" : "§cDISABLED"));
            if (kit.requiresPermission()) {
               player.sendMessage("§7Permission: §e" + kit.getPermission());
            }

            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, kit.requiresPermission() ? 1.5F : 0.8F);
            Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> openKitEditor(player, kitName), 1L);
         }
      }
   }

   private void openDeleteConfirmation(Player player, String kitName) {
      playerEditingKit.put(player.getUniqueId(), kitName);
      Inventory confirmGUI = Bukkit.createInventory((InventoryHolder)null, 27, "§cConfirm Delete");
      ItemStack confirm = new ItemStack(Material.RED_WOOL);
      ItemMeta confirmMeta = confirm.getItemMeta();
      confirmMeta.setDisplayName("§cConfirm Delete");
      confirmMeta.setLore(Arrays.asList("§7This will delete: §e" + kitName, "§7This action cannot be undone!", "", "§eClick to delete"));
      confirm.setItemMeta(confirmMeta);
      confirmGUI.setItem(11, confirm);
      ItemStack info = new ItemStack(Material.PAPER);
      ItemMeta infoMeta = info.getItemMeta();
      infoMeta.setDisplayName("§6" + kitName);
      Kit kit = KitManager.get().getKit(kitName);
      if (kit != null) {
         String[] var10001 = new String[4];
         int var10004 = kit.getItems().size();
         var10001[0] = "§7Items: §e" + var10004;
         String var11 = kit.isFirstJoin() ? "§aYes" : "§cNo";
         var10001[1] = "§7First Join: " + var11;
         var10001[2] = "§7One Time: " + (kit.isOneTimeUse() ? "§aYes" : "§cNo");
         var10001[3] = "§7Cooldown: §e" + formatTime(kit.getCooldown());
         infoMeta.setLore(Arrays.asList(var10001));
      }

      info.setItemMeta(infoMeta);
      confirmGUI.setItem(13, info);
      ItemStack cancel = new ItemStack(Material.GREEN_WOOL);
      ItemMeta cancelMeta = cancel.getItemMeta();
      cancelMeta.setDisplayName("§aCancel");
      cancelMeta.setLore(Arrays.asList("§7Go back to kit editor", "", "§eClick to cancel"));
      cancel.setItemMeta(cancelMeta);
      confirmGUI.setItem(15, cancel);
      player.openInventory(confirmGUI);
      player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.5F, 1.0F);
   }

   private void openCooldownSelector(Player player, String kitName) {
      playerEditingKit.put(player.getUniqueId(), kitName);
      Inventory cooldownGUI = Bukkit.createInventory((InventoryHolder)null, 27, "§8Set Cooldown");
      int[] cooldowns = new int[]{0, 30, 60, 300, 600, 1800, 3600, 86400};
      String[] names = new String[]{"None", "30s", "1m", "5m", "10m", "30m", "1h", "24h"};
      Kit kit = KitManager.get().getKit(kitName);
      int currentCooldown = kit != null ? kit.getCooldown() : 0;

      for(int i = 0; i < cooldowns.length; ++i) {
         ItemStack item = new ItemStack(Material.CLOCK);
         ItemMeta meta = item.getItemMeta();
         boolean isCurrent = cooldowns[i] == currentCooldown;
         meta.setDisplayName((isCurrent ? "§a► " : "§e") + names[i]);
         List<String> lore = new ArrayList();
         lore.add("§7Cooldown: §e" + formatTime(cooldowns[i]));
         if (isCurrent) {
            lore.add("§aCurrently selected");
         }

         lore.add("");
         lore.add("§eClick to select");
         meta.setLore(lore);
         item.setItemMeta(meta);
         cooldownGUI.setItem(10 + i, item);
      }

      ItemStack customBtn = new ItemStack(Material.WRITABLE_BOOK);
      ItemMeta customMeta = customBtn.getItemMeta();
      customMeta.setDisplayName("§eCustom Time...");
      customMeta.setLore(Arrays.asList("§7Type a custom cooldown in chat", "§7e.g. §f30§7, §f5m§7, §f2h§7, §f1d", "", "§eClick to enter custom time"));
      customBtn.setItemMeta(customMeta);
      cooldownGUI.setItem(18, customBtn);
      ItemStack back = new ItemStack(Material.ARROW);
      ItemMeta backMeta = back.getItemMeta();
      backMeta.setDisplayName("§fBack");
      backMeta.setLore(Arrays.asList("§7Return to kit editor"));
      back.setItemMeta(backMeta);
      cooldownGUI.setItem(22, back);
      player.openInventory(cooldownGUI);
      player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
   }

   private void handleDeleteConfirmation(InventoryClickEvent e, Player player) {
      e.setCancelled(true);
      ItemStack item = e.getCurrentItem();
      if (item != null && item.hasItemMeta()) {
         String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
         String kitName = (String)playerEditingKit.get(player.getUniqueId());
         if (kitName == null) {
            player.sendMessage("§cError: Could not find kit data!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.closeInventory();
         } else {
            if (name.equals("Confirm Delete")) {
               KitManager.get().deleteKit(kitName);
               player.sendMessage("§cKit '" + kitName + "' has been deleted!");
               player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.5F, 1.0F);
               player.closeInventory();
               this.cleanupPlayerData(player);
            } else if (name.equals("Cancel")) {
               player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
               openKitEditor(player, kitName);
            }

         }
      }
   }

   private void handleCooldownSelector(InventoryClickEvent e, Player player) {
      e.setCancelled(true);
      ItemStack item = e.getCurrentItem();
      if (item != null && item.hasItemMeta()) {
         String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
         String kitName = (String)playerEditingKit.get(player.getUniqueId());
         if (kitName == null) {
            player.sendMessage("§cError: Could not find kit data!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.closeInventory();
         } else if (name.equals("Back")) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            openKitEditor(player, kitName);
         } else if (name.equals("Custom Time...")) {
            awaitingCustomCooldown.put(player.getUniqueId(), kitName);
            player.closeInventory();
            player.sendMessage("§eType a custom cooldown in chat (e.g. §f30§e, §f5m§e, §f2h§e, §f1d§e):");
         } else {
            Kit kit = KitManager.get().getKit(kitName);
            if (kit == null) {
               player.sendMessage("§cError: Kit not found!");
               player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
               player.closeInventory();
               this.cleanupPlayerData(player);
            } else {
               String cleanName = name.replace("► ", "");
               Map<String, Integer> timeMap = new HashMap();
               timeMap.put("None", 0);
               timeMap.put("30s", 30);
               timeMap.put("1m", 60);
               timeMap.put("5m", 300);
               timeMap.put("10m", 600);
               timeMap.put("30m", 1800);
               timeMap.put("1h", 3600);
               timeMap.put("24h", 86400);
               if (timeMap.containsKey(cleanName)) {
                  kit.setCooldown((Integer)timeMap.get(cleanName));
                  KitManager.get().saveKits();
                  player.sendMessage("§aCooldown set to " + cleanName + " for kit '" + kitName + "'");
                  player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
                  openKitEditor(player, kitName);
               }

            }
         }
      }
   }

   private void cleanupPlayerData(Player player) {
      playerEditingKit.remove(player.getUniqueId());
      playerCreatingKit.remove(player.getUniqueId());
   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent e) {
      HumanEntity var3 = e.getPlayer();
      if (var3 instanceof Player player) {
         String title = ChatColor.stripColor(e.getView().getTitle());
         if (title.startsWith("Create Kit: ") || title.startsWith("Edit Kit: ")) {
            Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> {
               String newTitle = ChatColor.stripColor(player.getOpenInventory().getTitle());
               if (!newTitle.startsWith("Create Kit: ") && !newTitle.startsWith("Edit Kit: ") && !newTitle.equals("Set Cooldown") && !newTitle.equals("Confirm Delete")) {
                  this.cleanupPlayerData(player);
               }

            }, 5L);
         }

      }
   }

   @EventHandler
   public void onPlayerChatCooldown(AsyncPlayerChatEvent e) {
      Player player = e.getPlayer();
      if (awaitingCustomCooldown.containsKey(player.getUniqueId())) {
         e.setCancelled(true);
         String kitName = (String)awaitingCustomCooldown.remove(player.getUniqueId());
         String input = e.getMessage().trim();
         int seconds = parseKitTimeInput(input);
         if (seconds <= 0) {
            Bukkit.getScheduler().runTask(AegisCore.get(), () -> player.sendMessage("§cInvalid time. Use a number optionally followed by s/m/h/d."));
            awaitingCustomCooldown.put(player.getUniqueId(), kitName);
         } else {
            Bukkit.getScheduler().runTask(AegisCore.get(), () -> {
               Kit kit = KitManager.get().getKit(kitName);
               if (kit == null) {
                  player.sendMessage("§cKit not found!");
               } else {
                  kit.setCooldown(seconds);
                  KitManager.get().saveKits();
                  player.sendMessage("§aCooldown for kit '" + kitName + "' set to §e" + formatTime(seconds));
                  player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
                  openKitEditor(player, kitName);
               }
            });
         }
      }
   }

   private static int parseKitTimeInput(String input) {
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
         } catch (NumberFormatException var5) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private static String formatTime(int seconds) {
      if (seconds == 0) {
         return "None";
      } else if (seconds < 60) {
         return seconds + "s";
      } else if (seconds < 3600) {
         return seconds / 60 + "m";
      } else {
         return seconds < 86400 ? seconds / 3600 + "h" : seconds / 86400 + "d";
      }
   }
}
