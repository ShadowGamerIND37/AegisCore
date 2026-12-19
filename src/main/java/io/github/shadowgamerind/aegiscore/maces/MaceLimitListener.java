package io.github.shadowgamerind.aegiscore.maces;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class MaceLimitListener implements Listener {
   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onCraft(CraftItemEvent e) {
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player player) {
         ItemStack result = e.getRecipe().getResult();
         if (result.getType() == Material.MACE) {
            if (AegisCore.get().getConfig().getBoolean("mace-ban")) {
               e.setCancelled(true);
               player.sendMessage("§c§lMaces are banned on this server!");
            } else if (MaceManager.get().isLimitEnabled()) {
               if (MaceManager.get().isAtLimit()) {
                  e.setCancelled(true);
                  player.sendMessage("§c§lMace limit reached! §r§c(" + MaceManager.get().getStatusSummary() + ")");
               } else {
                  Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> MaceManager.get().rebuildOwners(), 1L);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onInventoryClick(InventoryClickEvent e) {
      if (e.getWhoClicked() instanceof Player) {
         ItemStack cursor = e.getCursor();
         ItemStack current = e.getCurrentItem();
         boolean maceInvolved = cursor != null && cursor.getType() == Material.MACE || current != null && current.getType() == Material.MACE;
         if (maceInvolved) {
            Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> MaceManager.get().rebuildOwners(), 1L);
         }
      }
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent e) {
      Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> MaceManager.get().rebuildOwners(), 20L);
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent e) {
      Bukkit.getScheduler().runTaskLater(AegisCore.get(), () -> MaceManager.get().rebuildOwners(), 5L);
   }
}
