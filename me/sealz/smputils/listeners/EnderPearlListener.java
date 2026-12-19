package me.sealz.smputils.listeners;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.sealz.smputils.SMPUtils;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.projectiles.ProjectileSource;

public class EnderPearlListener implements Listener {
   private final Set<UUID> banMessageCooldown = new HashSet();
   private final Map<UUID, Long> cooldownExpiry = new HashMap();

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPearlThrow(ProjectileLaunchEvent event) {
      Projectile var3 = event.getEntity();
      if (var3 instanceof EnderPearl pearl) {
         ProjectileSource var4 = pearl.getShooter();
         if (var4 instanceof Player player) {
            if (SMPUtils.get().getConfig().getBoolean("ender-pearls-disabled")) {
               event.setCancelled(true);
               if (this.banMessageCooldown.add(player.getUniqueId())) {
                  player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
                  player.sendMessage("§cEnder pearls are disabled.");
                  SMPUtils.get().getServer().getScheduler().runTaskLater(SMPUtils.get(), () -> this.banMessageCooldown.remove(player.getUniqueId()), 20L);
               }

            } else if (SMPUtils.get().getConfig().getBoolean("pearl-cooldown")) {
               UUID uuid = player.getUniqueId();
               long now = System.currentTimeMillis();
               Long expiry = (Long)this.cooldownExpiry.get(uuid);
               if (expiry != null && expiry > now) {
                  event.setCancelled(true);
                  long remainingMs = expiry - now;
                  int remainingSecs = (int)Math.ceil((double)remainingMs / (double)1000.0F);
                  player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
                  player.sendMessage("§cEnder pearl on cooldown for §e" + remainingSecs + "s§c.");
               } else {
                  int cooldownSeconds = SMPUtils.get().getConfig().getInt("pearl-cooldown-seconds", 15);
                  long expireAt = now + (long)cooldownSeconds * 1000L;
                  this.cooldownExpiry.put(uuid, expireAt);
                  SMPUtils.get().getServer().getScheduler().runTaskLater(SMPUtils.get(), () -> player.setCooldown(Material.ENDER_PEARL, cooldownSeconds * 20), 1L);
               }
            }
         }
      }
   }

   public void clearAllCooldowns() {
      this.cooldownExpiry.clear();
   }
}
