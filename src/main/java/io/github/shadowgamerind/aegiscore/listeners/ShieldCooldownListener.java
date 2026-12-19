package io.github.shadowgamerind.aegiscore.listeners;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class ShieldCooldownListener implements Listener {
   private final Map<UUID, Integer> pendingCooldowns = new HashMap();

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onAxeHit(EntityDamageByEntityEvent e) {
      if (AegisCore.get().getConfig().getBoolean("shield-cooldown", false)) {
         Entity var3 = e.getEntity();
         if (var3 instanceof Player) {
            final Player victim = (Player)var3;
            Entity var4 = e.getDamager();
            if (var4 instanceof LivingEntity) {
               LivingEntity attacker = (LivingEntity)var4;
               boolean var10 = false;
               if (attacker instanceof Player) {
                  ItemStack weapon = ((Player)attacker).getInventory().getItemInMainHand();
                  var10 = this.isAxe(weapon.getType());
               } else if (attacker instanceof PiglinBrute) {
                  var10 = true;
               } else {
                  ItemStack weapon = attacker.getEquipment() != null ? attacker.getEquipment().getItemInMainHand() : new ItemStack(Material.AIR);
                  var10 = this.isAxe(weapon.getType());
               }

               if (var10) {
                  if (victim.isBlocking()) {
                     ItemStack shield = victim.getInventory().getItemInMainHand();
                     if (shield.getType() != Material.SHIELD) {
                        shield = victim.getInventory().getItemInOffHand();
                        if (shield.getType() != Material.SHIELD) {
                           return;
                        }
                     }

                     int cooldownSeconds = AegisCore.get().getConfig().getInt("shield-cooldown-seconds", 5);
                     final int customTicks = cooldownSeconds * 20;
                     final UUID victimId = victim.getUniqueId();
                     this.pendingCooldowns.put(victimId, customTicks);
                     (new BukkitRunnable() {
                        int attempts = 0;
                        final int maxAttempts = 10;

                        public void run() {
                           ++this.attempts;
                           victim.setCooldown(Material.SHIELD, customTicks);
                           int currentCooldown = victim.getCooldown(Material.SHIELD);
                           if (currentCooldown == customTicks || this.attempts >= 10) {
                              if (this.attempts > 1) {
                                 System.out.println("[ShieldCooldown] Took " + this.attempts + " attempts to set cooldown");
                              }

                              victim.playSound(victim.getLocation(), Sound.ITEM_SHIELD_BREAK, 1.0F, 0.8F);
                              ShieldCooldownListener.this.pendingCooldowns.remove(victimId);
                              this.cancel();
                           }

                        }
                     }).runTaskTimer(AegisCore.get(), 1L, 1L);
                  }
               }
            }
         }
      }
   }

   private boolean isAxe(Material material) {
      return material == Material.WOODEN_AXE || material == Material.STONE_AXE || material == Material.IRON_AXE || material == Material.GOLDEN_AXE || material == Material.DIAMOND_AXE || material == Material.NETHERITE_AXE;
   }

   public static void clearAllCooldowns() {
      for(Player player : Bukkit.getOnlinePlayers()) {
         player.setCooldown(Material.SHIELD, 0);
      }

   }
}
