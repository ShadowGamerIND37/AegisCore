package io.github.shadowgamerind.aegiscore.listeners;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class EnchantedAppleCooldownListener implements Listener {
   private final Map<UUID, Long> cooldowns = new HashMap();

   @EventHandler
   public void onPlayerEat(PlayerItemConsumeEvent event) {
      if (AegisCore.get().getConfig().getBoolean("enchanted-apple-cooldown")) {
         ItemStack item = event.getItem();
         if (item != null && item.getType() == Material.ENCHANTED_GOLDEN_APPLE) {
            final Player player = event.getPlayer();
            final UUID playerId = player.getUniqueId();
            int cooldownSeconds = AegisCore.get().getConfig().getInt("enchanted-apple-cooldown-time", 30);
            int cooldownTicks = cooldownSeconds * 20;
            long cooldownMillis = (long)cooldownSeconds * 1000L;
            long currentTime = System.currentTimeMillis();
            if (this.cooldowns.containsKey(playerId)) {
               long lastEatTime = (Long)this.cooldowns.get(playerId);
               long timeLeft = lastEatTime + cooldownMillis - currentTime;
               if (timeLeft > 0L) {
                  event.setCancelled(true);
                  int secondsLeft = (int)Math.ceil((double)timeLeft / (double)1000.0F);
                  player.sendMessage("§cYou must wait §e" + secondsLeft + "§c seconds before eating another enchanted golden apple!");
                  return;
               }
            }

            player.setCooldown(Material.ENCHANTED_GOLDEN_APPLE, cooldownTicks);
            this.cooldowns.put(playerId, currentTime);
            (new BukkitRunnable() {
               public void run() {
                  EnchantedAppleCooldownListener.this.cooldowns.remove(playerId);
                  player.setCooldown(Material.ENCHANTED_GOLDEN_APPLE, 0);
               }
            }).runTaskLater(AegisCore.get(), (long)cooldownTicks);
         }
      }
   }

   public static void clearAllCooldowns() {
      for(Player player : AegisCore.get().getServer().getOnlinePlayers()) {
         player.setCooldown(Material.ENCHANTED_GOLDEN_APPLE, 0);
      }

   }
}
