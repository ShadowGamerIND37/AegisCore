package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.rituals.RitualManager;
import io.github.shadowgamerind.aegiscore.rituals.RitualUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class RitualCommand implements CommandExecutor {
   @Override
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (!(sender instanceof Player player)) {
         sender.sendMessage("Only players can start a ritual. Hold the item to use, then run /ritual [seconds].");
         return true;
      }
      if (args.length > 1) {
         player.sendMessage("§cUsage: /ritual [seconds]");
         return true;
      }

      ItemStack heldItem = player.getInventory().getItemInMainHand();
      if (heldItem.getType().isAir()) {
         player.sendMessage("§cHold the item you want to use for the ritual in your main hand.");
         return true;
      }

      int seconds = RitualManager.getTime(heldItem.getType());
      if (args.length == 1) {
         try {
            seconds = Integer.parseInt(args[0]);
         } catch (NumberFormatException exception) {
            player.sendMessage("§cDuration must be a whole number of seconds.");
            return true;
         }
      }
      if (!RitualManager.isValidDuration(seconds)) {
         player.sendMessage("§cDuration must be between 1 and 86400 seconds.");
         return true;
      }

      if (!RitualUtil.startRitual(player, heldItem, seconds)) {
         player.sendMessage("§cCould not start the ritual. Check the duration and try again.");
         return true;
      }
      heldItem.setAmount(heldItem.getAmount() - 1);
      return true;
   }
}
