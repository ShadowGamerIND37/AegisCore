package dev.tgv.aegiscore.listeners;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import org.bukkit.Tag;
import org.bukkit.World.Environment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Villager;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.projectiles.ProjectileSource;

public final class ProtectionListener implements Listener {
   private final AegisCore plugin;

   public ProtectionListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   private Player playerAttacker(EntityDamageByEntityEvent event) {
      Entity var3 = event.getDamager();
      if (var3 instanceof Player p) {
         return p;
      } else {
         Entity var4 = event.getDamager();
         if (var4 instanceof Projectile proj) {
            ProjectileSource var7 = proj.getShooter();
            if (var7 instanceof Player shooter) {
               return shooter;
            }
         }

         return null;
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageByEntityEvent event) {
      if (event.getDamager() instanceof ExplosiveMinecart && this.plugin.settings().bool("options.ban-minecart")) {
         event.setCancelled(true);
      } else {
         Player attacker = this.playerAttacker(event);
         if (event.getEntity() instanceof Villager && attacker != null && this.plugin.settings().bool("options.ban-villager-killing")) {
            event.setCancelled(true);
            attacker.sendMessage(Text.c("&cKilling villagers is not allowed on this server!"));
         } else {
            Entity var4 = event.getEntity();
            if (var4 instanceof Player) {
               Player victim = (Player)var4;
               if (attacker != null && !attacker.equals(victim)) {
                  if (!this.plugin.settings().bool("options.pvp-ban")) {
                     event.setCancelled(true);
                     return;
                  }

                  if (this.plugin.settings().bool("options.naked-protection")) {
                     PlayerInventory inv = victim.getInventory();
                     boolean naked = this.isAir(inv.getHelmet()) && this.isAir(inv.getChestplate()) && this.isAir(inv.getLeggings()) && this.isAir(inv.getBoots());
                     if (naked) {
                        event.setCancelled(true);
                        attacker.sendMessage(Text.c("&cNaked killing is not allowed!"));
                     }
                  }

                  return;
               }
            }

         }
      }
   }

   private boolean isAir(ItemStack item) {
      return item == null || item.getType().isAir();
   }

   @EventHandler
   public void onExplode(EntityExplodeEvent event) {
      if (event.getEntity() instanceof ExplosiveMinecart && this.plugin.settings().bool("options.ban-minecart")) {
         event.setCancelled(true);
      }

   }

   @EventHandler
   public void onBed(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
         if (this.plugin.settings().bool("options.ban-bed-bombing")) {
            Environment env = event.getClickedBlock().getWorld().getEnvironment();
            boolean dangerous = env == Environment.NETHER || env == Environment.THE_END;
            if (dangerous && Tag.BEDS.isTagged(event.getClickedBlock().getType())) {
               event.setCancelled(true);
               event.getPlayer().sendMessage(Text.c("&cBed bombing is disabled!"));
            }

         }
      }
   }
}
