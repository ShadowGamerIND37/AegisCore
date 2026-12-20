package eu.fakemoon.smputils.recipes;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class CustomRecipe {
   private final String name;
   private final Material[] grid;
   private ItemStack result;

   public CustomRecipe(String name, Material[] grid, ItemStack result) {
      this.name = name;
      this.grid = new Material[9];

      for(int i = 0; i < 9; ++i) {
         this.grid[i] = grid != null && i < grid.length && grid[i] != null ? grid[i] : Material.AIR;
      }

      this.result = result;
   }

   public String name() {
      return this.name;
   }

   public Material[] grid() {
      return this.grid;
   }

   public ItemStack result() {
      return this.result;
   }

   public void setResult(ItemStack result) {
      this.result = result;
   }

   public boolean isValid() {
      if (this.result != null && !this.result.getType().isAir()) {
         for(Material m : this.grid) {
            if (m != null && !m.isAir()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
