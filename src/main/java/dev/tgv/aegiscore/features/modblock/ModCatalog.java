package dev.tgv.aegiscore.features.modblock;

import dev.tgv.aegiscore.AegisCore;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class ModCatalog {
   private final AegisCore plugin;
   private volatile Map<String, ModDefinition> byId = Map.of();

   public ModCatalog(AegisCore plugin) {
      this.plugin = plugin;
   }

   public void load() {
      File file = new File(this.plugin.getDataFolder(), "cheats.yml");
      if (!file.exists()) {
         this.plugin.saveResource("cheats.yml", false);
      }

      YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
      Map<String, ModDefinition> next = new LinkedHashMap<>();
      ConfigurationSection mods = yaml.getConfigurationSection("mods");
      if (mods == null) {
         this.plugin.getLogger().warning("cheats.yml has no top-level `mods:` section.");
         this.byId = Map.of();
      } else {
         for(String id : mods.getKeys(false)) {
            ConfigurationSection m = mods.getConfigurationSection(id);
            if (m != null) {
               String display = m.getString("display-name", id);
               ModDefinition.Category category = this.parseCategory(m.getString("category", "CHEAT"));
               boolean punish = m.getBoolean("punish", true);
               List<ModDefinition.Signal> signals = new ArrayList<>();
               List<?> rawSignals = m.getList("signals");
               if (rawSignals != null) {
                  for(Object o : rawSignals) {
                     if (o instanceof Map) {
                        Map<?, ?> raw = (Map<?, ?>)o;
                        Object srcObj = raw.get("source");
                        if (srcObj != null) {
                           ModDefinition.SignalSource src = this.parseSource(String.valueOf(srcObj));
                           if (src != null) {
                              List<String> keys = this.stringList(raw.get("keys"));
                              List<Pattern> patterns = this.compilePatterns(this.stringList(raw.get("matches")), id);
                              signals.add(new ModDefinition.Signal(src, keys, patterns));
                           }
                        }
                     }
                  }
               }

               List<String> punishments = m.getStringList("punishments");
               next.put(id.toLowerCase(Locale.ROOT), new ModDefinition(id.toLowerCase(Locale.ROOT), display, category, punish, signals, punishments));
            }
         }

         this.byId = next;
         this.plugin.getLogger().info("Loaded " + next.size() + " mod definitions from cheats.yml.");
      }
   }

   private ModDefinition.Category parseCategory(String s) {
      try {
         return ModDefinition.Category.valueOf(s.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException var3) {
         return ModDefinition.Category.UNKNOWN;
      }
   }

   private ModDefinition.SignalSource parseSource(String s) {
      try {
         return ModDefinition.SignalSource.valueOf(s.toUpperCase(Locale.ROOT).replace('-', '_'));
      } catch (IllegalArgumentException var3) {
         this.plugin.getLogger().warning("Unknown signal source in cheats.yml: " + s);
         return null;
      }
   }

   private List<String> stringList(Object raw) {
      if (!(raw instanceof List<?> list)) {
         if (raw instanceof String s) {
            return List.of(s);
         } else {
            return List.of();
         }
      } else {
         List<String> out = new ArrayList(list.size());

         for(Object o : list) {
            out.add(String.valueOf(o));
         }

         return out;
      }
   }

   private List<Pattern> compilePatterns(List<String> raws, String owner) {
      List<Pattern> out = new ArrayList();

      for(String r : raws) {
         try {
            out.add(Pattern.compile(r));
         } catch (PatternSyntaxException var7) {
            this.plugin.getLogger().warning("Bad regex in cheats.yml (" + owner + "): " + r);
         }
      }

      return out;
   }

   public List<ModDefinition> all() {
      return new ArrayList(this.byId.values());
   }

   public ModDefinition get(String id) {
      return (ModDefinition)this.byId.get(id.toLowerCase(Locale.ROOT));
   }
}
