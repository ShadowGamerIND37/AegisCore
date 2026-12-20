package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public final class ShieldToggleListener implements Listener {
   private final SMPUtils plugin;

   public ShieldToggleListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onInteract(PlayerInteractEvent event) {
      if (!this.plugin.settings().bool("shield.enabled")) {
         if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            ItemStack main = event.getPlayer().getInventory().getItemInMainHand();
            ItemStack off = event.getPlayer().getInventory().getItemInOffHand();
            if (main != null && main.getType() == Material.SHIELD || off != null && off.getType() == Material.SHIELD) {
               event.setCancelled(true);
               event.getPlayer().sendMessage(Text.c("&cShields are disabled on this server."));
            }

         }
      }
   }
}
