package eu.fakemoon.smputils.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class Items {
   private final ItemStack stack;

   private Items(Material material, int amount) {
      this.stack = new ItemStack(material, amount);
   }

   public static Items of(Material material) {
      return new Items(material, 1);
   }

   public static Items of(Material material, int amount) {
      return new Items(material, amount);
   }

   public static ItemStack pane() {
      return of(Material.GRAY_STAINED_GLASS_PANE).name("&l").build();
   }

   public static ItemStack pane(Material glass) {
      return of(glass).name("&l").build();
   }

   public Items name(String legacy) {
      ItemMeta meta = this.stack.getItemMeta();
      if (meta != null) {
         meta.displayName(Text.c(legacy));
         this.stack.setItemMeta(meta);
      }

      return this;
   }

   public Items lore(String... lines) {
      return this.lore(Arrays.asList(lines));
   }

   public Items lore(List<String> lines) {
      ItemMeta meta = this.stack.getItemMeta();
      if (meta != null) {
         List<Component> lore = new ArrayList(lines.size());

         for(String line : lines) {
            lore.add(Text.c(line));
         }

         meta.lore(lore);
         this.stack.setItemMeta(meta);
      }

      return this;
   }

   public Items amount(int amount) {
      this.stack.setAmount(amount);
      return this;
   }

   public ItemStack build() {
      return this.stack;
   }
}
