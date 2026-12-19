package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.rituals.RitualUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class RitualCommand implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (sender instanceof Player p) {
         if (args.length != 1) {
            return false;
         } else {
            ItemStack item = p.getInventory().getItemInMainHand();
            if (item.getType().isAir()) {
               p.sendMessage("Hold an item.");
               return true;
            } else {
               int time = Integer.parseInt(args[0]);
               RitualUtil.startRitual(p, item, time);
               item.setAmount(item.getAmount() - 1);
               return true;
            }
         }
      } else {
         return true;
      }
   }
}
