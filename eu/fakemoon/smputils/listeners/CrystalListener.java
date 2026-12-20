package eu.fakemoon.smputils.listeners;

import eu.fakemoon.smputils.SMPUtils;
import org.bukkit.Material;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public final class CrystalListener implements Listener {
   private final SMPUtils plugin;

   public CrystalListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onExplode(EntityExplodeEvent event) {
      if (event.getEntity() instanceof EnderCrystal && this.plugin.settings().bool("options.ban-crystal-pvp")) {
         event.setCancelled(true);
      }

   }

   @EventHandler
   public void onDamage(EntityDamageByEntityEvent event) {
      if (event.getDamager() instanceof EnderCrystal && this.plugin.settings().bool("options.ban-crystal-pvp")) {
         event.setCancelled(true);
      }

   }

   @EventHandler
   public void onAnchor(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
         if (this.plugin.settings().bool("options.ban-crystal-pvp")) {
            if (event.getClickedBlock().getType() == Material.RESPAWN_ANCHOR) {
               String world = event.getClickedBlock().getWorld().getName();
               boolean chargeWorld = world.contains("world") || world.contains("world_the_end");
               if (chargeWorld && event.getMaterial() == Material.GLOWSTONE) {
                  event.setCancelled(true);
               }

            }
         }
      }
   }
}
