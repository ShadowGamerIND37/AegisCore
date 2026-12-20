package dev.tgv.aegiscore.util;

import dev.tgv.aegiscore.config.Settings;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

public final class BossBars {
   private final Map<String, BossBar> bars = new HashMap();

   private String key(UUID uuid, String id) {
      return id + "_" + String.valueOf(uuid);
   }

   public void update(Player player, String id, String title, double current, double max, BarColor color) {
      String key = this.key(player.getUniqueId(), id);
      double progress = max <= (double)0.0F ? (double)0.0F : Math.max((double)0.0F, Math.min((double)1.0F, current / max));
      String fullTitle = title + " &7» &f" + Settings.num(current) + "s";
      BossBar bar = (BossBar)this.bars.get(key);
      if (bar == null) {
         bar = Bukkit.createBossBar(legacy(fullTitle), color, BarStyle.SOLID, new BarFlag[0]);
         bar.addPlayer(player);
         this.bars.put(key, bar);
      } else {
         bar.setTitle(legacy(fullTitle));
      }

      bar.setProgress(progress);
   }

   public void delete(Player player, String id) {
      BossBar bar = (BossBar)this.bars.remove(this.key(player.getUniqueId(), id));
      if (bar != null) {
         bar.removeAll();
      }

   }

   public void deleteAll() {
      this.bars.values().forEach(BossBar::removeAll);
      this.bars.clear();
   }

   private static String legacy(String s) {
      return LegacyComponentSerializer.legacySection().serialize(Text.c(s));
   }
}
