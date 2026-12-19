package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.listeners.GraceListener;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SMPStartCommand implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (!(sender instanceof Player player)) {
         sender.sendMessage("Only players can run this command.");
         return true;
      } else if (!player.isOp()) {
         player.sendMessage("§cYou must be an operator to use this command.");
         return true;
      } else if (args.length != 3) {
         player.sendMessage("§cUsage: /smpstart <borderSize> <timeToTravelSeconds> <graceSeconds>");
         return true;
      } else {
         double borderSize;
         int travelTime;
         int graceSeconds;
         try {
            borderSize = Double.parseDouble(args[0]);
            travelTime = Integer.parseInt(args[1]);
            graceSeconds = Integer.parseInt(args[2]);
         } catch (NumberFormatException var14) {
            player.sendMessage("§cAll arguments must be numbers.");
            return true;
         }

         World world = (World)Bukkit.getWorlds().get(0);
         world.getWorldBorder().setCenter(world.getSpawnLocation());
         world.getWorldBorder().setSize(borderSize, (long)travelTime);
         BossBar bossBar = Bukkit.createBossBar("§aGrace", BarColor.GREEN, BarStyle.SOLID, new BarFlag[0]);

         for(Player p : Bukkit.getOnlinePlayers()) {
            bossBar.addPlayer(p);
         }

         GraceListener.startGrace(graceSeconds, bossBar);
         int minutes = Math.max(1, graceSeconds / 60);
         Bukkit.getOnlinePlayers().forEach((px) -> {
            px.sendTitle("§aGRACE", "§f(" + minutes + " minute" + (minutes == 1 ? "" : "s") + ")", 10, 60, 10);
            px.playSound(px.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.MASTER, 1.0F, 1.0F);
         });
         Bukkit.broadcastMessage("§aGrace period has begun!");
         return true;
      }
   }
}
