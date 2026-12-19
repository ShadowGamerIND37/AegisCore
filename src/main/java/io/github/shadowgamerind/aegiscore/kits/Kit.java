package io.github.shadowgamerind.aegiscore.kits;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class Kit {
   private final String name;
   private final Map<Integer, ItemStack> items;
   private boolean firstJoin;
   private boolean oneTimeUse;
   private boolean requiresPermission;
   private int cooldown;

   public Kit(String name) {
      this.name = name.toLowerCase();
      this.items = new HashMap();
      this.firstJoin = false;
      this.oneTimeUse = false;
      this.requiresPermission = false;
      this.cooldown = 0;
   }

   public void setItem(int slot, ItemStack item) {
      if (item != null && item.getType() != Material.AIR) {
         this.items.put(slot, item.clone());
      } else {
         this.items.remove(slot);
      }

   }

   public void setFromInventory(PlayerInventory inv) {
      this.items.clear();

      for(int i = 0; i < 36; ++i) {
         ItemStack item = inv.getItem(i);
         if (item != null && item.getType() != Material.AIR) {
            this.items.put(i, item.clone());
         }
      }

      if (inv.getHelmet() != null && inv.getHelmet().getType() != Material.AIR) {
         this.items.put(100, inv.getHelmet().clone());
      }

      if (inv.getChestplate() != null && inv.getChestplate().getType() != Material.AIR) {
         this.items.put(101, inv.getChestplate().clone());
      }

      if (inv.getLeggings() != null && inv.getLeggings().getType() != Material.AIR) {
         this.items.put(102, inv.getLeggings().clone());
      }

      if (inv.getBoots() != null && inv.getBoots().getType() != Material.AIR) {
         this.items.put(103, inv.getBoots().clone());
      }

      if (inv.getItemInOffHand() != null && inv.getItemInOffHand().getType() != Material.AIR) {
         this.items.put(106, inv.getItemInOffHand().clone());
      }

   }

   public String getName() {
      return this.name;
   }

   public Map<Integer, ItemStack> getItems() {
      return new HashMap(this.items);
   }

   public boolean isFirstJoin() {
      return this.firstJoin;
   }

   public void setFirstJoin(boolean firstJoin) {
      this.firstJoin = firstJoin;
   }

   public boolean isOneTimeUse() {
      return this.oneTimeUse;
   }

   public void setOneTimeUse(boolean oneTimeUse) {
      this.oneTimeUse = oneTimeUse;
   }

   public boolean requiresPermission() {
      return this.requiresPermission;
   }

   public void setRequiresPermission(boolean requiresPermission) {
      this.requiresPermission = requiresPermission;
   }

   public String getPermission() {
      return "aegiscore.kit." + this.name.toLowerCase();
   }

   public int getCooldown() {
      return this.cooldown;
   }

   public void setCooldown(int cooldown) {
      this.cooldown = cooldown;
   }

   public void clearItems() {
      this.items.clear();
   }

   public boolean hasItemInSlot(int slot) {
      return this.items.containsKey(slot);
   }

   public ItemStack getItemInSlot(int slot) {
      return (ItemStack)this.items.get(slot);
   }
}
