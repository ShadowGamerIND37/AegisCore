package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;

public final class AntiCheatListener implements Listener {
   private final AegisCore plugin;
   private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3L)).build();
   private final Map<String, Boolean> vpnCache = new ConcurrentHashMap();

   public AntiCheatListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onLogin(PlayerLoginEvent event) {
      if (this.plugin.settings().bool("new-features.anti-alt")) {
         Player player = event.getPlayer();
         if (!player.hasPermission("aegiscore.bypass.antialt")) {
            InetAddress address = event.getRealAddress();
            if (address != null) {
               int max = Math.max(1, this.plugin.settings().getInt("new-features.max-accounts-per-ip"));
               int sameIp = 0;

               for(Player online : this.plugin.getServer().getOnlinePlayers()) {
                  if (!online.equals(player) && online.getAddress() != null && address.equals(online.getAddress().getAddress())) {
                     ++sameIp;
                  }
               }

               if (sameIp + 1 > max) {
                  event.disallow(Result.KICK_OTHER, Component.text("Too many accounts are online from your connection."));
               }

            }
         }
      }
   }

   @EventHandler
   public void onPreLogin(AsyncPlayerPreLoginEvent event) {
      if (this.plugin.settings().bool("new-features.anti-vpn")) {
         InetAddress addr = event.getAddress();
         if (!this.isLocal(addr)) {
            String ip = addr.getHostAddress();
            int zone = ip.indexOf('%');
            if (zone >= 0) {
               ip = ip.substring(0, zone);
            }

            Boolean flagged = this.vpnCache.get(ip);
            if (flagged == null) {
               flagged = this.lookup(ip);
               if (this.vpnCache.size() > 2048) {
                  this.vpnCache.clear();
               }

               this.vpnCache.put(ip, flagged);
            }

            if (Boolean.TRUE.equals(flagged)) {
               event.disallow(org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Component.text("VPN / proxy connections are not allowed on this server."));
            }

         }
      }
   }

   private boolean isLocal(InetAddress addr) {
      return addr == null || addr.isAnyLocalAddress() || addr.isLoopbackAddress() || addr.isLinkLocalAddress() || addr.isSiteLocalAddress();
   }

   private boolean lookup(String ip) {
      try {
         HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://ip-api.com/json/" + ip + "?fields=status,proxy,hosting")).timeout(Duration.ofSeconds(3L)).GET().build();
         HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString());
         if (response.statusCode() != 200) {
            return false;
         } else {
            String body = (String)response.body();
            if (body != null && body.contains("\"status\":\"success\"")) {
               return body.contains("\"proxy\":true") || body.contains("\"hosting\":true");
            } else {
               return false;
            }
         }
      } catch (Exception ex) {
         this.plugin.getLogger().fine("Anti-VPN lookup failed for " + ip + ": " + ex.getMessage());
         return false;
      }
   }
}
