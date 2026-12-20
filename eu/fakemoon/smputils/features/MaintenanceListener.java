package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result;

public final class MaintenanceListener implements Listener {
   private final SMPUtils plugin;

   public MaintenanceListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onPreLogin(AsyncPlayerPreLoginEvent event) {
      if (this.plugin.settings().bool("maintenance.enabled")) {
         if (event.getUniqueId() == null || !this.plugin.getServer().getOfflinePlayer(event.getUniqueId()).isOp()) {
            String message = this.plugin.settings().getString("maintenance.kick-message");
            if (message == null || message.isEmpty()) {
               message = "&cThe server is currently under maintenance.";
            }

            Component kick = LegacyComponentSerializer.legacyAmpersand().deserialize(message);
            event.disallow(Result.KICK_OTHER, kick);
         }
      }
   }

   public void kickNonAdmins() {
      String message = this.plugin.settings().getString("maintenance.kick-message");
      Component kick = LegacyComponentSerializer.legacyAmpersand().deserialize(message != null && !message.isEmpty() ? message : "&cThe server is currently under maintenance.");

      for(Player p : this.plugin.getServer().getOnlinePlayers()) {
         if (!p.hasPermission("smputils.admin")) {
            p.kick(kick);
         }
      }

   }
}
