package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class AntiMinimap implements Listener {
   private final SMPUtils plugin;

   public AntiMinimap(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      if (this.plugin.settings().bool("anti-minimap.enabled")) {
         this.sendSignals(event.getPlayer());
      }
   }

   public void sendSignals(Player player) {
      this.send(player, "§f§a§i§r§x§a§e§r§o");
      if (this.plugin.settings().bool("anti-minimap.no-minimap")) {
         this.send(player, "§n§o§m§i§n§i§m§a§p");
      }

      if (this.plugin.settings().bool("anti-minimap.no-radar-players")) {
         this.send(player, "§x§a§e§r§o§r§a§d§a§r§n§o§p§l§a§y§e§r§s");
      }

      if (this.plugin.settings().bool("anti-minimap.no-radar-mobs")) {
         this.send(player, "§x§a§e§r§o§r§a§d§a§r§n§o§m§o§b§s");
      }

      if (this.plugin.settings().bool("anti-minimap.no-nether-radar")) {
         this.send(player, "§x§a§e§r§o§w§m§n§e§t§h§e§r§i§s§f§a§i§r");
      }

      if (this.plugin.settings().bool("anti-minimap.no-waypoints")) {
         this.send(player, "§x§a§e§r§o§w§a§y§p§t§s§n§o§t§a§l§l§o§w§e§d");
      }

      if (this.plugin.settings().bool("anti-minimap.announce-to-player")) {
         player.sendMessage(Text.c("&7(anti-minimap signals sent)"));
      }

   }

   private void send(Player player, String signal) {
      player.sendMessage(Component.text(signal));
   }
}
