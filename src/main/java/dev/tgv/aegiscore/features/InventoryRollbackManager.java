package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class InventoryRollbackManager {
   private static final int MAX_SNAPSHOTS = 5;
   private final AegisCore plugin;
   private final File file;
   private YamlConfiguration yaml;
   private final Map<UUID, Deque<List<ItemStack>>> snapshots = new HashMap();

   public InventoryRollbackManager(AegisCore plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "rollbacks.yml");
   }

   public void load() {
      this.yaml = YamlConfiguration.loadConfiguration(this.file);
      this.snapshots.clear();
      if (this.yaml.getConfigurationSection("snapshots") != null) {
         for(String uuidStr : this.yaml.getConfigurationSection("snapshots").getKeys(false)) {
            try {
               UUID uuid = UUID.fromString(uuidStr);
               Deque<List<ItemStack>> deque = new ArrayDeque();
               ConfigurationSection sec = this.yaml.getConfigurationSection("snapshots." + uuidStr);
               if (sec != null) {
                  sec.getKeys(false).stream().sorted().forEach((idx) -> {
                     List<?> raw = sec.getList(idx);
                     if (raw != null) {
                        List<ItemStack> contents = new ArrayList<>();

                        for(Object o : raw) {
                           contents.add(o instanceof ItemStack is ? is : null);
                        }

                        deque.addLast(contents);
                     }

                  });
                  this.snapshots.put(uuid, deque);
               }
            } catch (IllegalArgumentException var6) {
            }
         }

      }
   }

   public void save() {
      this.yaml.set("snapshots", (Object)null);

      for(Map.Entry<UUID, Deque<List<ItemStack>>> e : this.snapshots.entrySet()) {
         int i = 0;

         for(List<ItemStack> snap : e.getValue()) {
            this.yaml.set("snapshots." + String.valueOf(e.getKey()) + "." + i, snap);
            ++i;
         }
      }

      try {
         this.yaml.save(this.file);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save rollbacks.yml: " + ex.getMessage());
      }

   }

   public void snapshot(Player player) {
      List<ItemStack> contents = new ArrayList();

      for(ItemStack item : player.getInventory().getContents()) {
         contents.add(item == null ? null : item.clone());
      }

      Deque<List<ItemStack>> deque = (Deque)this.snapshots.computeIfAbsent(player.getUniqueId(), (u) -> new ArrayDeque());
      deque.addLast(contents);

      while(deque.size() > 5) {
         deque.removeFirst();
      }

      this.save();
   }

   public boolean hasSnapshot(OfflinePlayer player) {
      Deque<List<ItemStack>> deque = (Deque)this.snapshots.get(player.getUniqueId());
      return deque != null && !deque.isEmpty();
   }

   public List<ItemStack> latestSnapshot(OfflinePlayer player) {
      Deque<List<ItemStack>> deque = (Deque)this.snapshots.get(player.getUniqueId());
      return deque != null && !deque.isEmpty() ? new ArrayList((Collection)deque.peekLast()) : null;
   }

   public boolean restoreLatest(Player target) {
      Deque<List<ItemStack>> deque = (Deque)this.snapshots.get(target.getUniqueId());
      if (deque != null && !deque.isEmpty()) {
         List<ItemStack> latest = (List)deque.peekLast();
         target.getInventory().setContents((ItemStack[])latest.toArray(new ItemStack[0]));
         return true;
      } else {
         return false;
      }
   }
}
