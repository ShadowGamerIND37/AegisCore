package io.github.shadowgamerind.aegiscore.listeners;

import java.util.List;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class WardenHeartListener implements Listener {
   private static final NamespacedKey HEART_KEY = new NamespacedKey(AegisCore.get(), "warden_heart");
   private static final int MAX_HEARTS_PER_WARDEN = 1;

   @EventHandler
   public void onWardenDeath(EntityDeathEvent e) {
      if (e.getEntity() instanceof Warden) {
         if (AegisCore.get().getConfig().getBoolean("warden-heart")) {
            e.getDrops().removeIf((item) -> item != null && item.getType() == Material.NETHER_STAR);
            ItemStack heart = this.createWardenHeart();
            boolean alreadyHasHeart = false;

            for(ItemStack drop : e.getDrops()) {
               if (drop != null && isWardenHeart(drop)) {
                  alreadyHasHeart = true;
                  break;
               }
            }

            if (!alreadyHasHeart) {
               e.getDrops().add(heart);
            }

         }
      }
   }

   private ItemStack createWardenHeart() {
      ItemStack heart = new ItemStack(Material.NETHER_STAR);
      ItemMeta meta = heart.getItemMeta();
      meta.setDisplayName("§9Warden's Heart");
      meta.setLore(List.of("§7Beating heart of a warden", "§8§oCannot be used for crafting", "§aGrants Glowing effect while in inventory"));
      meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      meta.getPersistentDataContainer().set(HEART_KEY, PersistentDataType.BYTE, (byte)1);
      heart.setItemMeta(meta);
      return heart;
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent e) {
      this.startHeartChecker(e.getPlayer());
   }

   private void startHeartChecker(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            if (!player.isOnline()) {
               this.cancel();
            } else {
               boolean hasHeart = false;

               for(ItemStack item : player.getInventory().getContents()) {
                  if (item != null && WardenHeartListener.isWardenHeart(item)) {
                     hasHeart = true;
                     break;
                  }
               }

               if (!hasHeart) {
                  ItemStack offhand = player.getInventory().getItemInOffHand();
                  if (offhand != null && WardenHeartListener.isWardenHeart(offhand)) {
                     hasHeart = true;
                  }
               }

               if (!hasHeart) {
                  for(ItemStack armor : player.getInventory().getArmorContents()) {
                     if (armor != null && WardenHeartListener.isWardenHeart(armor)) {
                        hasHeart = true;
                        break;
                     }
                  }
               }

               if (hasHeart) {
                  player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, true, true));
               } else if (player.hasPotionEffect(PotionEffectType.GLOWING)) {
                  player.removePotionEffect(PotionEffectType.GLOWING);
               }

            }
         }
      }).runTaskTimer(AegisCore.get(), 0L, 20L);
   }

   public static boolean isWardenHeart(ItemStack item) {
      return item != null && item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer().has(HEART_KEY, PersistentDataType.BYTE) : false;
   }
}
