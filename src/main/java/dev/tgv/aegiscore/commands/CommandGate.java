package dev.tgv.aegiscore.commands;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.config.Keys;
import dev.tgv.aegiscore.util.Text;
import org.bukkit.command.CommandSender;

public final class CommandGate {
   private final AegisCore plugin;

   public CommandGate(AegisCore plugin) {
      this.plugin = plugin;
   }

   public boolean allowed(CommandSender sender, String commandName) {
      return sender.hasPermission("aegiscore.admin") ? true : this.plugin.getConfig().getBoolean(Keys.command(commandName), true);
   }

   public boolean enabled(String commandName) {
      return this.plugin.getConfig().getBoolean(Keys.command(commandName), true);
   }

   public boolean deny(CommandSender sender, String commandName) {
      sender.sendMessage(Text.c("&cThe &6/" + commandName + " &ccommand is disabled on this server."));
      return false;
   }

   public boolean check(CommandSender sender, String commandName) {
      if (this.allowed(sender, commandName)) {
         return true;
      } else {
         this.deny(sender, commandName);
         return false;
      }
   }
}
