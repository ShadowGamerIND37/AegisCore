package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;

public final class GraceListener implements Listener {
   private static boolean graceActive;
   private static int graceTimeLeft;
   private static BukkitTask graceTask;
   private static BossBar activeBar;

   public static void startGrace(int seconds, BossBar bar) {
      if (seconds < 1) {
         throw new IllegalArgumentException("Grace period must be at least one second.");
      }
      if (graceTask != null) {
         graceTask.cancel();
      }
      if (activeBar != null) {
         activeBar.removeAll();
      }

      graceActive = true;
      graceTimeLeft = seconds;
      activeBar = bar;
      graceTask = Bukkit.getScheduler().runTaskTimer(AegisCore.get(), () -> {
         if (!graceActive || graceTimeLeft <= 0) {
            BukkitTask endingTask = graceTask;
            endGrace();
            Bukkit.broadcastMessage("§cGrace period has ended!");
            if (endingTask != null) {
               endingTask.cancel();
            }
            return;
         }
         if (activeBar != null) {
            activeBar.setProgress(Math.min(1.0, Math.max(0.0, (double)graceTimeLeft / seconds)));
         }
         graceTimeLeft--;
      }, 0L, 20L);
   }

   public static void stopGrace() {
      if (graceTask != null) {
         graceTask.cancel();
      }
      endGrace();
   }

   private static void endGrace() {
      graceActive = false;
      graceTimeLeft = 0;
      if (activeBar != null) {
         activeBar.removeAll();
         activeBar = null;
      }
      graceTask = null;
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent event) {
      if (graceActive && activeBar != null) {
         activeBar.addPlayer(event.getPlayer());
      }
   }

   @EventHandler
   public void onDamage(EntityDamageEvent event) {
      if (graceActive && event.getEntity() instanceof Player) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onPvP(EntityDamageByEntityEvent event) {
      if (graceActive && event.getEntity() instanceof Player) {
         event.setCancelled(true);
      }
   }
}
