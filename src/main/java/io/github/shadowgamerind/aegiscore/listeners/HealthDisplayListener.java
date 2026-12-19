package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class HealthDisplayListener implements Listener {
   private static final String OBJECTIVE_NAME = "aegiscoreHP";
   private static final String LEGACY_OBJECTIVE_NAME = "smputilsHP";

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      updateHealthDisplay();
   }

   public static void updateHealthDisplay() {
      Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
      unregisterIfPresent(scoreboard, LEGACY_OBJECTIVE_NAME);
      unregisterIfPresent(scoreboard, OBJECTIVE_NAME);

      if (AegisCore.get().getConfig().getBoolean("health-display")) {
         Objective objective = scoreboard.registerNewObjective(
               OBJECTIVE_NAME,
               Criteria.HEALTH,
               Component.text("❤", NamedTextColor.RED)
         );
         objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
      }
   }

   private static void unregisterIfPresent(Scoreboard scoreboard, String name) {
      Objective existing = scoreboard.getObjective(name);
      if (existing != null) {
         existing.unregister();
      }
   }
}
