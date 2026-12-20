package dev.tgv.aegiscore.combat;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.boss.BarColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public final class CombatManager {
   private final AegisCore plugin;
   private final Map<UUID, Integer> tagged = new HashMap();
   private BukkitTask task;

   public CombatManager(AegisCore plugin) {
      this.plugin = plugin;
   }

   public void start() {
      this.task = (new BukkitRunnable() {
         public void run() {
            CombatManager.this.tick();
         }
      }).runTaskTimer(this.plugin, 20L, 20L);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
      }

      for(UUID id : this.tagged.keySet()) {
         Player p = this.plugin.getServer().getPlayer(id);
         if (p != null) {
            this.plugin.bossBars().delete(p, "combat");
         }
      }

      this.tagged.clear();
   }

   public boolean isTagged(Player player) {
      return (Integer)this.tagged.getOrDefault(player.getUniqueId(), 0) > 0;
   }

   public void tag(Player attacker, Player victim) {
      if (!attacker.equals(victim)) {
         if (this.plugin.settings().bool("combat.enabled")) {
            int timer = Math.max(1, this.plugin.settings().getInt("combat.timer"));
            boolean tagAttacker = !attacker.hasPermission("aegiscore.bypass.combat");
            boolean tagVictim = !victim.hasPermission("aegiscore.bypass.combat");
            if (tagAttacker) {
               if (!this.isTagged(attacker)) {
                  attacker.sendMessage(Text.c("&cCombatLog &7- &cYou have tagged " + victim.getName() + ", do not log out!"));
               }

               this.tagged.put(attacker.getUniqueId(), timer);
            }

            if (tagVictim) {
               if (!this.isTagged(victim)) {
                  victim.sendMessage(Text.c("&cCombatLog &7- &cYou have been combat tagged, do not log out!"));
               }

               this.tagged.put(victim.getUniqueId(), timer);
            }
         }
      }
   }

   public void clear(Player player) {
      this.tagged.remove(player.getUniqueId());
      this.plugin.bossBars().delete(player, "combat");
   }

   private void tick() {
      String display = this.plugin.settings().getString("combat.display");
      int max = Math.max(1, this.plugin.settings().getInt("combat.timer"));
      Iterator<Map.Entry<UUID, Integer>> it = this.tagged.entrySet().iterator();

      while(it.hasNext()) {
         Map.Entry<UUID, Integer> entry = (Map.Entry)it.next();
         Player player = this.plugin.getServer().getPlayer((UUID)entry.getKey());
         if (player != null && player.isOnline()) {
            int seconds = (Integer)entry.getValue();
            if (seconds <= 0) {
               if ("bossbar".equalsIgnoreCase(display)) {
                  this.plugin.bossBars().delete(player, "combat");
               }

               player.sendMessage(Text.c("&cCombatLog &7- &cYou can now log out!"));
               it.remove();
            } else {
               if ("bossbar".equalsIgnoreCase(display)) {
                  this.plugin.bossBars().update(player, "combat", "&c&lCOMBAT TAG", (double)seconds, (double)max, BarColor.RED);
               } else {
                  player.sendActionBar(Text.c("&c&lCOMBAT TAG &7- &c" + seconds));
               }

               entry.setValue(seconds - 1);
            }
         } else {
            it.remove();
         }
      }

   }
}
