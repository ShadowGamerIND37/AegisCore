package eu.fakemoon.smputils.recipes;

import eu.fakemoon.smputils.SMPUtils;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.inventory.ItemStack;

public final class BrewingRecipeManager implements Listener {
   private final SMPUtils plugin;
   private final File file;
   private YamlConfiguration yaml;
   private final Map<String, BrewingRecipe> recipes = new LinkedHashMap();

   public BrewingRecipeManager(SMPUtils plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "brewing-recipes.yml");
   }

   public void load() {
      if (!this.file.exists()) {
         try {
            this.file.getParentFile().mkdirs();
            this.file.createNewFile();
         } catch (IOException var8) {
         }
      }

      this.yaml = YamlConfiguration.loadConfiguration(this.file);
      this.recipes.clear();
      ConfigurationSection sec = this.yaml.getConfigurationSection("brewing");
      if (sec != null) {
         for(String name : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(name);
            if (s != null) {
               Material ing = Material.matchMaterial(s.getString("ingredient", ""));
               Material base = Material.matchMaterial(s.getString("base", ""));
               ItemStack result = s.getItemStack("result");
               if (ing != null && base != null && result != null) {
                  this.recipes.put(name.toLowerCase(Locale.ROOT), new BrewingRecipe(name.toLowerCase(Locale.ROOT), ing, base, result));
               }
            }
         }

      }
   }

   public void save() {
      this.yaml.set("brewing", (Object)null);

      for(BrewingRecipe r : this.recipes.values()) {
         String b = "brewing." + r.name() + ".";
         this.yaml.set(b + "ingredient", r.ingredient().name());
         this.yaml.set(b + "base", r.base().name());
         this.yaml.set(b + "result", r.result());
      }

      try {
         this.yaml.save(this.file);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save brewing-recipes.yml: " + ex.getMessage());
      }

   }

   public List<BrewingRecipe> all() {
      return new ArrayList(this.recipes.values());
   }

   public BrewingRecipe get(String name) {
      return (BrewingRecipe)this.recipes.get(name.toLowerCase(Locale.ROOT));
   }

   public void put(BrewingRecipe recipe) {
      this.recipes.put(recipe.name(), recipe);
      this.save();
   }

   public void delete(String name) {
      this.recipes.remove(name.toLowerCase(Locale.ROOT));
      this.save();
   }

   @EventHandler
   public void onBrew(BrewEvent event) {
      if (this.plugin.settings().bool("brewing-recipes.enabled")) {
         Material ingredient = event.getContents().getIngredient() == null ? Material.AIR : event.getContents().getIngredient().getType();
         if (ingredient != Material.AIR) {
            for(BrewingRecipe recipe : this.recipes.values()) {
               if (recipe.ingredient() == ingredient) {
                  for(int i = 0; i < 3; ++i) {
                     ItemStack slot = (ItemStack)event.getResults().get(i);
                     if (slot != null && (slot.getType() == recipe.base() || event.getContents().getItem(i) != null && event.getContents().getItem(i).getType() == recipe.base())) {
                        event.getResults().set(i, recipe.result().clone());
                     }
                  }
               }
            }

         }
      }
   }

   public static record BrewingRecipe(String name, Material ingredient, Material base, ItemStack result) {
   }
}
