package io.github.shadowgamerind.aegiscore.itemlimits;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemLimitCommand implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (sender instanceof Player p) {
         if (args.length == 0) {
            p.sendMessage("§cUsage: /itemlimit <number|list|remove>");
            p.sendMessage("§7Use 0 to completely ban the item");
            p.sendMessage("§7Use -1 to remove any limit");
            return true;
         } else {
            String sub = args[0].toLowerCase();
            if (sub.equals("list")) {
               p.sendMessage("§6=== Item Limits ===");
               ItemLimitManager.getAllLimits().forEach((matx, amt) -> {
                  if (amt == 0) {
                     p.sendMessage("§c✗ " + matx.name() + " §7- §cBANNED");
                  } else {
                     String var10001 = matx.name();
                     p.sendMessage("§a✓ " + var10001 + " §7- Max: §e" + amt);
                  }

               });
               if (ItemLimitManager.getAllLimits().isEmpty()) {
                  p.sendMessage("§7No item limits set");
               }

               p.sendMessage("§6==================");
               return true;
            } else {
               ItemStack inHand = p.getInventory().getItemInMainHand();
               if (inHand != null && inHand.getType() != Material.AIR) {
                  Material mat = inHand.getType();
                  if (sub.equals("remove")) {
                     ItemLimitManager.removeLimit(mat);
                     p.sendMessage("§aRemoved item limit for §e" + mat.name());
                     return true;
                  } else {
                     try {
                        int limit = Integer.parseInt(args[0]);
                        if (limit < -1) {
                           p.sendMessage("§cLimit must be -1 or higher.");
                           p.sendMessage("§7-1 = Remove limit");
                           p.sendMessage("§70 = Ban item completely");
                           p.sendMessage("§71+ = Set max amount");
                           return true;
                        }

                        if (limit == -1) {
                           ItemLimitManager.removeLimit(mat);
                           p.sendMessage("§aRemoved item limit for §e" + mat.name());
                           return true;
                        }

                        ItemLimitManager.setLimit(mat, limit);
                        if (limit == 0) {
                           p.sendMessage("§aSuccessfully §cBANNED §ethe item §e" + mat.name() + "§a.");
                           p.sendMessage("§7Players cannot have any of this item in their inventory.");
                        } else {
                           String var10001 = mat.name();
                           p.sendMessage("§aSet item limit for §e" + var10001 + " §ato " + limit);
                        }
                     } catch (NumberFormatException var10) {
                        p.sendMessage("§cInvalid number.");
                        p.sendMessage("§7Use: 0 (ban), -1 (remove), or 1+ (limit)");
                     }

                     return true;
                  }
               } else {
                  p.sendMessage("§cHold an item in your hand to set/remove its limit.");
                  return true;
               }
            }
         }
      } else {
         sender.sendMessage("§cOnly players can use this command.");
         return true;
      }
   }
}
