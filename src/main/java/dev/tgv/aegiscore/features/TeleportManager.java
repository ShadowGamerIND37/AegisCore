package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public final class TeleportManager {
   private final AegisCore plugin;
   private final Map<UUID, UUID> pendingTpa = new HashMap<>();
   private final Map<UUID, Long> tpaExpires = new HashMap<>();
   private final Map<UUID, Location> lastLocation = new HashMap<>();
   private final Map<UUID, Long> rtpCooldown = new HashMap<>();

   public TeleportManager(AegisCore plugin) {
      this.plugin = plugin;
   }

   public void cleanup(UUID uuid) {
      this.pendingTpa.remove(uuid);
      this.tpaExpires.remove(uuid);
      this.pendingTpa.values().removeIf(uuid::equals);
      this.lastLocation.remove(uuid);
   }

   public void recordLast(Player player, Location loc) {
      if (loc != null) {
         this.lastLocation.put(player.getUniqueId(), loc.clone());
      }

   }

   public boolean back(Player player) {
      if (!this.plugin.settings().bool("teleport.back-enabled")) {
         player.sendMessage(Text.c("&c/back is disabled."));
         return false;
      } else {
         Location loc = (Location)this.lastLocation.get(player.getUniqueId());
         if (loc == null) {
            player.sendMessage(Text.c("&cNo previous location to teleport to."));
            return false;
         } else {
            this.recordLast(player, player.getLocation());
            player.teleport(loc);
            player.sendMessage(Text.c("&aTeleported back."));
            return true;
         }
      }
   }

   public void requestTpa(Player from, Player to) {
      if (!this.plugin.settings().bool("teleport.tpa-enabled")) {
         from.sendMessage(Text.c("&c/tpa is disabled."));
      } else {
         long timeout = (long)Math.max(10, this.plugin.settings().getInt("teleport.tpa-timeout-seconds")) * 1000L;
         this.pendingTpa.put(to.getUniqueId(), from.getUniqueId());
         this.tpaExpires.put(to.getUniqueId(), System.currentTimeMillis() + timeout);
         from.sendMessage(Text.c("&aTeleport request sent to &6" + to.getName()));
         to.sendMessage(Text.c("&6" + from.getName() + " &7wants to teleport to you. &a/tpaccept &7or &c/tpdeny"));
      }
   }

   public void accept(Player target) {
      UUID reqId = (UUID)this.pendingTpa.remove(target.getUniqueId());
      Long exp = (Long)this.tpaExpires.remove(target.getUniqueId());
      if (reqId != null && exp != null && exp >= System.currentTimeMillis()) {
         Player requester = this.plugin.getServer().getPlayer(reqId);
         if (requester != null && requester.isOnline()) {
            this.recordLast(requester, requester.getLocation());
            requester.teleport(target.getLocation());
            requester.sendMessage(Text.c("&aTeleported."));
            target.sendMessage(Text.c("&a" + requester.getName() + " teleported to you."));
         } else {
            target.sendMessage(Text.c("&cThat player is no longer online."));
         }
      } else {
         target.sendMessage(Text.c("&cNo pending teleport request."));
      }
   }

   public void deny(Player target) {
      UUID reqId = (UUID)this.pendingTpa.remove(target.getUniqueId());
      this.tpaExpires.remove(target.getUniqueId());
      if (reqId == null) {
         target.sendMessage(Text.c("&cNo pending request."));
      } else {
         Player requester = this.plugin.getServer().getPlayer(reqId);
         if (requester != null) {
            requester.sendMessage(Text.c("&c" + target.getName() + " denied your teleport request."));
         }

         target.sendMessage(Text.c("&aRequest denied."));
      }
   }

   public void rtp(Player player) {
      if (!this.plugin.settings().bool("teleport.rtp-enabled")) {
         player.sendMessage(Text.c("&c/rtp is disabled."));
      } else {
         long cd = (long)Math.max(0, this.plugin.settings().getInt("teleport.rtp-cooldown-seconds")) * 1000L;
         long last = (Long)this.rtpCooldown.getOrDefault(player.getUniqueId(), 0L);
         long left = last + cd - System.currentTimeMillis();
         if (left > 0L && !player.hasPermission("aegiscore.admin")) {
            player.sendMessage(Text.c("&cWait &6" + (left + 999L) / 1000L + "s &cbefore using /rtp again."));
         } else {
            int min = Math.max(0, this.plugin.settings().getInt("teleport.rtp-min-radius"));
            int max = this.plugin.settings().getInt("teleport.rtp-max-radius");
            if (max <= min) {
               max = min + 1;
            }

            World world = player.getWorld();
            if (world.getEnvironment() == Environment.NETHER || world.getEnvironment() == Environment.THE_END) {
               player.sendMessage(Text.c("&c/rtp is only available in the Overworld."));
            } else {
               ThreadLocalRandom rand = ThreadLocalRandom.current();
               Location dest = null;

               for(int attempt = 0; attempt < 24; ++attempt) {
                  int x = rand.nextInt(-max, max + 1);
                  int z = rand.nextInt(-max, max + 1);
                  if (Math.abs(x) < min && Math.abs(z) < min) {
                     continue;
                  }

                  if (!world.getWorldBorder().isInside(new Location(world, (double)x + 0.5, world.getSpawnLocation().getY(), (double)z + 0.5))) {
                     continue;
                  }

                  int groundY = world.getHighestBlockYAt(x, z);
                  if (groundY <= world.getMinHeight()) {
                     continue;
                  }

                  Block ground = world.getBlockAt(x, groundY, z);
                  Material gt = ground.getType();
                  if (!gt.isSolid() || gt == Material.LAVA || gt == Material.FIRE || gt == Material.SOUL_FIRE || gt == Material.MAGMA_BLOCK || gt == Material.CACTUS || gt == Material.SWEET_BERRY_BUSH || gt == Material.POWDER_SNOW) {
                     continue;
                  }

                  Block feet = world.getBlockAt(x, groundY + 1, z);
                  Block head = world.getBlockAt(x, groundY + 2, z);
                  if (feet.isPassable() && !feet.isLiquid() && head.isPassable() && !head.isLiquid()) {
                     dest = new Location(world, (double)x + 0.5, (double)(groundY + 1), (double)z + 0.5, player.getLocation().getYaw(), player.getLocation().getPitch());
                     break;
                  }
               }

               if (dest == null) {
                  player.sendMessage(Text.c("&cCould not find a safe random location. Try again."));
               } else {
                  this.recordLast(player, player.getLocation());
                  player.teleport(dest);
                  this.rtpCooldown.put(player.getUniqueId(), System.currentTimeMillis());
                  player.sendMessage(Text.c("&aTeleported to a random spot."));
               }
            }
         }
      }
   }
}
