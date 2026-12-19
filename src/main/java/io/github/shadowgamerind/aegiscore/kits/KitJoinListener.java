package io.github.shadowgamerind.aegiscore.kits;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class KitJoinListener implements Listener {
   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent e) {
      Player player = e.getPlayer();
      if (!player.hasPlayedBefore()) {
         Kit firstJoinKit = KitManager.get().getFirstJoinKit();
         if (firstJoinKit != null) {
            KitManager.get().applyKitToPlayer(player, firstJoinKit);
         }
      }

   }
}
