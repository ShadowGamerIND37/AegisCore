package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.EnumMap;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ItemLimiter {
   private final AegisCore plugin;
   private final EnumMap<Material, Integer> limitCache = new EnumMap(Material.class);

   public ItemLimiter(AegisCore plugin) {
      this.plugin = plugin;
   }

   public int getLimit(Material material) {
      return this.plugin.getConfig().getInt("itemlimits." + material.name(), -1);
   }

   public void setLimit(Material material, int limit) {
      this.plugin.getConfig().set("itemlimits." + material.name(), limit);
      this.plugin.saveConfig();
   }

   public void removeLimit(Material material) {
      this.plugin.getConfig().set("itemlimits." + material.name(), (Object)null);
      this.plugin.saveConfig();
   }

   public void run() {
      if (this.plugin.settings().bool("systems.item-limiter")) {
         this.limitCache.clear();
         ConfigurationSection sec = this.plugin.getConfig().getConfigurationSection("itemlimits");
         if (sec != null) {
            for(String key : sec.getKeys(false)) {
               Material mat = Material.matchMaterial(key);
               if (mat != null) {
                  this.limitCache.put(mat, sec.getInt(key));
               }
            }

            if (!this.limitCache.isEmpty()) {
               for(Player player : this.plugin.getServer().getOnlinePlayers()) {
                  for(ItemStack item : player.getInventory().getContents()) {
                     if (item != null && !item.getType().isAir()) {
                        Integer limit = this.limitCache.get(item.getType());
                        if (limit != null && limit >= 0 && item.getAmount() > limit) {
                           int excess = item.getAmount() - limit;
                           ItemStack drop = item.clone();
                           drop.setAmount(excess);
                           item.setAmount(limit);
                           player.getWorld().dropItem(player.getLocation(), drop);
                           player.sendMessage(Text.c("&cExcess items have been dropped!"));
                        }
                     }
                  }
               }

            }
         }
      }
   }
}
