package io.github.shadowgamerind.aegiscore.listeners;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.world.PortalCreateEvent;

public class DimensionControlListener implements Listener {
   private final Set<UUID> teleporting = new HashSet();

   private World getSpawnWorld() {
      return (World)Bukkit.getWorlds().get(0);
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPortalCreate(PortalCreateEvent event) {
      if (AegisCore.get().getConfig().getBoolean("nether-disabled") && event.getBlocks().stream().anyMatch((b) -> b.getType() == Material.NETHER_PORTAL)) {
         event.setCancelled(true);
      }

      if (AegisCore.get().getConfig().getBoolean("end-disabled") && event.getBlocks().stream().anyMatch((b) -> b.getType() == Material.END_PORTAL)) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEndPortalStep(PlayerInteractEvent event) {
      if (AegisCore.get().getConfig().getBoolean("end-disabled")) {
         if (event.getAction() == Action.PHYSICAL) {
            if (event.getClickedBlock() != null) {
               if (event.getClickedBlock().getType() == Material.END_PORTAL) {
                  event.setCancelled(true);
                  Player player = event.getPlayer();
                  player.setVelocity(player.getLocation().getDirection().multiply((double)-0.5F).setY(0.3));
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPortalUse(PlayerPortalEvent event) {
      Player player = event.getPlayer();
      World targetWorld = event.getTo().getWorld();
      if (targetWorld != null) {
         World.Environment env = targetWorld.getEnvironment();
         if (env == Environment.NETHER && AegisCore.get().getConfig().getBoolean("nether-disabled")) {
            event.setCancelled(true);
         } else if (env == Environment.THE_END && AegisCore.get().getConfig().getBoolean("end-disabled")) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      Location from = event.getFrom();
      Location to = event.getTo();
      if (to != null) {
         if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ()) {
            Player player = event.getPlayer();
            UUID uuid = player.getUniqueId();
            if (!this.teleporting.contains(uuid)) {
               World.Environment env = player.getWorld().getEnvironment();
               if (env == Environment.NETHER && AegisCore.get().getConfig().getBoolean("nether-disabled") || env == Environment.THE_END && AegisCore.get().getConfig().getBoolean("end-disabled")) {
                  this.teleporting.add(uuid);
                  player.teleport(this.getSpawnWorld().getSpawnLocation());
                  player.sendMessage("§cYou cannot be here! Teleported to spawn.");
                  Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> this.teleporting.remove(uuid), 20L);
               }

            }
         }
      }
   }
}
