package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;

public final class MaintenanceListener implements Listener {
   private final AegisCore plugin;

   public MaintenanceListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onLogin(PlayerLoginEvent event) {
      if (this.plugin.settings().bool("maintenance.enabled")) {
         if (!event.getPlayer().hasPermission("aegiscore.admin")) {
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
         if (!p.hasPermission("aegiscore.admin")) {
            p.kick(kick);
         }
      }

   }
}
