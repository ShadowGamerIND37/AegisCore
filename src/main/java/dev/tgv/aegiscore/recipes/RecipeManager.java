package dev.tgv.aegiscore.recipes;

import dev.tgv.aegiscore.AegisCore;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

public final class RecipeManager {
   private final AegisCore plugin;
   private final File file;
   private YamlConfiguration yaml;
   private final Map<String, CustomRecipe> recipes = new LinkedHashMap();
   private final Map<String, SmeltRecipe> smelts = new LinkedHashMap();

   public RecipeManager(AegisCore plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "recipes.yml");
   }

   public void load() {
      if (!this.file.exists()) {
         this.plugin.saveResource("recipes.yml", false);
      }

      this.yaml = YamlConfiguration.loadConfiguration(this.file);

      for(String name : new ArrayList<>(this.recipes.keySet())) {
         this.plugin.getServer().removeRecipe(this.key(name));
      }

      this.recipes.clear();
      ConfigurationSection sec = this.yaml.getConfigurationSection("recipes");
      if (sec != null) {
         for(String name : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(name);
            if (s != null) {
               Material[] grid = new Material[9];
               List<String> mats = s.getStringList("grid");

               for(int i = 0; i < 9; ++i) {
                  Material m = Material.AIR;
                  if (i < mats.size()) {
                     Material parsed = Material.matchMaterial((String)mats.get(i));
                     if (parsed != null) {
                        m = parsed;
                     }
                  }

                  grid[i] = m;
               }

               ItemStack result = s.getItemStack("result");
               CustomRecipe recipe = new CustomRecipe(name.toLowerCase(), grid, result);
               this.recipes.put(recipe.name(), recipe);
               this.register(recipe);
            }
         }
      }

      for(String name : new ArrayList<>(this.smelts.keySet())) {
         this.plugin.getServer().removeRecipe(this.smeltKey(name));
      }

      this.smelts.clear();
      ConfigurationSection smeltSec = this.yaml.getConfigurationSection("smelt");
      if (smeltSec != null) {
         for(String name : smeltSec.getKeys(false)) {
            ConfigurationSection s = smeltSec.getConfigurationSection(name);
            if (s != null) {
               Material input = Material.matchMaterial(s.getString("input", ""));
               ItemStack result = s.getItemStack("result");
               float xp = (float)s.getDouble("experience", 0.1);
               int ticks = s.getInt("cook-ticks", 200);
               if (input != null && result != null) {
                  SmeltRecipe r = new SmeltRecipe(name.toLowerCase(), input, result, xp, ticks);
                  this.smelts.put(r.name(), r);
                  this.registerSmelt(r);
               }
            }
         }
      }

   }

   public void save() {
      this.yaml.set("recipes", (Object)null);

      for(CustomRecipe r : this.recipes.values()) {
         String base = "recipes." + r.name() + ".";
         List<String> mats = new ArrayList(9);

         for(Material m : r.grid()) {
            mats.add(m.name());
         }

         this.yaml.set(base + "grid", mats);
         this.yaml.set(base + "result", r.result());
      }

      this.yaml.set("smelt", (Object)null);

      for(SmeltRecipe r : this.smelts.values()) {
         String base = "smelt." + r.name() + ".";
         this.yaml.set(base + "input", r.input().name());
         this.yaml.set(base + "result", r.result());
         this.yaml.set(base + "experience", r.experience());
         this.yaml.set(base + "cook-ticks", r.cookTicks());
      }

      try {
         this.yaml.save(this.file);
      } catch (IOException ex) {
         this.plugin.getLogger().warning("Could not save recipes.yml: " + ex.getMessage());
      }

   }

   public List<SmeltRecipe> allSmelt() {
      return new ArrayList(this.smelts.values());
   }

   public SmeltRecipe getSmelt(String name) {
      return (SmeltRecipe)this.smelts.get(name.toLowerCase());
   }

   public void putSmelt(SmeltRecipe recipe) {
      this.plugin.getServer().removeRecipe(this.smeltKey(recipe.name()));
      this.smelts.put(recipe.name(), recipe);
      this.registerSmelt(recipe);
      this.save();
   }

   public void deleteSmelt(String name) {
      this.smelts.remove(name.toLowerCase());
      this.plugin.getServer().removeRecipe(this.smeltKey(name.toLowerCase()));
      this.save();
   }

   private NamespacedKey smeltKey(String name) {
      return new NamespacedKey(this.plugin, "smelt_" + name.toLowerCase());
   }

   private void registerSmelt(SmeltRecipe r) {
      FurnaceRecipe fr = new FurnaceRecipe(this.smeltKey(r.name()), r.result().clone(), new RecipeChoice.MaterialChoice(r.input()), r.experience(), r.cookTicks());
      this.plugin.getServer().addRecipe(fr);
   }

   public List<CustomRecipe> all() {
      return new ArrayList(this.recipes.values());
   }

   public CustomRecipe get(String name) {
      return (CustomRecipe)this.recipes.get(name.toLowerCase());
   }

   public CustomRecipe createOrGet(String name) {
      return (CustomRecipe)this.recipes.computeIfAbsent(name.toLowerCase(), (n) -> new CustomRecipe(n, new Material[9], (ItemStack)null));
   }

   public void put(CustomRecipe recipe) {
      this.plugin.getServer().removeRecipe(this.key(recipe.name()));
      this.recipes.put(recipe.name(), recipe);
      if (recipe.isValid()) {
         this.register(recipe);
      }

      this.save();
   }

   public void delete(String name) {
      this.recipes.remove(name.toLowerCase());
      this.plugin.getServer().removeRecipe(this.key(name.toLowerCase()));
      this.save();
   }

   private NamespacedKey key(String name) {
      return new NamespacedKey(this.plugin, "custom_" + name.toLowerCase());
   }

   private void register(CustomRecipe recipe) {
      if (recipe.isValid()) {
         ShapedRecipe shaped = new ShapedRecipe(this.key(recipe.name()), recipe.result().clone());
         char[] symbols = new char[9];
         Map<Material, Character> assigned = new LinkedHashMap();
         char next = 'A';
         Material[] grid = recipe.grid();

         for(int i = 0; i < 9; ++i) {
            Material m = grid[i];
            if (m != null && !m.isAir()) {
               Character c = (Character)assigned.get(m);
               if (c == null) {
                  c = next++;
                  assigned.put(m, c);
               }

               symbols[i] = c;
            } else {
               symbols[i] = ' ';
            }
         }

         shaped.shape(new String[]{new String(symbols, 0, 3), new String(symbols, 3, 3), new String(symbols, 6, 3)});

         for(Map.Entry<Material, Character> e : assigned.entrySet()) {
            shaped.setIngredient((Character)e.getValue(), new RecipeChoice.MaterialChoice((Material)e.getKey()));
         }

         this.plugin.getServer().addRecipe(shaped);
      }
   }

   public static record SmeltRecipe(String name, Material input, ItemStack result, float experience, int cookTicks) {
   }
}
