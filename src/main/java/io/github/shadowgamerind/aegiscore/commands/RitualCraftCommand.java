package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.rituals.RitualManager;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class RitualCraftCommand implements CommandExecutor {
   @Override
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (!sender.hasPermission("aegiscore.ritualcrafts")) {
         sender.sendMessage("§cYou don't have permission to manage ritual items.");
         return true;
      }
      if (args.length == 0) {
         sendUsage(sender);
         return true;
      }

      switch (args[0].toLowerCase()) {
         case "list" -> {
            Map<Material, Integer> crafts = RitualManager.getAllRitualCrafts();
            if (crafts.isEmpty()) {
               sender.sendMessage("§7No ritual items are configured.");
               return true;
            }
            sender.sendMessage("§5Configured ritual items:");
            crafts.forEach((material, seconds) -> sender.sendMessage("§d" + material.name() + " §7— §f" + seconds + " seconds"));
         }
         case "add", "set" -> {
            if (!(sender instanceof Player player)) {
               sender.sendMessage("Only a player can add a ritual item; hold the item and run /ritualcrafts add <seconds>.");
               return true;
            }
            ItemStack heldItem = player.getInventory().getItemInMainHand();
            if (heldItem.getType().isAir()) {
               player.sendMessage("§cHold the item to configure in your main hand.");
               return true;
            }
            if (args.length != 2) {
               player.sendMessage("§cUsage: /ritualcrafts add <seconds>");
               return true;
            }
            int seconds;
            try {
               seconds = Integer.parseInt(args[1]);
            } catch (NumberFormatException exception) {
               player.sendMessage("§cDuration must be a whole number of seconds.");
               return true;
            }
            if (!RitualManager.isValidDuration(seconds)) {
               player.sendMessage("§cDuration must be between 1 and 86400 seconds.");
               return true;
            }
            RitualManager.addRitualCraft(heldItem.getType(), seconds);
            player.sendMessage("§5[RITUAL] §d" + heldItem.getType().name() + " §7is now configured for §f" + seconds + "§7 seconds.");
         }
         case "remove", "delete" -> {
            if (!(sender instanceof Player player)) {
               sender.sendMessage("Only a player can remove a ritual item; hold it and run /ritualcrafts remove.");
               return true;
            }
            Material material = player.getInventory().getItemInMainHand().getType();
            if (material.isAir()) {
               player.sendMessage("§cHold the configured item in your main hand.");
               return true;
            }
            if (RitualManager.removeRitualCraft(material)) {
               player.sendMessage("§aRemoved " + material.name() + " from the ritual item list.");
            } else {
               player.sendMessage("§c" + material.name() + " is not configured as a ritual item.");
            }
         }
         default -> sendUsage(sender);
      }
      return true;
   }

   private static void sendUsage(CommandSender sender) {
      sender.sendMessage("§e/ritualcrafts add <seconds> §7— configure the held item");
      sender.sendMessage("§e/ritualcrafts remove §7— remove the held item");
      sender.sendMessage("§e/ritualcrafts list §7— list configured items");
   }
}
