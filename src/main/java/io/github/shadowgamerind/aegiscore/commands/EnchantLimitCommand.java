package io.github.shadowgamerind.aegiscore.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import io.github.shadowgamerind.aegiscore.enchantlimits.EnchantLimitManager;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class EnchantLimitCommand implements CommandExecutor, TabCompleter {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (sender instanceof Player player) {
         if (!player.hasPermission("aegiscore.enchantlimit")) {
            player.sendMessage("§cYou don't have permission to use this command.");
            return true;
         } else if (args.length == 0) {
            this.sendUsage(player);
            return true;
         } else {
            switch (args[0].toLowerCase()) {
               case "set" -> this.handleSet(player, args);
               case "remove" -> this.handleRemove(player);
               case "list" -> this.handleList(player);
               case "itembypass" -> this.handleItemBypass(player, args);
               case "debug" -> this.handleDebug(player);
               default -> this.sendUsage(player);
            }

            return true;
         }
      } else {
         sender.sendMessage("§cThis command can only be used by players.");
         return true;
      }
   }

   private void handleSet(Player player, String[] args) {
      if (args.length < 2) {
         player.sendMessage("§cUsage: /enchantlimit set <level>");
         player.sendMessage("§7Use 0 to ban the enchantment completely");
         player.sendMessage("§7Use -1 to remove any limit");
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (item != null && item.getType() != Material.AIR) {
            ItemMeta var5 = item.getItemMeta();
            if (var5 instanceof EnchantmentStorageMeta) {
               EnchantmentStorageMeta meta = (EnchantmentStorageMeta)var5;
               Map<Enchantment, Integer> enchants = meta.getStoredEnchants();
               if (enchants.isEmpty()) {
                  player.sendMessage("§cThe book in your hand has no enchantments.");
               } else if (enchants.size() > 1) {
                  player.sendMessage("§cThe book has multiple enchantments. Please use a book with only one enchantment.");
               } else {
                  Enchantment enchant = (Enchantment)enchants.keySet().iterator().next();
                  int currentLevel = (Integer)enchants.get(enchant);

                  try {
                     int maxLevel = Integer.parseInt(args[1]);
                     if (maxLevel < -1) {
                        player.sendMessage("§cLevel must be -1 or higher.");
                        player.sendMessage("§7-1 = Remove limit");
                        player.sendMessage("§70 = Ban enchantment completely");
                        player.sendMessage("§71+ = Set max level");
                        return;
                     }

                     if (maxLevel == currentLevel) {
                        player.sendMessage("§cThe limit level is the same as the current enchantment level.");
                        return;
                     }

                     EnchantLimitManager.get().setLimit(enchant, maxLevel);
                     if (maxLevel == -1) {
                        String var10001 = this.getEnchantName(enchant);
                        player.sendMessage("§aSuccessfully removed any limit for §e" + var10001 + "§a.");
                     } else if (maxLevel == 0) {
                        String var11 = this.getEnchantName(enchant);
                        player.sendMessage("§aSuccessfully §cBANNED §ethe enchantment §e" + var11 + "§a.");
                        player.sendMessage("§7Existing items with this enchantment will have it removed.");
                     } else {
                        String var12 = this.getEnchantName(enchant);
                        player.sendMessage("§aSuccessfully set limit for §e" + var12 + "§a to level §e" + maxLevel + "§a.");
                        player.sendMessage("§7Existing items with higher levels will be downgraded.");
                     }
                  } catch (NumberFormatException var9) {
                     player.sendMessage("§cInvalid number: " + args[1]);
                  }

               }
            } else {
               player.sendMessage("§cYou must hold an enchanted book in your hand.");
            }
         } else {
            player.sendMessage("§cYou must hold an enchanted book in your hand.");
         }
      }
   }

   private void handleRemove(Player player) {
      ItemStack item = player.getInventory().getItemInMainHand();
      if (item != null && item.getType() != Material.AIR) {
         ItemMeta var4 = item.getItemMeta();
         if (var4 instanceof EnchantmentStorageMeta) {
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta)var4;
            Map<Enchantment, Integer> enchants = meta.getStoredEnchants();
            if (enchants.isEmpty()) {
               player.sendMessage("§cThe book in your hand has no enchantments.");
            } else {
               Enchantment enchant = (Enchantment)enchants.keySet().iterator().next();
               if (EnchantLimitManager.get().removeLimit(enchant)) {
                  String var10001 = this.getEnchantName(enchant);
                  player.sendMessage("§aSuccessfully removed limit for §e" + var10001 + "§a.");
               } else {
                  String var7 = this.getEnchantName(enchant);
                  player.sendMessage("§cNo limit was set for " + var7 + ".");
               }

            }
         } else {
            player.sendMessage("§cYou must hold an enchanted book in your hand.");
         }
      } else {
         player.sendMessage("§cYou must hold an enchanted book in your hand.");
      }
   }

   private void handleList(Player player) {
      Map<Enchantment, Integer> limits = EnchantLimitManager.get().getAllLimits();
      if (limits.isEmpty()) {
         player.sendMessage("§eNo enchantment limits are currently set.");
      } else {
         player.sendMessage("§6=== Enchantment Limits ===");

         for(Map.Entry<Enchantment, Integer> entry : limits.entrySet()) {
            String enchantName = this.getEnchantName((Enchantment)entry.getKey());
            int limit = (Integer)entry.getValue();
            if (limit == 0) {
               player.sendMessage("§c✗ " + enchantName + " §7- §cBANNED");
            } else {
               player.sendMessage("§a✓ " + enchantName + " §7- Max: §e" + limit);
            }
         }

         player.sendMessage("§6=========================");
      }
   }

   private void handleItemBypass(Player player, String[] args) {
      if (args.length < 2) {
         this.sendItemBypassUsage(player);
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (item != null && item.getType() != Material.AIR) {
            switch (args[1].toLowerCase()) {
               case "add":
                  if (EnchantLimitManager.get().addBypass(item)) {
                     player.sendMessage("§aThis item will now bypass all enchantment limits.");
                  } else {
                     player.sendMessage("§cFailed to add bypass to this item.");
                  }
                  break;
               case "remove":
                  if (EnchantLimitManager.get().removeBypass(item)) {
                     player.sendMessage("§aRemoved bypass from this item.");
                  } else {
                     player.sendMessage("§cThis item does not have a bypass.");
                  }
                  break;
               case "list":
                  List<String> bypassedItems = EnchantLimitManager.get().getBypassedItemIds();
                  if (bypassedItems.isEmpty()) {
                     player.sendMessage("§eNo items have bypasses.");
                  } else {
                     player.sendMessage("§6=== Bypassed Items ===");
                     player.sendMessage("§7Total: §e" + bypassedItems.size());

                     for(String id : bypassedItems) {
                        player.sendMessage("§7- " + id.substring(0, 8) + "...");
                     }
                  }
                  break;
               default:
                  this.sendItemBypassUsage(player);
            }

         } else {
            player.sendMessage("§cYou must hold an item in your hand.");
         }
      }
   }

   private void handleDebug(Player player) {
      ItemStack item = player.getInventory().getItemInMainHand();
      if (item != null && item.getType() != Material.AIR) {
         player.sendMessage("§6=== Enchantment Debug ===");
         player.sendMessage("§7Item: §e" + String.valueOf(item.getType()));
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            player.sendMessage("§cItem has no meta data");
         } else {
            if (meta.hasEnchants()) {
               player.sendMessage("§7Enchantments on item:");

               for(Map.Entry<Enchantment, Integer> entry : meta.getEnchants().entrySet()) {
                  String enchantName = this.getEnchantName((Enchantment)entry.getKey());
                  int level = (Integer)entry.getValue();
                  int limit = EnchantLimitManager.get().getLimit((Enchantment)entry.getKey());
                  String status;
                  if (limit == -1) {
                     status = "§aNo limit";
                  } else if (limit == 0) {
                     status = "§cBANNED";
                  } else if (level > limit) {
                     status = "§cOver limit (max: " + limit + ")";
                  } else {
                     status = "§aWithin limit (max: " + limit + ")";
                  }

                  player.sendMessage("§7- " + enchantName + " " + level + " §7- " + status);
               }
            } else {
               player.sendMessage("§7No enchantments on this item");
            }

            boolean bypassed = EnchantLimitManager.get().isBypassed(item);
            player.sendMessage("§7Bypass: " + (bypassed ? "§aYES" : "§cNO"));
            Map<Enchantment, Integer> allLimits = EnchantLimitManager.get().getAllLimits();
            player.sendMessage("§7Total limits set: §e" + allLimits.size());

            for(Map.Entry<Enchantment, Integer> entry : allLimits.entrySet()) {
               String var10001 = this.getEnchantName((Enchantment)entry.getKey());
               player.sendMessage("§7- " + var10001 + ": " + String.valueOf(entry.getValue()));
            }

         }
      } else {
         player.sendMessage("§cHold an item to debug");
      }
   }

   private void sendUsage(Player player) {
      player.sendMessage("§6=== EnchantLimit Commands ===");
      player.sendMessage("§e/enchantlimit set <level> §7- Set limit for enchantment on held book");
      player.sendMessage("§e/enchantlimit remove §7- Remove limit for enchantment on held book");
      player.sendMessage("§e/enchantlimit list §7- List all enchantment limits");
      player.sendMessage("§e/enchantlimit itembypass add §7- Make held item bypass limits");
      player.sendMessage("§e/enchantlimit itembypass remove §7- Remove bypass from held item");
      player.sendMessage("§e/enchantlimit itembypass list §7- List all bypassed items");
      player.sendMessage("§e/enchantlimit debug §7- Debug info for held item");
      player.sendMessage("§6=============================");
   }

   private void sendItemBypassUsage(Player player) {
      player.sendMessage("§cUsage: /enchantlimit itembypass <add|remove|list>");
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

   public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
      List<String> completions = new ArrayList();
      if (args.length == 1) {
         String[] subcommands = new String[]{"set", "remove", "list", "itembypass", "debug"};

         for(String sub : subcommands) {
            if (sub.startsWith(args[0].toLowerCase())) {
               completions.add(sub);
            }
         }
      } else if (args.length == 2 && args[0].equalsIgnoreCase("itembypass")) {
         String[] subcommands = new String[]{"add", "remove", "list"};

         for(String sub : subcommands) {
            if (sub.startsWith(args[1].toLowerCase())) {
               completions.add(sub);
            }
         }
      } else if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
         String[] levelSuggestions = new String[]{"-1", "0", "1", "2", "3", "4", "5", "10"};

         for(String level : levelSuggestions) {
            if (level.startsWith(args[1])) {
               completions.add(level);
            }
         }
      }

      return completions;
   }
}
