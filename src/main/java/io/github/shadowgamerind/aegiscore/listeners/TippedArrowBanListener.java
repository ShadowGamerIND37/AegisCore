package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;

public class TippedArrowBanListener implements Listener {
   private boolean isBanned() {
      return AegisCore.get().getConfig().getBoolean("tipped-arrow-ban");
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onBowShoot(EntityShootBowEvent event) {
      if (this.isBanned()) {
         if (event.getEntity() instanceof Player) {
            ItemStack arrow = event.getConsumable();
            if (arrow != null) {
               if (arrow.getType() == Material.TIPPED_ARROW || arrow.getType() == Material.SPECTRAL_ARROW) {
                  event.setCancelled(true);
               }

            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPickup(EntityPickupItemEvent event) {
      if (this.isBanned()) {
         if (event.getEntity() instanceof Player) {
            ItemStack item = event.getItem().getItemStack();
            if (item.getType() == Material.TIPPED_ARROW || item.getType() == Material.SPECTRAL_ARROW) {
               event.setCancelled(true);
            }

         }
      }
   }
}
