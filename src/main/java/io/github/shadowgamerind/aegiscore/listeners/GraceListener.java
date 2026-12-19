package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class GraceListener implements Listener {
   private static boolean graceActive = false;
   private static int graceTimeLeft = 0;

   public static void startGrace(int seconds, BossBar bar) {
      graceActive = true;
      graceTimeLeft = seconds;
      Bukkit.getScheduler().runTaskTimer(AegisCore.get(), (task) -> {
         if (graceTimeLeft <= 0) {
            graceActive = false;
            bar.removeAll();
            Bukkit.broadcastMessage("§cGrace period has ended!");
            task.cancel();
         } else {
            double progress = (double)graceTimeLeft / (double)seconds;
            bar.setProgress(Math.max((double)0.0F, progress));
            --graceTimeLeft;
         }
      }, 0L, 20L);
   }

   @EventHandler
   public void onDamage(EntityDamageEvent e) {
      if (graceActive) {
         if (e.getEntity() instanceof Player) {
            e.setCancelled(true);
         }

      }
   }

   @EventHandler
   public void onPvP(EntityDamageByEntityEvent e) {
      if (graceActive) {
         if (e.getEntity() instanceof Player) {
            e.setCancelled(true);
         }

      }
   }
}
