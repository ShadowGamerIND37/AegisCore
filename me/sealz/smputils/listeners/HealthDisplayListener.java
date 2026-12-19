package me.sealz.smputils.listeners;

import me.sealz.smputils.SMPUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class HealthDisplayListener implements Listener {
   private static final String OBJ = "smputilsHP";

   @EventHandler
   public void onJoin(PlayerJoinEvent e) {
      updateHealthDisplay();
   }

   public static void updateHealthDisplay() {
      boolean enabled = SMPUtils.get().getConfig().getBoolean("health-display");
      ConsoleCommandSender console = Bukkit.getConsoleSender();
      Bukkit.dispatchCommand(console, "minecraft:scoreboard objectives remove smputilsHP");
      if (enabled) {
         Bukkit.dispatchCommand(console, "minecraft:scoreboard objectives add smputilsHP health");
         Bukkit.dispatchCommand(console, "minecraft:scoreboard objectives modify smputilsHP displayname {\"text\":\"❤\",\"color\":\"red\"}");
         Bukkit.dispatchCommand(console, "minecraft:scoreboard objectives setdisplay below_name smputilsHP");
      }

   }
}
