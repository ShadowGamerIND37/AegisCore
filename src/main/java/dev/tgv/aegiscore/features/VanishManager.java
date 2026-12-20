package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class VanishManager {
   private final AegisCore plugin;
   private final Set<UUID> vanished = new HashSet();

   public VanishManager(AegisCore plugin) {
      this.plugin = plugin;
   }

   public boolean isVanished(Player player) {
      return this.vanished.contains(player.getUniqueId());
   }

   public boolean toggle(Player player) {
      if (this.vanished.contains(player.getUniqueId())) {
         this.show(player);
         return false;
      } else {
         this.hide(player);
         return true;
      }
   }

   public void hide(Player player) {
      this.vanished.add(player.getUniqueId());

      for(Player other : this.plugin.getServer().getOnlinePlayers()) {
         if (!other.equals(player) && !other.hasPermission("aegiscore.vanish.see")) {
            other.hidePlayer(this.plugin, player);
         }
      }

      player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
   }

   public void show(Player player) {
      this.vanished.remove(player.getUniqueId());

      for(Player other : this.plugin.getServer().getOnlinePlayers()) {
         other.showPlayer(this.plugin, player);
      }

      player.removePotionEffect(PotionEffectType.INVISIBILITY);
   }

   public void refreshFor(Player joiner) {
      for(UUID id : this.vanished) {
         Player v = this.plugin.getServer().getPlayer(id);
         if (v != null && !v.equals(joiner) && !joiner.hasPermission("aegiscore.vanish.see")) {
            joiner.hidePlayer(this.plugin, v);
         }
      }

      if (this.vanished.contains(joiner.getUniqueId())) {
         for(Player other : this.plugin.getServer().getOnlinePlayers()) {
            if (!other.equals(joiner) && !other.hasPermission("aegiscore.vanish.see")) {
               other.hidePlayer(this.plugin, joiner);
            }
         }
      }

   }
}
