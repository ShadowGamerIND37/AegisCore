package eu.fakemoon.smputils.kits;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class Kit {
   private final String name;
   private final List<ItemStack> items;
   private int cooldownSeconds;
   private Material icon;

   public Kit(String name, List<ItemStack> items, int cooldownSeconds, Material icon) {
      this.name = name;
      this.items = new ArrayList(items);
      this.cooldownSeconds = cooldownSeconds;
      this.icon = icon == null ? Material.CHEST : icon;
   }

   public String name() {
      return this.name;
   }

   public List<ItemStack> items() {
      return this.items;
   }

   public void setItems(List<ItemStack> newItems) {
      this.items.clear();
      this.items.addAll(newItems);
   }

   public int cooldownSeconds() {
      return this.cooldownSeconds;
   }

   public void setCooldownSeconds(int cooldownSeconds) {
      this.cooldownSeconds = Math.max(0, cooldownSeconds);
   }

   public Material icon() {
      return this.icon;
   }

   public void setIcon(Material icon) {
      this.icon = icon;
   }
}
