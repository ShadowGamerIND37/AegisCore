package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;

public class BedBombListener implements Listener {
   private boolean enabled() {
      return AegisCore.get().getConfig().getBoolean("bed-bombing-disabled");
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBedClick(PlayerInteractEvent e) {
      if (this.enabled()) {
         if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (e.getClickedBlock() != null) {
               if (Tag.BEDS.isTagged(e.getClickedBlock().getType())) {
                  World.Environment env = e.getClickedBlock().getWorld().getEnvironment();
                  if (env == Environment.THE_END) {
                     e.setCancelled(true);
                     e.getClickedBlock().setType(Material.AIR);
                     e.getPlayer().sendMessage("§cBed bombing is disabled here!");
                  }

               }
            }
         }
      }
   }

   @EventHandler
   public void onBlockExplode(BlockExplodeEvent event) {
      if (this.enabled()) {
         if (event.getBlock().getWorld().getEnvironment() == Environment.THE_END) {
            if (Tag.BEDS.isTagged(event.getExplodedBlockState().getType())) {
               event.blockList().clear();
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerBedDamage(EntityDamageEvent event) {
      if (this.enabled()) {
         if (event.getCause() == DamageCause.BLOCK_EXPLOSION) {
            if (event.getEntity().getWorld().getEnvironment() == Environment.NETHER) {
               if (event.getEntity() instanceof Player) {
                  event.setCancelled(true);
               }
            }
         }
      }
   }
}
