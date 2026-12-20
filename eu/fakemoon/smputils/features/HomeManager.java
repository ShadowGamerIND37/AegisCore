package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public final class HomeManager {
   private final SMPUtils plugin;
   private final File file;
   private YamlConfiguration yaml;

   public HomeManager(SMPUtils plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "homes.yml");
   }

   public void load() {
      if (!this.file.exists()) {
         try {
            this.file.getParentFile().mkdirs();
            this.file.createNewFile();
         } catch (IOException var2) {
         }
      }

      this.yaml = YamlConfiguration.loadConfiguration(this.file);
   }

   private void save() {
      try {
         this.yaml.save(this.file);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save homes.yml: " + ex.getMessage());
      }

   }

   private String base(Player p, String name) {
      String var10000 = String.valueOf(p.getUniqueId());
      return "homes." + var10000 + "." + name.toLowerCase(Locale.ROOT);
   }

   public List<String> list(Player p) {
      ConfigurationSection sec = this.yaml.getConfigurationSection("homes." + String.valueOf(p.getUniqueId()));
      return (List<String>)(sec == null ? List.of() : new ArrayList(sec.getKeys(false)));
   }

   public boolean set(Player p, String name) {
      if (!this.plugin.settings().bool("homes.enabled")) {
         return false;
      } else {
         int max = Math.max(1, this.plugin.settings().getInt("homes.max-per-player"));
         List<String> existing = this.list(p);
         if (!existing.contains(name.toLowerCase(Locale.ROOT)) && existing.size() >= max && !p.hasPermission("smputils.admin")) {
            return false;
         } else {
            String b = this.base(p, name);
            Location loc = p.getLocation();
            this.yaml.set(b + ".world", loc.getWorld().getName());
            this.yaml.set(b + ".x", loc.getX());
            this.yaml.set(b + ".y", loc.getY());
            this.yaml.set(b + ".z", loc.getZ());
            this.yaml.set(b + ".yaw", loc.getYaw());
            this.yaml.set(b + ".pitch", loc.getPitch());
            this.save();
            return true;
         }
      }
   }

   public Location get(Player p, String name) {
      String b = this.base(p, name);
      if (!this.yaml.isConfigurationSection(b)) {
         return null;
      } else {
         World w = Bukkit.getWorld(this.yaml.getString(b + ".world"));
         return w == null ? null : new Location(w, this.yaml.getDouble(b + ".x"), this.yaml.getDouble(b + ".y"), this.yaml.getDouble(b + ".z"), (float)this.yaml.getDouble(b + ".yaw"), (float)this.yaml.getDouble(b + ".pitch"));
      }
   }

   public boolean delete(Player p, String name) {
      String b = this.base(p, name);
      if (!this.yaml.isConfigurationSection(b)) {
         return false;
      } else {
         this.yaml.set(b, (Object)null);
         this.save();
         return true;
      }
   }
}
