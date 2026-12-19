package io.github.shadowgamerind.aegiscore.rituals;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public final class RitualListener implements Listener {
   @EventHandler
   public void onCraft(CraftItemEvent event) {
      if (!(event.getWhoClicked() instanceof Player player) || event.getRecipe() == null) {
         return;
      }

      ItemStack result = event.getRecipe().getResult();
      if (result == null || !RitualManager.isRitualItem(result.getType())) {
         return;
      }
      if (event.isShiftClick()) {
         player.sendMessage("§cYou cannot shift-click ritual crafts.");
         event.setCancelled(true);
         return;
      }

      int seconds = RitualManager.getTime(result.getType());
      if (!RitualUtil.startRitual(player, result, seconds)) {
         player.sendMessage("§cCould not start the ritual; no ingredients were consumed.");
         event.setCancelled(true);
         return;
      }

      event.setCancelled(true);
      event.setCurrentItem(null);
      CraftingInventory inventory = event.getInventory();
      if (player.getGameMode() == GameMode.CREATIVE) {
         return;
      }

      ItemStack[] matrix = inventory.getMatrix();
      for (int slot = 0; slot < matrix.length; slot++) {
         ItemStack ingredient = matrix[slot];
         if (ingredient == null || ingredient.getType().isAir()) {
            continue;
         }
         if (ingredient.getAmount() <= 1) {
            matrix[slot] = null;
         } else {
            ingredient.setAmount(ingredient.getAmount() - 1);
         }
      }
      inventory.setMatrix(matrix);
   }
}
