package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

public final class TeleportBackListener implements Listener {
   private final AegisCore plugin;

   public TeleportBackListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onTeleport(PlayerTeleportEvent event) {
      if (event.getCause() != TeleportCause.UNKNOWN && event.getCause() != TeleportCause.SPECTATE) {
         this.plugin.teleports().recordLast(event.getPlayer(), event.getFrom());
      }
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent event) {
      this.plugin.teleports().recordLast(event.getEntity(), event.getEntity().getLocation());
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      this.plugin.teleports().cleanup(event.getPlayer().getUniqueId());
   }
}
