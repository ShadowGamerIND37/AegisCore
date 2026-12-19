package io.github.shadowgamerind.aegiscore.listeners;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.inventory.ItemStack;

public class TridentCooldownListener implements Listener {
   @EventHandler
   public void onRiptide(PlayerRiptideEvent e) {
      if (AegisCore.get().getConfig().getBoolean("trident-cooldown", false)) {
         Player p = e.getPlayer();
         ItemStack item = p.getInventory().getItemInMainHand();
         if (item.getType() == Material.TRIDENT) {
            if (item.containsEnchantment(Enchantment.RIPTIDE)) {
               int cooldownSeconds = AegisCore.get().getConfig().getInt("trident-cooldown-seconds", 15);
               if (p.hasCooldown(Material.TRIDENT)) {
                  e.setCancelled(true);
                  p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 1.0F);
                  p.sendMessage("§cTrident is on cooldown!");
               } else {
                  p.setCooldown(Material.TRIDENT, 20 * cooldownSeconds);
               }
            }
         }
      }
   }

   public static void clearAllCooldowns() {
      for(Player player : AegisCore.get().getServer().getOnlinePlayers()) {
         player.setCooldown(Material.TRIDENT, 0);
      }

   }
}
