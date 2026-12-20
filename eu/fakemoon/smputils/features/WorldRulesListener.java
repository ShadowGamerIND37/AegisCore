package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.projectiles.ProjectileSource;

public final class WorldRulesListener implements Listener {
   private final SMPUtils plugin;

   public WorldRulesListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPlace(BlockPlaceEvent event) {
      Block block = event.getBlockPlaced();
      if (block.getType() == Material.COBWEB) {
         if (this.plugin.settings().bool("new-features.cobweb-decay")) {
            int seconds = Math.max(1, this.plugin.settings().getInt("new-features.cobweb-decay-seconds"));
            this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
               if (block.getType() == Material.COBWEB) {
                  block.setType(Material.AIR);
                  block.getWorld().spawnParticle(Particle.CLOUD, block.getLocation().add((double)0.5F, (double)0.5F, (double)0.5F), 6, 0.2, 0.2, 0.2, 0.01);
               }

            }, (long)seconds * 20L);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onFireSpread(BlockSpreadEvent event) {
      if (event.getSource().getType() == Material.FIRE) {
         if (this.plugin.settings().bool("new-features.disable-fire-spread")) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBurn(BlockBurnEvent event) {
      if (this.plugin.settings().bool("new-features.disable-fire-spread")) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onSpawn(CreatureSpawnEvent event) {
      if (event.getEntityType() == EntityType.PHANTOM) {
         if (event.getSpawnReason() == SpawnReason.NATURAL) {
            if (this.plugin.settings().bool("new-features.disable-phantoms")) {
               event.setCancelled(true);
            }

         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPearlLaunch(ProjectileLaunchEvent event) {
      Projectile var3 = event.getEntity();
      if (var3 instanceof EnderPearl pearl) {
         if (this.plugin.settings().bool("new-features.ban-stasis-chamber")) {
            this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
               if (pearl.isValid() && !pearl.isDead()) {
                  ProjectileSource patt0$temp = pearl.getShooter();
                  if (patt0$temp instanceof Player) {
                     Player shooter = (Player)patt0$temp;
                     shooter.sendMessage(Text.c("&cStasis chambers are disabled on this server."));
                  }

                  pearl.remove();
               }

            }, 200L);
         }
      }
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent event) {
      if (this.plugin.settings().bool("new-features.inventory-rollback")) {
         this.plugin.rollbacks().snapshot(event.getEntity());
      }

   }
}
