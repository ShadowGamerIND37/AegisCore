package io.github.shadowgamerind.aegiscore.listeners;

import java.util.HashSet;
import java.util.Set;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.WindCharge;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class CPVPBanListener implements Listener {
   private final Set<Location> trackedExplosions = new HashSet();

   private boolean enabled() {
      return AegisCore.get().getConfig().getBoolean("cpvp-ban");
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onRespawnAnchorClick(PlayerInteractEvent e) {
      if (this.enabled()) {
         if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (e.getClickedBlock() != null) {
               if (e.getClickedBlock().getType() == Material.RESPAWN_ANCHOR) {
                  World.Environment env = e.getClickedBlock().getWorld().getEnvironment();
                  if (env != Environment.NETHER) {
                     ItemStack hand = e.getItem();
                     if (hand == null || hand.getType() != Material.GLOWSTONE) {
                        RespawnAnchor anchor = (RespawnAnchor)e.getClickedBlock().getBlockData();
                        if (anchor.getCharges() > 0) {
                           e.setCancelled(true);
                           e.getClickedBlock().setType(Material.AIR);
                           e.getPlayer().sendMessage("§cRespawn anchors cannot be detonated here!");
                        }

                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEndCrystalExplode(EntityExplodeEvent e) {
      if (this.enabled()) {
         if (e.getEntity() instanceof EnderCrystal) {
            e.blockList().clear();
            e.setCancelled(true);
            this.trackLocation(e.getLocation());
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBlockExplosion(BlockExplodeEvent e) {
      if (this.enabled()) {
         BlockState state = e.getExplodedBlockState();
         if (state != null && state.getType() == Material.RESPAWN_ANCHOR) {
            e.blockList().clear();
            this.trackLocation(state.getLocation());
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEndCrystalDamage(EntityDamageByEntityEvent e) {
      if (this.enabled()) {
         if (e.getDamager() instanceof EnderCrystal) {
            e.setCancelled(true);
         }

      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onExplosionDamage(EntityDamageEvent e) {
      if (this.enabled()) {
         EntityDamageEvent.DamageCause cause = e.getCause();
         if (cause == DamageCause.BLOCK_EXPLOSION || cause == DamageCause.ENTITY_EXPLOSION) {
            if (e instanceof EntityDamageByEntityEvent) {
               EntityDamageByEntityEvent edbe = (EntityDamageByEntityEvent)e;
               if (edbe.getDamager() instanceof WindCharge) {
                  return;
               }
            }

            Location loc = e.getEntity().getLocation();

            for(Location tracked : this.trackedExplosions) {
               if (tracked.getWorld() == loc.getWorld() && tracked.distanceSquared(loc) <= (double)225.0F) {
                  e.setCancelled(true);
                  return;
               }
            }

         }
      }
   }

   private void trackLocation(Location loc) {
      this.trackedExplosions.add(loc);
      AegisCore.get().getServer().getScheduler().runTaskLater(AegisCore.get(), () -> this.trackedExplosions.remove(loc), 3L);
   }
}
