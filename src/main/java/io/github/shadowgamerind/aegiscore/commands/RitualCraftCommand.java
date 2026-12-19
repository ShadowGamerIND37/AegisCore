package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.rituals.RitualManager;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class RitualCraftCommand implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (sender instanceof Player player) {
         if (!player.isOp()) {
            player.sendMessage("§cYou must be OP to use this command.");
            return true;
         } else if (args.length != 1) {
            player.sendMessage("§cUsage: /ritualcrafts <time_in_seconds>");
            return true;
         } else {
            int time;
            try {
               time = Integer.parseInt(args[0]);
            } catch (NumberFormatException var8) {
               player.sendMessage("§cTime must be a number (seconds).");
               return true;
            }

            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType() == Material.AIR) {
               player.sendMessage("§cYou must hold an item to add as a ritual craft.");
               return true;
            } else {
               RitualManager.addRitualCraft(hand.getType(), time);
               String var10001 = hand.getType().name();
               player.sendMessage("§5[RITUAL] §d" + var10001 + " §7will now start a ritual for §f" + time + "§7 seconds.");
               return true;
            }
         }
      } else {
         sender.sendMessage("Only players can use this command.");
         return true;
      }
   }
}
