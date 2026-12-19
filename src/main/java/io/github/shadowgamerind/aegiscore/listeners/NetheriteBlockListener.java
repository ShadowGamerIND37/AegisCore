package io.github.shadowgamerind.aegiscore.listeners;

import java.util.Set;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;

public class NetheriteBlockListener implements Listener {
   private static final Set<Material> ARMOR;
   private static final Set<Material> TOOLS;

   @EventHandler
   public void onCraft(PrepareItemCraftEvent event) {
      ItemStack result = event.getRecipe() == null ? null : event.getRecipe().getResult();
      if (result != null) {
         if (ARMOR.contains(result.getType()) && AegisCore.get().getConfig().getBoolean("netherite-armor-disabled")) {
            event.getInventory().setResult((ItemStack)null);
         }

         if (TOOLS.contains(result.getType()) && AegisCore.get().getConfig().getBoolean("netherite-tools-disabled")) {
            event.getInventory().setResult((ItemStack)null);
         }

      }
   }

   @EventHandler
   public void onSmithing(PrepareSmithingEvent event) {
      ItemStack result = event.getResult();
      if (result != null) {
         if (ARMOR.contains(result.getType()) && AegisCore.get().getConfig().getBoolean("netherite-armor-disabled")) {
            event.setResult((ItemStack)null);
         }

         if (TOOLS.contains(result.getType()) && AegisCore.get().getConfig().getBoolean("netherite-tools-disabled")) {
            event.setResult((ItemStack)null);
         }

      }
   }

   static {
      ARMOR = Set.of(Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS);
      TOOLS = Set.of(Material.NETHERITE_SWORD, Material.NETHERITE_PICKAXE, Material.NETHERITE_AXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_HOE);
   }
}
