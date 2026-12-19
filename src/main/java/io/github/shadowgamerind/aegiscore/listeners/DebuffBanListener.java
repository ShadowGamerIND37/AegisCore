package io.github.shadowgamerind.aegiscore.listeners;

import java.util.List;
import io.github.shadowgamerind.aegiscore.AegisCore;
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
      List<String> blocked = AegisCore.get().getConfig().getStringList("blocked-effects");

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
      if (AegisCore.get().getConfig().getBoolean("debuff-ban")) {
         if (event.getPotion().getShooter() instanceof Player) {
            if (this.isBlocked(event.getPotion().getEffects()) || this.isHarmingPotion(event.getPotion().getEffects())) {
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onLingeringPotionSplash(LingeringPotionSplashEvent event) {
      if (AegisCore.get().getConfig().getBoolean("debuff-ban")) {
         if (event.getEntity().getShooter() instanceof Player) {
            if (this.isBlocked(event.getEntity().getEffects()) || this.isHarmingPotion(event.getEntity().getEffects())) {
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onAreaEffectCloudApply(AreaEffectCloudApplyEvent event) {
      if (AegisCore.get().getConfig().getBoolean("debuff-ban")) {
         AreaEffectCloud cloud = event.getEntity();
         List<String> blocked = AegisCore.get().getConfig().getStringList("blocked-effects");
         boolean hasBlocked = cloud.getCustomEffects().stream().anyMatch((e) -> blocked.contains(e.getType().getName()));
         if (hasBlocked) {
            event.getAffectedEntities().removeIf((e) -> e instanceof Player);
         }
      }
   }
}
