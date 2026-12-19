package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import io.github.shadowgamerind.aegiscore.enchantlimits.EnchantLimitManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class EnchantLimitListener implements Listener {
   @EventHandler
   public void onPrepareAnvil(PrepareAnvilEvent event) {
      ItemStack result = event.getResult();
      if (result != null) {
         ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(result.clone());
         if (!this.areItemsEqual(limited, result)) {
            event.setResult(limited);
         }
      }

   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      HumanEntity var3 = event.getWhoClicked();
      if (var3 instanceof Player player) {
         ItemStack var9 = event.getCursor();
         ItemStack current = event.getCurrentItem();
         boolean changed = false;
         if (var9 != null && var9.getType() != Material.AIR) {
            ItemStack limitedCursor = EnchantLimitManager.get().applyLimitsToItem(var9.clone());
            if (!this.areItemsEqual(limitedCursor, var9)) {
               event.setCursor(limitedCursor);
               changed = true;
            }
         }

         if (current != null && current.getType() != Material.AIR) {
            ItemStack limitedCurrent = EnchantLimitManager.get().applyLimitsToItem(current.clone());
            if (!this.areItemsEqual(limitedCurrent, current)) {
               event.setCurrentItem(limitedCurrent);
               changed = true;
            }
         }

         if (changed) {
            player.updateInventory();
         }

         InventoryType invType = event.getInventory().getType();
         if ((invType == InventoryType.ENCHANTING || invType == InventoryType.ANVIL) && event.getSlotType() == SlotType.RESULT) {
            ItemStack result = event.getCurrentItem();
            if (result != null && result.getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(result.clone());
               if (!this.areItemsEqual(limited, result)) {
                  event.setCurrentItem(limited);
                  player.updateInventory();
               }
            }
         }

      }
   }

   @EventHandler
   public void onEntityPickupItem(EntityPickupItemEvent event) {
      if (event.getEntity() instanceof Player) {
         ItemStack item = event.getItem().getItemStack();
         ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
         if (!this.areItemsEqual(limited, item)) {
            event.getItem().setItemStack(limited);
         }
      }

   }

   @EventHandler
   public void onPlayerDropItem(PlayerDropItemEvent event) {
      ItemStack item = event.getItemDrop().getItemStack();
      ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
      if (!this.areItemsEqual(limited, item)) {
         event.getItemDrop().setItemStack(limited);
      }

   }

   @EventHandler
   public void onInventoryOpen(InventoryOpenEvent event) {
      if (event.getPlayer() instanceof Player) {
         Inventory inventory = event.getInventory();

         for(int i = 0; i < inventory.getSize(); ++i) {
            ItemStack item = inventory.getItem(i);
            if (item != null && item.getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
               if (!this.areItemsEqual(limited, item)) {
                  inventory.setItem(i, limited);
               }
            }
         }
      }

   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent event) {
      HumanEntity var3 = event.getPlayer();
      if (var3 instanceof Player player) {
         Inventory inventory = event.getInventory();

         for(int i = 0; i < inventory.getSize(); ++i) {
            ItemStack item = inventory.getItem(i);
            if (item != null && item.getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
               if (!this.areItemsEqual(limited, item)) {
                  inventory.setItem(i, limited);
               }
            }
         }

         this.checkPlayerInventory(player);
      }

   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent event) {
      ItemStack item = event.getItemInHand();
      ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
      if (!this.areItemsEqual(limited, item)) {
         event.getPlayer().getInventory().setItemInMainHand(limited);
         event.getPlayer().updateInventory();
      }

   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent event) {
      Player player = event.getPlayer();
      this.checkPlayerInventory(player);
   }

   @EventHandler
   public void onInventoryMoveItem(InventoryMoveItemEvent event) {
      ItemStack item = event.getItem();
      ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
      if (!this.areItemsEqual(limited, item)) {
         event.setItem(limited);
      }

   }

   @EventHandler
   public void onInventoryDrag(InventoryDragEvent event) {
      HumanEntity var3 = event.getWhoClicked();
      if (var3 instanceof Player player) {
         boolean var7 = false;

         for(ItemStack item : event.getNewItems().values()) {
            if (item != null && item.getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
               if (!this.areItemsEqual(limited, item)) {
                  var7 = true;
               }
            }
         }

         if (var7) {
            player.updateInventory();
            Bukkit.getScheduler().runTask(AegisCore.get(), () -> this.checkPlayerInventory(player));
         }

      }
   }

   private void checkPlayerInventory(Player player) {
      boolean changed = false;

      for(int i = 0; i < player.getInventory().getSize(); ++i) {
         ItemStack item = player.getInventory().getItem(i);
         if (item != null && item.getType() != Material.AIR) {
            ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
            if (!this.areItemsEqual(limited, item)) {
               player.getInventory().setItem(i, limited);
               changed = true;
            }
         }
      }

      ItemStack[] armor = player.getInventory().getArmorContents();

      for(int i = 0; i < armor.length; ++i) {
         if (armor[i] != null && armor[i].getType() != Material.AIR) {
            ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(armor[i].clone());
            if (!this.areItemsEqual(limited, armor[i])) {
               armor[i] = limited;
               changed = true;
            }
         }
      }

      player.getInventory().setArmorContents(armor);
      ItemStack offhand = player.getInventory().getItemInOffHand();
      if (offhand != null && offhand.getType() != Material.AIR) {
         ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(offhand.clone());
         if (!this.areItemsEqual(limited, offhand)) {
            player.getInventory().setItemInOffHand(limited);
            changed = true;
         }
      }

      for(int i = 0; i < player.getEnderChest().getSize(); ++i) {
         ItemStack item = player.getEnderChest().getItem(i);
         if (item != null && item.getType() != Material.AIR) {
            ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item.clone());
            if (!this.areItemsEqual(limited, item)) {
               player.getEnderChest().setItem(i, limited);
               changed = true;
            }
         }
      }

      if (changed) {
         player.updateInventory();
      }

   }

   private boolean areItemsEqual(ItemStack item1, ItemStack item2) {
      if (item1 == null && item2 == null) {
         return true;
      } else if (item1 != null && item2 != null) {
         if (item1.getType() != item2.getType()) {
            return false;
         } else if (!item1.hasItemMeta() && !item2.hasItemMeta()) {
            return true;
         } else if (item1.hasItemMeta() && item2.hasItemMeta()) {
            return item1.getEnchantments().equals(item2.getEnchantments());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
