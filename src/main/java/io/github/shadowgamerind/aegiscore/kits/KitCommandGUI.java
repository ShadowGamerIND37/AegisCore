package io.github.shadowgamerind.aegiscore.kits;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class KitCommandGUI implements Listener {
   private static final String KITS_VIEWER_TITLE = "§8Kit Viewer";
   private static final String KIT_PREVIEW_TITLE = "§8Kit Preview";

   public static void openKitsViewer(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Kit Viewer");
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
         lore.add("§7Click to preview/claim this kit");
         lore.add("");
         lore.add(kit.isFirstJoin() ? "§a✓ First Join Kit" : "§7First Join: §c✗");
         lore.add(kit.isOneTimeUse() ? "§a✓ One Time Use" : "§7One Time: §c✗");
         if (kit.requiresPermission()) {
            boolean hasPermission = player.hasPermission(kit.getPermission());
            lore.add(hasPermission ? "§a✓ Permission: " + kit.getPermission() : "§c✗ Permission: " + kit.getPermission());
         }

         if (kit.getCooldown() > 0) {
            lore.add("§7Cooldown: §e" + formatTime(kit.getCooldown()));
         } else {
            lore.add("§7Cooldown: §eNone");
         }

         if (!KitManager.get().canClaimKit(player, kit.getName())) {
            if (kit.requiresPermission() && !player.hasPermission(kit.getPermission())) {
               lore.add("");
               lore.add("§c✗ Missing permission");
            } else if (kit.isOneTimeUse() && KitManager.get().hasClaimedKit(player, kit.getName())) {
               lore.add("");
               lore.add("§c✗ Already claimed");
            } else if (KitManager.get().isOnCooldown(player, kit.getName())) {
               long remaining = KitManager.get().getRemainingCooldown(player, kit.getName()) / 1000L;
               lore.add("");
               lore.add("§cCooldown: " + formatTime((int)remaining));
            }
         } else {
            lore.add("");
            lore.add("§a✓ Available to claim");
         }

         lore.add("");
         lore.add("§eLeft Click to claim");
         lore.add("§eRight Click to preview");
         meta.setLore(lore);
         kitIcon.setItemMeta(meta);
         gui.setItem(slot, kitIcon);
         ++slot;
      }

      ItemStack info = new ItemStack(Material.PAPER);
      ItemMeta infoMeta = info.getItemMeta();
      infoMeta.setDisplayName("§6Kit Information");
      infoMeta.setLore(Arrays.asList("§7Browse available kits", "§7Click a kit to preview it", "", "§eUse §f/smpkits claim <name> §eto claim", "§eor click preview to claim"));
      info.setItemMeta(infoMeta);
      gui.setItem(49, info);
      player.openInventory(gui);
      player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.0F);
   }

   public static void claimKit(Player player, String kitName) {
      Kit kit = KitManager.get().getKit(kitName);
      if (kit == null) {
         player.sendMessage("§cKit not found!");
         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else if (KitManager.get().canClaimKit(player, kitName)) {
         KitManager.get().applyKitToPlayer(player, kit);
         player.closeInventory();
      } else {
         if (kit.requiresPermission() && !player.hasPermission(kit.getPermission())) {
            player.sendMessage("§cYou do not have permission to claim this kit.");
         } else if (kit.isOneTimeUse() && KitManager.get().hasClaimedKit(player, kitName)) {
            player.sendMessage("§cYou have already claimed this one-time kit!");
         } else if (KitManager.get().isOnCooldown(player, kitName)) {
            long remaining = KitManager.get().getRemainingCooldown(player, kitName) / 1000L;
            player.sendMessage("§cYou must wait " + formatTime((int)remaining) + " before claiming this kit again!");
         }

         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      }
   }

   public static void openKitPreview(Player player, String kitName) {
      Kit kit = KitManager.get().getKit(kitName);
      if (kit != null) {
         Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8Kit Preview");

         for(Map.Entry<Integer, ItemStack> entry : kit.getItems().entrySet()) {
            int slot = (Integer)entry.getKey();
            ItemStack item = (ItemStack)entry.getValue();
            int guiSlot = mapKitSlotToGUI(slot);
            if (guiSlot >= 0 && guiSlot < 54) {
               gui.setItem(guiSlot, item.clone());
            }
         }

         ItemStack info = new ItemStack(Material.PAPER);
         ItemMeta infoMeta = info.getItemMeta();
         String var10001 = kit.getName();
         infoMeta.setDisplayName("§6" + var10001);
         List<String> lore = new ArrayList();
         var10001 = kit.isFirstJoin() ? "§aYes" : "§cNo";
         lore.add("§7First Join: " + var10001);
         lore.add("§7One Time Use: " + (kit.isOneTimeUse() ? "§aYes" : "§cNo"));
         if (kit.requiresPermission()) {
            boolean hasPermission = player.hasPermission(kit.getPermission());
            lore.add("§7Requires Permission: " + (hasPermission ? "§aYes (You have it)" : "§cYes (You don't have it)"));
            lore.add("§7Permission: §e" + kit.getPermission());
         } else {
            lore.add("§7Requires Permission: §cNo");
         }

         lore.add("§7Cooldown: §e" + formatTime(kit.getCooldown()));
         lore.add("");
         boolean canClaim = KitManager.get().canClaimKit(player, kitName);
         if (canClaim) {
            lore.add("§a✓ You can claim this kit!");
            lore.add("§eClick this item to claim");
         } else {
            if (kit.requiresPermission() && !player.hasPermission(kit.getPermission())) {
               lore.add("§c✗ Missing required permission");
            } else if (kit.isOneTimeUse() && KitManager.get().hasClaimedKit(player, kitName)) {
               lore.add("§c✗ You have already claimed this kit");
            } else if (KitManager.get().isOnCooldown(player, kitName)) {
               long remaining = KitManager.get().getRemainingCooldown(player, kitName) / 1000L;
               lore.add("§cCooldown: " + formatTime((int)remaining));
            } else {
               lore.add("§c✗ Cannot claim this kit");
            }

            lore.add("§7Use §f/smpkits claim " + kit.getName() + " §7to try");
         }

         infoMeta.setLore(lore);
         info.setItemMeta(infoMeta);
         gui.setItem(49, info);
         player.openInventory(gui);
         player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
      }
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

   @EventHandler
   public void onClick(InventoryClickEvent e) {
      if (e.getWhoClicked() instanceof Player) {
         Player player = (Player)e.getWhoClicked();
         String title = ChatColor.stripColor(e.getView().getTitle());
         if (title.equals("Kit Viewer")) {
            e.setCancelled(true);
            ItemStack item = e.getCurrentItem();
            if (item == null || !item.hasItemMeta()) {
               return;
            }

            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.equals("Kit Information")) {
               player.closeInventory();
               player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 1.0F, 1.0F);
               return;
            }

            if (item.getType() == Material.CHEST) {
               String displayName = item.getItemMeta().getDisplayName();
               String kitName = ChatColor.stripColor(displayName.replace("§e", ""));
               if (e.isRightClick()) {
                  openKitPreview(player, kitName);
               } else if (e.isLeftClick()) {
                  claimKit(player, kitName);
               }
            }
         } else if (title.equals("Kit Preview")) {
            e.setCancelled(true);
            ItemStack item = e.getCurrentItem();
            if (item == null || !item.hasItemMeta()) {
               return;
            }

            ItemMeta meta = item.getItemMeta();
            if (meta.hasLore()) {
               List<String> lore = meta.getLore();
               if (lore.contains("§eClick this item to claim")) {
                  String displayName = item.getItemMeta().getDisplayName();
                  String kitName = ChatColor.stripColor(displayName.replace("§6", ""));
                  claimKit(player, kitName);
               }
            }
         }

      }
   }
}
