package dev.tgv.aegiscore.recipes;

import dev.tgv.aegiscore.AegisCore;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;

public final class AnvilRecipeManager implements Listener {
   private final AegisCore plugin;
   private final File file;
   private YamlConfiguration yaml;
   private final Map<String, AnvilRecipe> recipes = new LinkedHashMap();

   public AnvilRecipeManager(AegisCore plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "anvil-recipes.yml");
   }

   public void load() {
      if (!this.file.exists()) {
         try {
            this.file.getParentFile().mkdirs();
            this.file.createNewFile();
         } catch (IOException var9) {
         }
      }

      this.yaml = YamlConfiguration.loadConfiguration(this.file);
      this.recipes.clear();
      ConfigurationSection sec = this.yaml.getConfigurationSection("anvil");
      if (sec != null) {
         for(String name : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(name);
            if (s != null) {
               Material first = Material.matchMaterial(s.getString("first", ""));
               Material second = Material.matchMaterial(s.getString("second", ""));
               ItemStack result = s.getItemStack("result");
               int cost = s.getInt("cost", 5);
               if (first != null && second != null && result != null) {
                  this.recipes.put(name.toLowerCase(), new AnvilRecipe(name.toLowerCase(), first, second, result, cost));
               }
            }
         }

      }
   }

   public void save() {
      this.yaml.set("anvil", (Object)null);

      for(AnvilRecipe r : this.recipes.values()) {
         String base = "anvil." + r.name() + ".";
         this.yaml.set(base + "first", r.first().name());
         this.yaml.set(base + "second", r.second().name());
         this.yaml.set(base + "result", r.result());
         this.yaml.set(base + "cost", r.cost());
      }

      try {
         this.yaml.save(this.file);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save anvil-recipes.yml: " + ex.getMessage());
      }

   }

   public List<AnvilRecipe> all() {
      return new ArrayList(this.recipes.values());
   }

   public AnvilRecipe get(String name) {
      return (AnvilRecipe)this.recipes.get(name.toLowerCase());
   }

   public void put(AnvilRecipe r) {
      this.recipes.put(r.name(), r);
      this.save();
   }

   public void delete(String name) {
      this.recipes.remove(name.toLowerCase());
      this.save();
   }

   @EventHandler
   public void onPrepare(PrepareAnvilEvent event) {
      AnvilInventory inv = event.getInventory();
      ItemStack left = inv.getItem(0);
      ItemStack right = inv.getItem(1);
      if (left != null && right != null) {
         for(AnvilRecipe r : this.recipes.values()) {
            if (r.first() == left.getType() && r.second() == right.getType()) {
               event.setResult(r.result().clone());
               AnvilView view = event.getView();
               int cost = Math.max(0, r.cost());
               view.setMaximumRepairCost(Math.max(40, cost + 1));
               view.setRepairCost(cost);
               return;
            }
         }

      }
   }

   public static record AnvilRecipe(String name, Material first, Material second, ItemStack result, int cost) {
   }
}
