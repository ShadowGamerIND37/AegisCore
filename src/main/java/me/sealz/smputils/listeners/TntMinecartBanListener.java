package me.sealz.smputils.listeners;

import me.sealz.smputils.SMPUtils;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExplosionPrimeEvent;

public class TntMinecartBanListener implements Listener {
   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onTntMinecartExplode(ExplosionPrimeEvent e) {
      if (SMPUtils.get().getConfig().getBoolean("tnt-minecart-ban")) {
         if (e.getEntity() instanceof ExplosiveMinecart) {
            e.setCancelled(true);
         }

      }
   }
}
