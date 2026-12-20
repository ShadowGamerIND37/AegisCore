package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public final class HealManager {
   private final SMPUtils plugin;
   private final Map<UUID, Long> lastUse = new HashMap();

   public HealManager(SMPUtils plugin) {
      this.plugin = plugin;
   }

   public boolean heal(Player self, Player target) {
      long cd = (long)this.plugin.settings().getInt("heal.cooldown-seconds") * 1000L;
      long last = (Long)this.lastUse.getOrDefault(self.getUniqueId(), 0L);
      long left = last + cd - System.currentTimeMillis();
      if (left > 0L && !self.hasPermission("smputils.admin")) {
         self.sendMessage(Text.c("&cWait &6" + (left + 999L) / 1000L + "s&c."));
         return false;
      } else {
         double max = target.getAttribute(Attribute.MAX_HEALTH).getValue();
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
