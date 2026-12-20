package eu.fakemoon.smputils.commands;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.config.Keys;
import eu.fakemoon.smputils.util.Text;
import org.bukkit.command.CommandSender;

public final class CommandGate {
   private final SMPUtils plugin;

   public CommandGate(SMPUtils plugin) {
      this.plugin = plugin;
   }

   public boolean allowed(CommandSender sender, String commandName) {
      return sender.hasPermission("smputils.admin") ? true : this.plugin.getConfig().getBoolean(Keys.command(commandName), true);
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
