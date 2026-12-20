package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

public final class HealManager {
   private final AegisCore plugin;
   private final Map<UUID, Long> lastUse = new HashMap();

   public HealManager(AegisCore plugin) {
      this.plugin = plugin;
   }

   public boolean heal(Player self, Player target) {
      long cd = (long)Math.max(0, this.plugin.settings().getInt("heal.cooldown-seconds")) * 1000L;
      long last = (Long)this.lastUse.getOrDefault(self.getUniqueId(), 0L);
      long left = last + cd - System.currentTimeMillis();
      if (left > 0L && !self.hasPermission("aegiscore.admin")) {
         self.sendMessage(Text.c("&cWait &6" + (left + 999L) / 1000L + "s&c."));
         return false;
      } else {
         AttributeInstance attr = target.getAttribute(Attribute.MAX_HEALTH);
         double max = attr != null ? attr.getValue() : 20.0;
         target.setHealth(max);
         target.setFoodLevel(20);
         target.setSaturation(20.0F);
         target.setFireTicks(0);
         this.lastUse.put(self.getUniqueId(), System.currentTimeMillis());
         target.sendMessage(Text.c("&aYou have been healed."));
         if (!self.equals(target)) {
            self.sendMessage(Text.c("&aHealed &6" + target.getName() + "&a."));
         }

         return true;
      }
   }
}
