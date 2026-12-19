package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.listeners.GraceListener;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SMPStartCommand implements CommandExecutor {
   private static final double MAX_BORDER_SIZE = 59_999_968.0;
   private static final int MAX_GRACE_SECONDS = 86_400;

   @Override
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (!sender.hasPermission("aegiscore.start")) {
         sender.sendMessage("§cYou don't have permission to start the SMP.");
         return true;
      }
      if (args.length != 3) {
         sender.sendMessage("§cUsage: /smpstart <borderSize> <timeToTravelSeconds> <graceSeconds>");
         return true;
      }

      final double borderSize;
      final int travelTime;
      final int graceSeconds;
      try {
         borderSize = Double.parseDouble(args[0]);
         travelTime = Integer.parseInt(args[1]);
         graceSeconds = Integer.parseInt(args[2]);
      } catch (NumberFormatException exception) {
         sender.sendMessage("§cBorder size and durations must be valid numbers.");
         return true;
      }

      if (!Double.isFinite(borderSize) || borderSize < 1 || borderSize > MAX_BORDER_SIZE) {
         sender.sendMessage("§cBorder size must be between 1 and " + (long)MAX_BORDER_SIZE + " blocks.");
         return true;
      }
      if (travelTime < 0) {
         sender.sendMessage("§cBorder travel time cannot be negative.");
         return true;
      }
      if (graceSeconds < 1 || graceSeconds > MAX_GRACE_SECONDS) {
         sender.sendMessage("§cGrace duration must be between 1 and 86400 seconds.");
         return true;
      }

      if (Bukkit.getWorlds().isEmpty()) {
         sender.sendMessage("§cNo worlds are loaded, so the SMP cannot be started.");
         return true;
      }
      World world = Bukkit.getWorlds().get(0);
      world.getWorldBorder().setCenter(world.getSpawnLocation());
      world.getWorldBorder().setSize(borderSize, travelTime);

      BossBar bossBar = Bukkit.createBossBar("§aGrace period", BarColor.GREEN, BarStyle.SOLID);
      for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
         bossBar.addPlayer(onlinePlayer);
      }
      GraceListener.startGrace(graceSeconds, bossBar);

      int minutes = Math.max(1, (graceSeconds + 59) / 60);
      Bukkit.getOnlinePlayers().forEach(player -> {
         player.sendTitle("§aGRACE", "§f(" + minutes + " minute" + (minutes == 1 ? "" : "s") + ")", 10, 60, 10);
         player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.MASTER, 1.0F, 1.0F);
      });
      Bukkit.broadcastMessage("§aGrace period has begun!");
      return true;
   }
}
