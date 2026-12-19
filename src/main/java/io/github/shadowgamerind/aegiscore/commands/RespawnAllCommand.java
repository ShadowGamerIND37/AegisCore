package io.github.shadowgamerind.aegiscore.commands;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RespawnAllCommand implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      World world = (World)AegisCore.get().getServer().getWorlds().get(0);
      int count = 0;

      for(Player player : Bukkit.getOnlinePlayers()) {
         if (player.getGameMode() == GameMode.SPECTATOR) {
            player.setGameMode(GameMode.SURVIVAL);
            player.teleport(world.getSpawnLocation());
            ++count;
         }
      }

      sender.sendMessage("§aRespawned " + count + " players from Spectator mode to Survival at world spawn.");
      return true;
   }
}
