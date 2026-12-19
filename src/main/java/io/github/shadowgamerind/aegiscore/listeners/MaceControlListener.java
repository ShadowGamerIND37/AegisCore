package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class MaceControlListener implements Listener {
   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onMaceAttack(EntityDamageByEntityEvent e) {
      Entity var3 = e.getDamager();
      if (var3 instanceof Player p) {
         if (p.getInventory().getItemInMainHand().getType() == Material.MACE) {
            if (AegisCore.get().getConfig().getBoolean("mace-ban")) {
               e.setCancelled(true);
               p.sendActionBar(Component.text("Maces are banned", NamedTextColor.RED));
            } else if (e.getEntity() instanceof Player) {
               if (AegisCore.get().getConfig().getBoolean("mace-cooldown")) {
                  int cooldownSeconds = AegisCore.get().getConfig().getInt("mace-cooldown-seconds", 15);
                  if (p.hasCooldown(Material.MACE)) {
                     e.setCancelled(true);
                     p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 1.0F);
                  } else {
                     p.setCooldown(Material.MACE, 20 * cooldownSeconds);
                  }
               }
            }
         }
      }
   }

   public static void clearAllCooldowns() {
      for(Player player : AegisCore.get().getServer().getOnlinePlayers()) {
         player.setCooldown(Material.MACE, 0);
      }

   }
}
