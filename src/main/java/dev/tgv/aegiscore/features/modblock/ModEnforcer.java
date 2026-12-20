package dev.tgv.aegiscore.features.modblock;

import dev.tgv.aegiscore.AegisCore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class ModEnforcer {
   private final AegisCore plugin;
   private final Map<Player, Set<String>> flagged = Collections.synchronizedMap(new WeakHashMap());

   public ModEnforcer(AegisCore plugin) {
      this.plugin = plugin;
   }

   public void flag(Player player, ModDefinition def) {
      if (this.plugin.settings().bool("mod-blocker.enabled")) {
         if (def.punish) {
            Set<String> already = (Set)this.flagged.computeIfAbsent(player, (p) -> ConcurrentHashSet());
            if (already.add(def.id)) {
               List<String> commands = def.punishments.isEmpty() ? this.plugin.getConfig().getStringList("mod-blocker.default-punishments") : def.punishments;
               if (commands.isEmpty()) {
                  Logger var10 = this.plugin.getLogger();
                  String var11 = def.displayName;
                  var10.info("Detected " + var11 + " on " + player.getName() + " (no punishment configured).");
               } else {
                  List<String> flaggedNames = new ArrayList();

                  for(String s : already) {
                     ModDefinition d = this.plugin.modCatalog().get(s);
                     flaggedNames.add(d != null ? d.displayName : s);
                  }

                  String modsList = String.join(", ", flaggedNames);
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     for(String template : commands) {
                        String rendered = template.replace("%player%", player.getName()).replace("%mods%", modsList).replace("%mod%", def.displayName).trim();
                        if (rendered.startsWith("/")) {
                           rendered = rendered.substring(1);
                        }

                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), rendered);
                     }

                  });
                  Logger var10000 = this.plugin.getLogger();
                  String var10001 = player.getName();
                  var10000.info("Mod detected on " + var10001 + " (" + String.valueOf(def.category) + "): " + def.displayName);
               }
            }
         }
      }
   }

   public void clear(Player player) {
      this.flagged.remove(player);
   }

   private static <T> Set<T> ConcurrentHashSet() {
      return Collections.newSetFromMap(new ConcurrentHashMap());
   }
}
