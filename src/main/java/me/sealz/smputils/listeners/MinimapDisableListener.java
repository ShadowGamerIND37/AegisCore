package me.sealz.smputils.listeners;

import me.sealz.smputils.SMPUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class MinimapDisableListener implements Listener {
   private static boolean isEnabled = false;
   private static final String[] DISABLE_MESSAGES = new String[]{"§n§o§m§i§n§i§m§a§p", "§r§e§s§e§t§x§a§e§r§e§o"};

   public static void setEnabled(boolean enabled) {
      isEnabled = enabled;
      if (enabled) {
         Bukkit.getScheduler().runTask(SMPUtils.get(), () -> {
            for(Player player : Bukkit.getOnlinePlayers()) {
               sendDisableMessages(player);
            }

         });
      }

   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent event) {
      if (isEnabled) {
         Bukkit.getScheduler().runTaskLater(SMPUtils.get(), () -> sendDisableMessages(event.getPlayer()), 20L);
      }
   }

   @EventHandler
   public void onPlayerRespawn(PlayerRespawnEvent event) {
      if (isEnabled) {
         Bukkit.getScheduler().runTaskLater(SMPUtils.get(), () -> sendDisableMessages(event.getPlayer()), 20L);
      }
   }

   private static void sendDisableMessages(Player player) {
      if (player.isOnline()) {
         for(String message : DISABLE_MESSAGES) {
            ConsoleCommandSender var10000 = Bukkit.getConsoleSender();
            String var10001 = player.getName();
            Bukkit.dispatchCommand(var10000, "tellraw " + var10001 + " " + formatJsonMessage(message));
         }

      }
   }

   private static String formatJsonMessage(String text) {
      return "{\"text\":\"" + text + "\"}";
   }

   private static void sendDisableMessagesSimple(Player player) {
      if (player.isOnline()) {
         player.sendMessage(DISABLE_MESSAGES[0]);
         player.sendMessage(DISABLE_MESSAGES[1]);
      }
   }
}
