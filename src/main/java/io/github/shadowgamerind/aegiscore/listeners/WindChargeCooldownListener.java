package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class WindChargeCooldownListener implements Listener {
   @EventHandler
   public void onWindChargeUse(PlayerInteractEvent e) {
      if (e.hasItem()) {
         if (AegisCore.get().getConfig().getBoolean("windcharge-cooldown", false)) {
            Player p = e.getPlayer();
            ItemStack item = e.getItem();
            if (item != null) {
               if (item.getType() == Material.WIND_CHARGE) {
                  if (e.getAction().toString().contains("RIGHT_CLICK")) {
                     int cooldownSeconds = AegisCore.get().getConfig().getInt("windcharge-cooldown-seconds", 2);
                     if (p.hasCooldown(Material.WIND_CHARGE)) {
                        e.setCancelled(true);
                        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5F, 0.5F);
                     } else {
                        AegisCore.get().getServer().getScheduler().runTask(AegisCore.get(), () -> p.setCooldown(Material.WIND_CHARGE, 20 * cooldownSeconds));
                     }
                  }
               }
            }
         }
      }
   }

   public static void clearAllCooldowns() {
      for(Player player : AegisCore.get().getServer().getOnlinePlayers()) {
         player.setCooldown(Material.WIND_CHARGE, 0);
      }

   }
}
