package io.github.shadowgamerind.aegiscore.rituals;

import io.github.shadowgamerind.aegiscore.AegisCore;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;

public final class RitualUtil {
   private static final Set<RitualSession> ACTIVE_RITUALS = new HashSet<>();
   public static boolean startRitual(Player player, ItemStack item, final int seconds) {
      if (player == null || item == null || item.getType().isAir() || !RitualManager.isValidDuration(seconds)) {
         return false;
      }
      item = item.clone();
      final ItemStack ritualItem = item;
      final World world = player.getWorld();
      final Location center = player.getLocation().clone().add((double)0.0F, (double)2.0F, (double)0.0F);
      String rawName = item.getType().name().toLowerCase().replace("_", " ");
      String[] words = rawName.split(" ");
      StringBuilder nameBuilder = new StringBuilder();

      for(String word : words) {
         nameBuilder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
      }

      final String itemDisplayName = nameBuilder.toString().trim();
      final int chunkX = center.getBlockX() >> 4;
      final int chunkZ = center.getBlockZ() >> 4;
      final boolean wasForceLoaded = world.isChunkForceLoaded(chunkX, chunkZ);
      world.setChunkForceLoaded(chunkX, chunkZ, true);
      final Item floating = world.dropItem(center, ritualItem);
      floating.setGravity(false);
      floating.setPickupDelay(Integer.MAX_VALUE);
      floating.setUnlimitedLifetime(true);
      floating.setGlowing(true);
      floating.setVelocity(new Vector(0, 0, 0));
      floating.setCustomNameVisible(true);
      final BossBar bar = Bukkit.createBossBar("§5" + itemDisplayName + " §6" + center.getBlockX() + " " + center.getBlockY() + " " + center.getBlockZ() + " §7(" + world.getName() + ")", BarColor.PURPLE, BarStyle.SOLID, new BarFlag[0]);
      Bukkit.getOnlinePlayers().forEach(bar::addPlayer);
      String var17 = player.getName();
      Bukkit.broadcastMessage("§5[RITUAL] §d" + var17 + " §7started a ritual at §f" + center.getBlockX() + " " + center.getBlockY() + " " + center.getBlockZ() + " §8(" + world.getName() + ")");
      Bukkit.getOnlinePlayers().forEach((p) -> p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, SoundCategory.MASTER, 1.0F, 1.0F));
      final RitualSession session = new RitualSession(world, floating, bar, chunkX, chunkZ, wasForceLoaded);
      ACTIVE_RITUALS.add(session);
      (new BukkitRunnable() {
         int timeLeft = seconds + 1;
         double angle = (double)0.0F;

         public void run() {
            if (floating.isDead()) {
               session.finish();
               this.cancel();
            } else {
               --this.timeLeft;
               if (this.timeLeft <= 0) {
                  session.finish();
                  this.cancel();
               } else {
                  floating.teleport(center);
                  floating.setVelocity(new Vector(0, 0, 0));
                  floating.setPickupDelay(Integer.MAX_VALUE);
                  floating.setUnlimitedLifetime(true);
                  floating.setTicksLived(1);
                  floating.setCustomName("§5" + itemDisplayName + " §6" + this.timeLeft + "s");
                  bar.setProgress(Math.max((double)0.0F, (double)this.timeLeft / (double)seconds));
                  this.angle += 0.15707963267948966;
                  double radius = (double)2.0F;
                  Particle.DustOptions darkPurple = new Particle.DustOptions(Color.fromRGB(80, 0, 120), 1.2F);
                  Particle.DustOptions black = new Particle.DustOptions(Color.fromRGB(10, 0, 20), 1.0F);
                  int points = 64;

                  for(int i = 0; i < points; ++i) {
                     double a = this.angle + (Math.PI * 2D) / (double)points * (double)i;
                     double x = Math.cos(a) * radius;
                     double z = Math.sin(a) * radius;
                     Location ringLoc = center.clone().add(x, (double)0.0F, z);
                     world.spawnParticle(Particle.DUST, ringLoc, 3, 0.05, (double)0.0F, 0.05, (double)0.0F, i % 3 == 0 ? black : darkPurple);
                  }

               }
            }
         }
      }).runTaskTimer(AegisCore.get(), 0L, 20L);
      return true;
   }

   public static void stopAllRituals() {
      for (RitualSession session : new HashSet<>(ACTIVE_RITUALS)) {
         session.finish();
      }
   }

   private static final class RitualSession {
      private final World world;
      private final Item item;
      private final BossBar bossBar;
      private final int chunkX;
      private final int chunkZ;
      private final boolean wasForceLoaded;
      private boolean finished;

      private RitualSession(World world, Item item, BossBar bossBar, int chunkX, int chunkZ, boolean wasForceLoaded) {
         this.world = world;
         this.item = item;
         this.bossBar = bossBar;
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
         this.wasForceLoaded = wasForceLoaded;
      }

      private void finish() {
         if (this.finished) {
            return;
         }
         this.finished = true;
         if (this.item.isValid()) {
            this.item.setGravity(true);
            this.item.setPickupDelay(0);
            this.item.setUnlimitedLifetime(false);
            this.item.setGlowing(false);
            this.item.setCustomNameVisible(false);
            this.item.setCustomName(null);
         }
         this.bossBar.removeAll();
         if (!this.wasForceLoaded) {
            this.world.setChunkForceLoaded(this.chunkX, this.chunkZ, false);
         }
         ACTIVE_RITUALS.remove(this);
      }
   }
}
