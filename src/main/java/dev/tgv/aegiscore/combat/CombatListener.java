package dev.tgv.aegiscore.combat;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.List;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.projectiles.ProjectileSource;

public final class CombatListener implements Listener {
   private static final List<String> BLOCKED_COMMANDS = List.of("tpa", "tpaccept", "home", "spawn", "tp", "ah", "shop", "rtp", "team home", "warp");
   private final AegisCore plugin;

   public CombatListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   private Player attacker(EntityDamageByEntityEvent event) {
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
      Entity var3 = event.getEntity();
      if (var3 instanceof Player victim) {
         Player attacker = this.attacker(event);
         if (attacker != null && !attacker.equals(victim)) {
            this.plugin.combat().tag(attacker, victim);
         }
      }
   }

   @EventHandler
   public void onContainer(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         if (this.plugin.settings().bool("combat.no-restock")) {
            Player player = event.getPlayer();
            if (this.plugin.combat().isTagged(player)) {
               Block block = event.getClickedBlock();
               if (block != null) {
                  boolean container = block.getState() instanceof Container || block.getType() == Material.ENDER_CHEST;
                  if (container) {
                     event.setCancelled(true);
                     player.sendMessage(Text.c("&cCombatLog &7- &cYou may not open containers whilst in combat!"));
                  }

               }
            }
         }
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      Player player = event.getPlayer();
      if (this.plugin.combat().isTagged(player)) {
         if (this.plugin.settings().bool("combat.kill-on-quit")) {
            player.setHealth((double)0.0F);
         }

         this.plugin.combat().clear(player);
      }
   }

   @EventHandler
   public void onCommand(PlayerCommandPreprocessEvent event) {
      if (this.plugin.settings().bool("combat.ban-commands")) {
         Player player = event.getPlayer();
         if (this.plugin.combat().isTagged(player)) {
            String raw = event.getMessage();
            if (raw.length() <= 1) {
               return;
            }

            String message = raw.toLowerCase(Locale.ROOT).substring(1).trim();
            int firstSpace = message.indexOf(' ');
            String cmdToken = firstSpace >= 0 ? message.substring(0, firstSpace) : message;
            int colon = cmdToken.indexOf(':');
            if (colon >= 0) {
               message = message.substring(colon + 1);
            }

            for(String blocked : BLOCKED_COMMANDS) {
               if (message.equals(blocked) || message.startsWith(blocked + " ")) {
                  event.setCancelled(true);
                  player.sendMessage(Text.c("&cCombatLog &7- &cYou may not use that command whilst in combat!"));
                  return;
               }
            }

         }
      }
   }
}
