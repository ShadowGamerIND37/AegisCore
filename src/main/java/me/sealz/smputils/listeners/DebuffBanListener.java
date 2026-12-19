package me.sealz.smputils.listeners;

import java.util.List;
import me.sealz.smputils.SMPUtils;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.entity.LingeringPotionSplashEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DebuffBanListener implements Listener {
   private boolean isBlocked(Iterable<PotionEffect> effects) {
      List<String> blocked = SMPUtils.get().getConfig().getStringList("blocked-effects");

      for(PotionEffect effect : effects) {
         if (blocked.contains(effect.getType().getName())) {
            return true;
         }
      }

      return false;
   }

   private boolean isHarmingPotion(Iterable<PotionEffect> effects) {
      for(PotionEffect effect : effects) {
         if (effect.getType().equals(PotionEffectType.INSTANT_DAMAGE)) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onPotionSplash(PotionSplashEvent event) {
      if (SMPUtils.get().getConfig().getBoolean("debuff-ban")) {
         if (event.getPotion().getShooter() instanceof Player) {
            if (this.isBlocked(event.getPotion().getEffects()) || this.isHarmingPotion(event.getPotion().getEffects())) {
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onLingeringPotionSplash(LingeringPotionSplashEvent event) {
      if (SMPUtils.get().getConfig().getBoolean("debuff-ban")) {
         if (event.getEntity().getShooter() instanceof Player) {
            if (this.isBlocked(event.getEntity().getEffects()) || this.isHarmingPotion(event.getEntity().getEffects())) {
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onAreaEffectCloudApply(AreaEffectCloudApplyEvent event) {
      if (SMPUtils.get().getConfig().getBoolean("debuff-ban")) {
         AreaEffectCloud cloud = event.getEntity();
         List<String> blocked = SMPUtils.get().getConfig().getStringList("blocked-effects");
         boolean hasBlocked = cloud.getCustomEffects().stream().anyMatch((e) -> blocked.contains(e.getType().getName()));
         if (hasBlocked) {
            event.getAffectedEntities().removeIf((e) -> e instanceof Player);
         }
      }
   }
}
