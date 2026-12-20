package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class HeadDropListener implements Listener {
   private final SMPUtils plugin;

   public HeadDropListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onDeath(EntityDeathEvent event) {
      if (this.plugin.settings().bool("player-head-drop.enabled")) {
         double chance = this.plugin.getConfig().getDouble("player-head-drop.chance");
         if (!(chance <= (double)0.0F)) {
            if (!(ThreadLocalRandom.current().nextDouble() > chance)) {
               Material head = this.headFor(event.getEntity());
               if (head != null) {
                  event.getDrops().add(new ItemStack(head));
               }
            }
         }
      }
   }

   private Material headFor(LivingEntity e) {
      EntityType t = e.getType();
      Material var10000;
      switch (t) {
         case ZOMBIE:
            var10000 = Material.ZOMBIE_HEAD;
            break;
         case SKELETON:
            var10000 = Material.SKELETON_SKULL;
            break;
         case WITHER_SKELETON:
            var10000 = Material.WITHER_SKELETON_SKULL;
            break;
         case CREEPER:
            var10000 = Material.CREEPER_HEAD;
            break;
         case PIGLIN:
         case PIGLIN_BRUTE:
         case ZOMBIFIED_PIGLIN:
            var10000 = Material.PIGLIN_HEAD;
            break;
         case ENDER_DRAGON:
            var10000 = Material.DRAGON_HEAD;
            break;
         default:
            var10000 = null;
      }

      return var10000;
   }
}
