package me.sealz.smputils.rituals;

import java.util.Collection;
import java.util.Objects;
import me.sealz.smputils.SMPUtils;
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

public class RitualUtil {
   public static void startRitual(Player player, ItemStack item, final int seconds) {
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
      world.setChunkForceLoaded(chunkX, chunkZ, true);
      final Item floating = world.dropItem(center, item);
      floating.setGravity(false);
      floating.setPickupDelay(Integer.MAX_VALUE);
      floating.setUnlimitedLifetime(true);
      floating.setGlowing(true);
      floating.setVelocity(new Vector(0, 0, 0));
      floating.setCustomNameVisible(true);
      final BossBar bar = Bukkit.createBossBar("§5" + itemDisplayName + " §6" + center.getBlockX() + " " + center.getBlockY() + " " + center.getBlockZ() + " §7(" + world.getName() + ")", BarColor.PURPLE, BarStyle.SOLID, new BarFlag[0]);
      Collection var10000 = Bukkit.getOnlinePlayers();
      Objects.requireNonNull(bar);
      var10000.forEach(bar::addPlayer);
      String var17 = player.getName();
      Bukkit.broadcastMessage("§5[RITUAL] §d" + var17 + " §7started a ritual at §f" + center.getBlockX() + " " + center.getBlockY() + " " + center.getBlockZ() + " §8(" + world.getName() + ")");
      Bukkit.getOnlinePlayers().forEach((p) -> p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, SoundCategory.MASTER, 1.0F, 1.0F));
      (new BukkitRunnable() {
         int timeLeft = seconds + 1;
         double angle = (double)0.0F;

         public void run() {
            if (floating.isDead()) {
               world.setChunkForceLoaded(chunkX, chunkZ, false);
               bar.removeAll();
               this.cancel();
            } else {
               --this.timeLeft;
               if (this.timeLeft <= 0) {
                  floating.setGravity(true);
                  floating.setPickupDelay(0);
                  floating.setGlowing(false);
                  floating.setCustomNameVisible(false);
                  floating.setCustomName((String)null);
                  world.setChunkForceLoaded(chunkX, chunkZ, false);
                  bar.removeAll();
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
      }).runTaskTimer(SMPUtils.get(), 0L, 20L);
   }
}
