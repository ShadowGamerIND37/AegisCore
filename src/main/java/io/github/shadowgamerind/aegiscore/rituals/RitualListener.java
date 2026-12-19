package io.github.shadowgamerind.aegiscore.rituals;

import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public class RitualListener implements Listener {
   @EventHandler
   public void onCraft(CraftItemEvent e) {
      HumanEntity var3 = e.getWhoClicked();
      if (var3 instanceof Player player) {
         if (e.getRecipe() != null) {
            ItemStack result = e.getRecipe().getResult();
            if (result != null) {
               if (RitualManager.isRitualItem(result.getType())) {
                  if (e.isShiftClick()) {
                     player.sendMessage("§cYou cannot shift-click ritual crafts.");
                     e.setCancelled(true);
                  } else {
                     e.setCancelled(true);
                     e.setCurrentItem((ItemStack)null);
                     CraftingInventory inv = e.getInventory();

                     for(ItemStack item : inv.getMatrix()) {
                        if (item != null) {
                           item.setAmount(item.getAmount() - 1);
                        }
                     }

                     int time = RitualManager.getTime(result.getType());
                     RitualUtil.startRitual(player, result.clone(), time);
                  }
               }
            }
         }
      }
   }
}
