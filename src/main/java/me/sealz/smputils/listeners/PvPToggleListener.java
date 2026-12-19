package me.sealz.smputils.listeners;

import me.sealz.smputils.SMPUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PvPToggleListener implements Listener {
   @EventHandler
   public void onPlayerDamage(EntityDamageByEntityEvent e) {
      if (e.getDamager() instanceof Player) {
         if (e.getEntity() instanceof Player) {
            if (!SMPUtils.get().getConfig().getBoolean("pvp-enabled")) {
               e.setCancelled(true);
            }

         }
      }
   }
}
