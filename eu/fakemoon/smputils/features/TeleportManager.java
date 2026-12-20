package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public final class TeleportManager {
   private final SMPUtils plugin;
   private final Map<UUID, UUID> pendingTpa = new HashMap();
   private final Map<UUID, Long> tpaExpires = new HashMap();
   private final Map<UUID, Location> lastLocation = new HashMap();
   private final Map<UUID, Long> rtpCooldown = new HashMap();

   public TeleportManager(SMPUtils plugin) {
      this.plugin = plugin;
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
         long cd = (long)this.plugin.settings().getInt("teleport.rtp-cooldown-seconds") * 1000L;
         long last = (Long)this.rtpCooldown.getOrDefault(player.getUniqueId(), 0L);
         long left = last + cd - System.currentTimeMillis();
         if (left > 0L && !player.hasPermission("smputils.admin")) {
            player.sendMessage(Text.c("&cWait &6" + (left + 999L) / 1000L + "s &cbefore using /rtp again."));
         } else {
            int min = this.plugin.settings().getInt("teleport.rtp-min-radius");
            int max = this.plugin.settings().getInt("teleport.rtp-max-radius");
            if (max < min) {
               max = min + 1;
            }

            ThreadLocalRandom rand = ThreadLocalRandom.current();
            int attempts = 0;

            int x;
            int z;
            do {
               x = rand.nextInt(-max, max + 1);
               z = rand.nextInt(-max, max + 1);
               ++attempts;
            } while(Math.abs(x) < min && Math.abs(z) < min && attempts < 20);

            World world = player.getWorld();
            int y = world.getHighestBlockYAt(x, z) + 1;
            Location dest = new Location(world, (double)x + (double)0.5F, (double)y, (double)z + (double)0.5F, player.getLocation().getYaw(), player.getLocation().getPitch());
            this.recordLast(player, player.getLocation());
            player.teleport(dest);
            this.rtpCooldown.put(player.getUniqueId(), System.currentTimeMillis());
            player.sendMessage(Text.c("&aTeleported to a random spot."));
         }
      }
   }
}
