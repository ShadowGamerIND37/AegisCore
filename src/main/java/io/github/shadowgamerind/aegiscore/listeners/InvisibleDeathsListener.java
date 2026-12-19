package io.github.shadowgamerind.aegiscore.listeners;

import java.util.Random;
import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffectType;

public class InvisibleDeathsListener implements Listener {
   private final Random random = new Random();

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent e) {
      if (AegisCore.get().getConfig().getBoolean("invisible-deaths")) {
         if (e.getEntity().getKiller() != null && e.getEntity().getKiller().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            String obfuscated = this.getObfuscatedName();
            String deathMessage = e.getDeathMessage();
            if (deathMessage != null) {
               e.setDeathMessage(deathMessage.replace(e.getEntity().getKiller().getName(), obfuscated));
            }
         }

      }
   }

   private String getObfuscatedName() {
      int len = 3 + this.random.nextInt(5);
      StringBuilder sb = new StringBuilder();
      sb.append("§k");

      for(int i = 0; i < len; ++i) {
         sb.append("X");
      }

      sb.append("§r");
      return sb.toString();
   }
}
