package dev.tgv.aegiscore.listeners;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public final class MaceShieldListener implements Listener {
   private final AegisCore plugin;

   public MaceShieldListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   private boolean isMace(ItemStack item) {
      return item != null && item.getType() == Material.MACE;
   }

   private boolean isSpear(ItemStack item) {
      return item != null && item.getType().getKey().getKey().contains("spear");
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCraft(CraftItemEvent event) {
      if (event.getRecipe().getResult().getType() == Material.MACE) {
         if (this.plugin.settings().bool("options.ban-mace")) {
            event.setCancelled(true);
            HumanEntity var5 = event.getWhoClicked();
            if (var5 instanceof Player) {
               Player p = (Player)var5;
               p.sendMessage(Text.c("&cMaces are banned on this server!"));
            }

         } else {
            if (this.plugin.settings().bool("options.mace-one-time-craft")) {
               if (this.plugin.settings().bool("state.mace-crafted")) {
                  event.setCancelled(true);
                  HumanEntity var3 = event.getWhoClicked();
                  if (var3 instanceof Player) {
                     Player p = (Player)var3;
                     p.sendMessage(Text.c("&cThe Mace has already been crafted!"));
                  }
               } else {
                  this.plugin.settings().setBool("state.mace-crafted", true);
               }
            }

         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPickup(PlayerAttemptPickupItemEvent event) {
      if (event.getItem().getItemStack().getType() == Material.MACE) {
         if (this.plugin.settings().bool("options.ban-mace")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.c("&cMaces are banned on this server!"));
         }

      }
   }

   public void purgeMaces() {
      if (this.plugin.settings().bool("options.ban-mace")) {
         for(Player player : this.plugin.getServer().getOnlinePlayers()) {
            if (player.getInventory().contains(Material.MACE)) {
               player.getInventory().remove(Material.MACE);
               player.sendMessage(Text.c("&cMaces are banned on this server!"));
            }
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageByEntityEvent event) {
      Entity var3 = event.getDamager();
      if (var3 instanceof Player attacker) {
         ItemStack var8 = attacker.getInventory().getItemInMainHand();
         if (this.isMace(var8) && this.plugin.settings().bool("options.ban-mace")) {
            event.setCancelled(true);
            attacker.getInventory().remove(Material.MACE);
            attacker.sendMessage(Text.c("&cMaces are banned on this server!"));
         } else {
            if (this.isMace(var8)) {
               if (attacker.hasCooldown(Material.MACE)) {
                  event.setCancelled(true);
                  return;
               }

               int cd = this.plugin.settings().getInt("numbers.mace-cooldown");
               if (cd > 0) {
                  attacker.setCooldown(Material.MACE, cd * 20);
               }
            }

            if (this.plugin.settings().bool("mace-damage-limiter.enabled")) {
               if (this.isMace(var8)) {
                  double cap = this.plugin.settings().getDouble("mace-damage-limiter.max-mace-damage");
                  if (event.getDamage() > cap) {
                     event.setDamage(cap);
                  }
               } else if (this.isSpear(var8)) {
                  double cap = this.plugin.settings().getDouble("mace-damage-limiter.max-spear-damage");
                  if (event.getDamage() > cap) {
                     event.setDamage(cap);
                  }
               }
            }

            Entity var5 = event.getEntity();
            if (var5 instanceof Player) {
               Player victim = (Player)var5;
               if (victim.isBlocking()) {
                  String weaponKey = var8 == null ? "" : var8.getType().getKey().getKey();
                  boolean axe = weaponKey.endsWith("_axe");
                  if (this.isMace(var8) && this.plugin.settings().bool("options.mace-stuns-shield") || axe) {
                     int ticks = (int)(this.plugin.settings().getDouble("numbers.shield-cooldown") * (double)20.0F);
                     if (ticks > 0) {
                        this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
                           if (victim.isOnline()) {
                              victim.setCooldown(Material.SHIELD, ticks);
                           }

                        }, 1L);
                     }
                  }
               }
            }

         }
      }
   }
}
