package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;

public class PotionLevelTwoBrewListener implements Listener {
   @EventHandler
   public void onBrew(BrewEvent event) {
      if (AegisCore.get().getConfig().getBoolean("level-2-potions-disabled")) {
         BrewerInventory inv = event.getContents();
         ItemStack ingredient = inv.getIngredient();
         if (ingredient != null) {
            if (ingredient.getType() == Material.GLOWSTONE_DUST) {
               event.setCancelled(true);
            }

         }
      }
   }
}
