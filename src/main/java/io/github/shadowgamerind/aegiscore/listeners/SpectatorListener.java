package io.github.shadowgamerind.aegiscore.listeners;

import java.util.ArrayList;
import java.util.List;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class SpectatorListener implements Listener {
   private static SpectatorListener instance;
   private final List<Player> spectators = new ArrayList();

   public SpectatorListener() {
      instance = this;
   }

   public static SpectatorListener getInstance() {
      return instance;
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (AegisCore.get().getConfig().getBoolean("spectator-on-death")) {
         final Player player = event.getEntity();
         (new BukkitRunnable() {
            public void run() {
               player.setGameMode(GameMode.SPECTATOR);
               SpectatorListener.this.spectators.add(player);
               player.sendTitle("§cYou Died", "", 0, 60, 0);
            }
         }).runTaskLater(AegisCore.get(), 1L);
      }
   }

   public void respawnAll() {
      World spawn = (World)Bukkit.getWorlds().get(0);

      for(Player player : this.spectators) {
         if (player.isOnline()) {
            player.setGameMode(GameMode.SURVIVAL);
            player.teleport(spawn.getSpawnLocation());
         }
      }

      this.spectators.clear();
   }

   public static void respawnAllSpectators() {
      if (instance != null) {
         instance.respawnAll();
      }

   }
}
