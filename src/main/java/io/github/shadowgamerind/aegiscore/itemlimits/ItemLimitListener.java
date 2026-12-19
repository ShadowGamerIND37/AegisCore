package io.github.shadowgamerind.aegiscore.itemlimits;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class ItemLimitListener implements Listener {
   private final Map<UUID, Long> messageCooldown = new HashMap();
   private static final long MESSAGE_DELAY = 1500L;

   public ItemLimitListener(JavaPlugin plugin) {
      Bukkit.getScheduler().runTaskTimer(plugin, () -> {
         for(Player player : Bukkit.getOnlinePlayers()) {
            this.dropExcess(player);
         }

      }, 40L, 40L);
   }

   @EventHandler
   public void onPickup(PlayerAttemptPickupItemEvent e) {
      Player player = e.getPlayer();
      Item itemEntity = e.getItem();
      ItemStack stack = itemEntity.getItemStack();
      Integer limit = ItemLimitManager.getLimit(stack.getType());
      if (limit != null) {
         if (limit == 0) {
            e.setCancelled(true);
            String var9 = this.format(stack.getType());
            this.sendMessage(player, "§cThis item (§e" + var9 + "§c) is banned!");
         } else {
            int inInventory = this.count(player, stack.getType());
            int allowed = limit - inInventory;
            if (allowed <= 0) {
               e.setCancelled(true);
               String var10002 = this.format(stack.getType());
               this.sendMessage(player, "§cYou cannot pick up more §e" + var10002 + " §c(limit: " + limit + ")");
            } else if (stack.getAmount() > allowed) {
               e.setCancelled(true);
               ItemStack give = stack.clone();
               give.setAmount(allowed);
               int remainingBeforeInsert = give.getAmount();
               Map<Integer, ItemStack> leftovers = player.getInventory().addItem(give);
               int notInserted = leftovers.values().stream().mapToInt(ItemStack::getAmount).sum();
               int inserted = remainingBeforeInsert - notInserted;
               if (inserted > 0) {
                  int amountLeft = stack.getAmount() - inserted;
                  if (amountLeft <= 0) {
                     itemEntity.remove();
                  } else {
                     stack.setAmount(amountLeft);
                     itemEntity.setItemStack(stack);
                  }
                  this.sendMessage(player, "§eItem limit reached! §7Picked up " + inserted + ", rest remains dropped.");
               }
         }
      }
   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent e) {
      HumanEntity var3 = e.getPlayer();
      if (var3 instanceof Player player) {
         this.dropExcess(player);
      }

   }

   @EventHandler
   public void onJoin(PlayerJoinEvent e) {
      this.dropExcess(e.getPlayer());
   }

   private void dropExcess(Player player) {
      for(Material mat : ItemLimitManager.getAllLimits().keySet()) {
         Integer limit = ItemLimitManager.getLimit(mat);
         if (limit != null) {
            if (limit == 0) {
               this.dropAllOfItem(player, mat);
            } else {
               int total = this.count(player, mat);
               if (total > limit) {
                  int toDrop = total - limit;

                  for(ItemStack item : player.getInventory().getContents()) {
                     if (item != null && item.getType() == mat) {
                        int remove = Math.min(item.getAmount(), toDrop);
                        item.setAmount(item.getAmount() - remove);
                        toDrop -= remove;
                        player.getWorld().dropItemNaturally(player.getLocation(), new ItemStack(mat, remove));
                        if (toDrop <= 0) {
                           break;
                        }
                     }
                  }

                  String var10002 = this.format(mat);
                  this.sendMessage(player, "§cItem limit enforced! §7Dropped excess §e" + var10002 + "§7.");
               }
            }
         }
      }

   }

   private void dropAllOfItem(Player player, Material mat) {
      boolean hadItem = false;

      for(int i = 0; i < player.getInventory().getSize(); ++i) {
         ItemStack item = player.getInventory().getItem(i);
         if (item != null && item.getType() == mat) {
            hadItem = true;
            int amount = item.getAmount();
            player.getInventory().setItem(i, (ItemStack)null);
            player.getWorld().dropItemNaturally(player.getLocation(), new ItemStack(mat, amount));
         }
      }

      if (hadItem) {
         String var10002 = this.format(mat);
         this.sendMessage(player, "§cBanned item removed! §7Dropped all §e" + var10002 + "§7.");
      }

   }

   private int count(Player player, Material mat) {
      int count = 0;

      for(ItemStack item : player.getInventory().getContents()) {
         if (item != null && item.getType() == mat) {
            count += item.getAmount();
         }
      }

      return count;
   }

   private void sendMessage(Player player, String message) {
      long now = System.currentTimeMillis();
      long last = (Long)this.messageCooldown.getOrDefault(player.getUniqueId(), 0L);
      if (now - last >= 1500L) {
         this.messageCooldown.put(player.getUniqueId(), now);
         player.sendMessage(message);
      }
   }

   private String format(Material mat) {
      return mat.name().toLowerCase().replace("_", " ");
   }
}
