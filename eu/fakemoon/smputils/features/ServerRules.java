package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;

public final class ServerRules {
   private final SMPUtils plugin;

   public ServerRules(SMPUtils plugin) {
      this.plugin = plugin;
   }

   public void applyAll() {
      this.applyHealthIndicator(this.plugin.settings().bool("options.health-indicator"));
      this.applyOnePlayerSleep(this.plugin.settings().bool("options.one-player-sleep"));
   }

   public void applyHealthIndicator(boolean enabled) {
      Scoreboard board = this.plugin.getServer().getScoreboardManager().getMainScoreboard();
      Objective existing = board.getObjective("HP");
      if (enabled) {
         if (existing == null) {
            Objective obj = board.registerNewObjective("HP", Criteria.HEALTH, Text.c("&c❤"));
            obj.setRenderType(RenderType.HEARTS);
            obj.setDisplaySlot(DisplaySlot.BELOW_NAME);
         }
      } else if (existing != null) {
         existing.unregister();
      }

   }

   public void applyOnePlayerSleep(boolean enabled) {
      int percentage = enabled ? 0 : 100;

      for(World world : this.plugin.getServer().getWorlds()) {
         world.setGameRule(GameRule.PLAYERS_SLEEPING_PERCENTAGE, percentage);
      }

   }
}
