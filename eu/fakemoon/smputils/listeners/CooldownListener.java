package eu.fakemoon.smputils.listeners;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class CooldownListener implements Listener {
   private final SMPUtils plugin;

   public CooldownListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   private boolean rightClick(Action action) {
      return action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK;
   }

   @EventHandler
   public void onInteract(PlayerInteractEvent event) {
      if (event.getHand() == EquipmentSlot.HAND && this.rightClick(event.getAction())) {
         Player player = event.getPlayer();
         ItemStack item = event.getItem();
         if (item != null) {
            Material type = item.getType();
            if (type == Material.ENDER_PEARL) {
               if (this.plugin.settings().bool("options.ban-pearl")) {
                  event.setCancelled(true);
                  player.sendMessage(Text.c("&cUsing ender pearls is not allowed!"));
                  return;
               }

               this.scheduleCooldown(player, Material.ENDER_PEARL, this.plugin.settings().getInt("numbers.pearl-cooldown") * 20);
            } else if (type == Material.WIND_CHARGE) {
               int ticks = (int)Math.round(this.plugin.settings().getDouble("numbers.windcharge-cooldown") * (double)20.0F);
               this.scheduleCooldown(player, Material.WIND_CHARGE, ticks);
            } else if (type.getKey().getKey().contains("spear")) {
               this.scheduleCooldown(player, type, this.plugin.settings().getInt("numbers.lunge-swap-cooldown") * 20);
            }

         }
      }
   }

   private void scheduleCooldown(Player player, Material material, int ticks) {
      if (ticks > 0 && !player.hasCooldown(material)) {
         this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            if (player.isOnline()) {
               player.setCooldown(material, ticks);
            }

         }, 2L);
      }
   }

   @EventHandler
   public void onTeleport(PlayerTeleportEvent event) {
      if (event.getCause() == TeleportCause.ENDER_PEARL && this.plugin.settings().bool("options.lifesteal-pearl")) {
         event.setCancelled(true);
         event.getPlayer().sendMessage(Text.c("&cUsing ender pearls is not allowed!"));
      }

   }
}
