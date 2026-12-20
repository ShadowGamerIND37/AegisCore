package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.features.modblock.ModDefinition;
import java.util.List;
import java.util.regex.Pattern;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.scheduler.BukkitRunnable;

public final class ModBlockerListener implements Listener {
   private final SMPUtils plugin;

   public ModBlockerListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      if (this.plugin.settings().bool("mod-blocker.enabled")) {
         final Player player = event.getPlayer();
         (new BukkitRunnable() {
            public void run() {
               if (player.isOnline()) {
                  String brand = player.getClientBrandName();
                  if (brand != null) {
                     for(ModDefinition def : ModBlockerListener.this.plugin.modCatalog().all()) {
                        for(ModDefinition.Signal signal : def.signals) {
                           if (signal.source == ModDefinition.SignalSource.BRAND && ModBlockerListener.this.matchesAny(brand, signal.patterns)) {
                              ModBlockerListener.this.plugin.modEnforcer().flag(player, def);
                              return;
                           }
                        }
                     }

                  }
               }
            }
         }).runTaskLater(this.plugin, 40L);
      }
   }

   @EventHandler
   public void onChannel(PlayerRegisterChannelEvent event) {
      if (this.plugin.settings().bool("mod-blocker.enabled")) {
         String channel = event.getChannel();

         for(ModDefinition def : this.plugin.modCatalog().all()) {
            for(ModDefinition.Signal signal : def.signals) {
               if (signal.source == ModDefinition.SignalSource.CHANNEL && this.matchesAny(channel, signal.patterns)) {
                  this.plugin.modEnforcer().flag(event.getPlayer(), def);
                  return;
               }
            }
         }

      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      this.plugin.modEnforcer().clear(event.getPlayer());
   }

   private boolean matchesAny(String input, List<Pattern> patterns) {
      for(Pattern p : patterns) {
         if (p.matcher(input).find()) {
            return true;
         }
      }

      return false;
   }
}
