package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

public final class TeleportBackListener implements Listener {
   private final SMPUtils plugin;

   public TeleportBackListener(SMPUtils plugin) {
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
}
