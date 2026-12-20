package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;

public final class WorldControlsListener implements Listener {
   private final AegisCore plugin;

   public WorldControlsListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPlace(BlockPlaceEvent event) {
      if (!this.plugin.settings().bool("world.block-placing") && !event.getPlayer().hasPermission("aegiscore.admin")) {
         event.setCancelled(true);
         event.getPlayer().sendMessage(Text.c("&cBlock placing is disabled."));
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBreak(BlockBreakEvent event) {
      if (!this.plugin.settings().bool("world.block-breaking") && !event.getPlayer().hasPermission("aegiscore.admin")) {
         event.setCancelled(true);
         event.getPlayer().sendMessage(Text.c("&cBlock breaking is disabled."));
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onSpawn(CreatureSpawnEvent event) {
      if (!this.plugin.settings().bool("world.mob-spawning")) {
         switch (event.getSpawnReason()) {
            case NATURAL:
            case JOCKEY:
            case PATROL:
            case RAID:
            case VILLAGE_INVASION:
            case REINFORCEMENTS:
            case NETHER_PORTAL:
            case TRIAL_SPAWNER:
            case SPAWNER:
            case SLIME_SPLIT:
               event.setCancelled(true);
            default:
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onGrief(EntityChangeBlockEvent event) {
      if (!this.plugin.settings().bool("world.mob-griefing")) {
         if (!(event.getEntity() instanceof FallingBlock)) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onExplode(EntityExplodeEvent event) {
      if (!this.plugin.settings().bool("world.mob-griefing")) {
         event.blockList().clear();
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPickup(EntityPickupItemEvent event) {
      if (!this.plugin.settings().bool("world.mob-griefing") && !(event.getEntity() instanceof Player)) {
         event.setCancelled(true);
      }

   }
}
