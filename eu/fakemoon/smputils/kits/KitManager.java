package eu.fakemoon.smputils.kits;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class KitManager {
   private final SMPUtils plugin;
   private final File file;
   private YamlConfiguration yaml;
   private final Map<String, Kit> kits = new LinkedHashMap();
   private final Map<UUID, Map<String, Long>> cooldowns = new LinkedHashMap();

   public KitManager(SMPUtils plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "kits.yml");
   }

   public void load() {
      if (!this.file.exists()) {
         this.plugin.saveResource("kits.yml", false);
      }

      this.yaml = YamlConfiguration.loadConfiguration(this.file);
      this.kits.clear();
      this.cooldowns.clear();
      ConfigurationSection kitsSec = this.yaml.getConfigurationSection("kits");
      if (kitsSec != null) {
         for(String name : kitsSec.getKeys(false)) {
            ConfigurationSection s = kitsSec.getConfigurationSection(name);
            if (s != null) {
               int cd = s.getInt("cooldown", 0);
               Material icon = Material.matchMaterial(s.getString("icon", "CHEST"));
               if (icon == null) {
                  icon = Material.CHEST;
               }

               List<ItemStack> items = new ArrayList();
               List<?> raw = s.getList("items");
               if (raw != null) {
                  for(Object o : raw) {
                     if (o instanceof ItemStack) {
                        ItemStack is = (ItemStack)o;
                        items.add(is);
                     }
                  }
               }

               this.kits.put(name.toLowerCase(), new Kit(name.toLowerCase(), items, cd, icon));
            }
         }
      }

      ConfigurationSection cdSec = this.yaml.getConfigurationSection("cooldowns");
      if (cdSec != null) {
         for(String uuidStr : cdSec.getKeys(false)) {
            try {
               UUID uuid = UUID.fromString(uuidStr);
               ConfigurationSection perKit = cdSec.getConfigurationSection(uuidStr);
               if (perKit != null) {
                  Map<String, Long> map = new LinkedHashMap();

                  for(String kit : perKit.getKeys(false)) {
                     map.put(kit, perKit.getLong(kit));
                  }

                  this.cooldowns.put(uuid, map);
               }
            } catch (IllegalArgumentException var12) {
            }
         }
      }

   }

   public void save() {
      this.yaml.set("kits", (Object)null);

      for(Kit kit : this.kits.values()) {
         String base = "kits." + kit.name() + ".";
         this.yaml.set(base + "cooldown", kit.cooldownSeconds());
         this.yaml.set(base + "icon", kit.icon().name());
         this.yaml.set(base + "items", kit.items());
      }

      this.yaml.set("cooldowns", (Object)null);

      for(Map.Entry<UUID, Map<String, Long>> e : this.cooldowns.entrySet()) {
         for(Map.Entry<String, Long> k : ((Map)e.getValue()).entrySet()) {
            this.yaml.set("cooldowns." + String.valueOf(e.getKey()) + "." + (String)k.getKey(), k.getValue());
         }
      }

      try {
         this.yaml.save(this.file);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save kits.yml: " + ex.getMessage());
      }

   }

   public List<Kit> all() {
      return new ArrayList(this.kits.values());
   }

   public Kit get(String name) {
      return (Kit)this.kits.get(name.toLowerCase());
   }

   public Kit createOrGet(String name) {
      return (Kit)this.kits.computeIfAbsent(name.toLowerCase(), (n) -> new Kit(n, new ArrayList(), 0, Material.CHEST));
   }

   public void delete(String name) {
      this.kits.remove(name.toLowerCase());
      this.save();
   }

   public long remaining(Player player, Kit kit) {
      Map<String, Long> map = (Map)this.cooldowns.get(player.getUniqueId());
      if (map == null) {
         return 0L;
      } else {
         Long last = (Long)map.get(kit.name());
         if (last == null) {
            return 0L;
         } else {
            long readyAt = last + (long)kit.cooldownSeconds() * 1000L;
            long diff = readyAt - System.currentTimeMillis();
            return diff <= 0L ? 0L : (diff + 999L) / 1000L;
         }
      }
   }

   public boolean claim(Player player, Kit kit) {
      if (kit.items().isEmpty()) {
         player.sendMessage(Text.c("&cThat kit is empty."));
         return false;
      } else {
         long left = this.remaining(player, kit);
         if (left > 0L && !player.hasPermission("smputils.admin")) {
            player.sendMessage(Text.c("&cYou must wait &6" + left + "s &cbefore claiming that kit again."));
            return false;
         } else {
            for(ItemStack item : kit.items()) {
               if (item != null && !item.getType().isAir()) {
                  Map<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack[]{item.clone()});
                  overflow.values().forEach((over) -> player.getWorld().dropItem(player.getLocation(), over));
               }
            }

            ((Map)this.cooldowns.computeIfAbsent(player.getUniqueId(), (u) -> new LinkedHashMap())).put(kit.name(), System.currentTimeMillis());
            this.save();
            player.sendMessage(Text.c("&aClaimed kit &6" + kit.name() + "&a!"));
            return true;
         }
      }
   }
}
