package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.persistence.PersistentDataType;

public class InstantRestockListener implements Listener {
   private final NamespacedKey KEY = new NamespacedKey(AegisCore.get(), "aegiscore_trades");

   @EventHandler
   public void onPlayerInteract(PlayerInteractEntityEvent e) {
      if (AegisCore.get().getConfig().getBoolean("instant-restock")) {
         Entity entity = e.getRightClicked();
         if (entity instanceof AbstractVillager) {
            AbstractVillager villager = (AbstractVillager)entity;
            if (!villager.getPersistentDataContainer().has(this.KEY, PersistentDataType.INTEGER_ARRAY)) {
               this.saveOriginalTrades(villager);
            }

            this.applyUnlimitedTrades(villager);
            Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.applyUnlimitedTrades(villager));
         }
      }
   }

   private void saveOriginalTrades(AbstractVillager villager) {
      int[] maxUses = villager.getRecipes().stream().mapToInt(MerchantRecipe::getMaxUses).toArray();
      villager.getPersistentDataContainer().set(this.KEY, PersistentDataType.INTEGER_ARRAY, maxUses);
   }

   private void applyUnlimitedTrades(AbstractVillager villager) {
      for(MerchantRecipe recipe : villager.getRecipes()) {
         recipe.setMaxUses(Integer.MAX_VALUE);
         recipe.setUses(0);
         recipe.setDemand(0);
         recipe.setPriceMultiplier(0.0F);
      }

   }
}
