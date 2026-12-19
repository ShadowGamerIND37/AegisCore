package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PvPToggleListener implements Listener {
   @EventHandler
   public void onPlayerDamage(EntityDamageByEntityEvent e) {
      if (e.getDamager() instanceof Player) {
         if (e.getEntity() instanceof Player) {
            if (!AegisCore.get().getConfig().getBoolean("pvp-enabled")) {
               e.setCancelled(true);
            }

         }
      }
   }
}
