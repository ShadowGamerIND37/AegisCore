package eu.fakemoon.smputils.listeners;

import eu.fakemoon.smputils.SMPUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public final class ConsumeListener implements Listener {
   private final SMPUtils plugin;

   public ConsumeListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onConsume(PlayerItemConsumeEvent event) {
      Material type = event.getItem().getType();
      if (type == Material.GOLDEN_APPLE || type == Material.ENCHANTED_GOLDEN_APPLE) {
         Player player = event.getPlayer();
         int seconds = type == Material.GOLDEN_APPLE ? this.plugin.settings().getInt("numbers.gap-cooldown") : this.plugin.settings().getInt("numbers.egap-cooldown");
         if (seconds > 0) {
            if (player.hasCooldown(type)) {
               event.setCancelled(true);
            } else {
               this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> player.setCooldown(type, seconds * 20), 2L);
            }
         }
      }
   }
}
