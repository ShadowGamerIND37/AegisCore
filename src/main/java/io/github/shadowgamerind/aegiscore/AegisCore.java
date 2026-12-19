package io.github.shadowgamerind.aegiscore;

import io.github.shadowgamerind.aegiscore.commands.EnchantLimitCommand;
import io.github.shadowgamerind.aegiscore.commands.KitCommand;
import io.github.shadowgamerind.aegiscore.commands.RespawnAllCommand;
import io.github.shadowgamerind.aegiscore.commands.RitualCommand;
import io.github.shadowgamerind.aegiscore.commands.RitualCraftCommand;
import io.github.shadowgamerind.aegiscore.commands.SMPSettingsCommand;
import io.github.shadowgamerind.aegiscore.commands.SMPStartCommand;
import io.github.shadowgamerind.aegiscore.enchantlimits.EnchantLimitManager;
import io.github.shadowgamerind.aegiscore.itemlimits.ItemLimitCommand;
import io.github.shadowgamerind.aegiscore.itemlimits.ItemLimitListener;
import io.github.shadowgamerind.aegiscore.itemlimits.ItemLimitManager;
import io.github.shadowgamerind.aegiscore.kits.KitCommandGUI;
import io.github.shadowgamerind.aegiscore.kits.KitEditorGUI;
import io.github.shadowgamerind.aegiscore.kits.KitJoinListener;
import io.github.shadowgamerind.aegiscore.kits.KitManager;
import io.github.shadowgamerind.aegiscore.listeners.BedBombListener;
import io.github.shadowgamerind.aegiscore.listeners.CPVPBanListener;
import io.github.shadowgamerind.aegiscore.listeners.CrafterBlockListener;
import io.github.shadowgamerind.aegiscore.listeners.DebuffBanListener;
import io.github.shadowgamerind.aegiscore.listeners.DimensionControlListener;
import io.github.shadowgamerind.aegiscore.listeners.EnchantLimitListener;
import io.github.shadowgamerind.aegiscore.listeners.EnchantedAppleCooldownListener;
import io.github.shadowgamerind.aegiscore.listeners.EnderPearlListener;
import io.github.shadowgamerind.aegiscore.listeners.GraceListener;
import io.github.shadowgamerind.aegiscore.listeners.HealthDisplayListener;
import io.github.shadowgamerind.aegiscore.listeners.InstantRestockListener;
import io.github.shadowgamerind.aegiscore.listeners.InvisibleDeathsListener;
import io.github.shadowgamerind.aegiscore.listeners.MaceControlListener;
import io.github.shadowgamerind.aegiscore.listeners.MinimapDisableListener;
import io.github.shadowgamerind.aegiscore.listeners.NetheriteBlockListener;
import io.github.shadowgamerind.aegiscore.listeners.PotionLevelTwoBrewListener;
import io.github.shadowgamerind.aegiscore.listeners.PvPToggleListener;
import io.github.shadowgamerind.aegiscore.listeners.ShieldCooldownListener;
import io.github.shadowgamerind.aegiscore.listeners.SpectatorListener;
import io.github.shadowgamerind.aegiscore.listeners.StringDuperListener;
import io.github.shadowgamerind.aegiscore.listeners.TippedArrowBanListener;
import io.github.shadowgamerind.aegiscore.listeners.TntMinecartBanListener;
import io.github.shadowgamerind.aegiscore.listeners.TridentCooldownListener;
import io.github.shadowgamerind.aegiscore.listeners.WardenHeartListener;
import io.github.shadowgamerind.aegiscore.listeners.WindChargeCooldownListener;
import io.github.shadowgamerind.aegiscore.maces.MaceLimitListener;
import io.github.shadowgamerind.aegiscore.maces.MaceManager;
import io.github.shadowgamerind.aegiscore.rituals.RitualListener;
import io.github.shadowgamerind.aegiscore.rituals.RitualManager;
import org.bukkit.Difficulty;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class AegisCore extends JavaPlugin {
   private static AegisCore instance;

   public void onEnable() {
      instance = this;
      this.migrateLegacyDataFolder();
      this.saveDefaultConfig();
      if (!this.getDataFolder().exists()) {
         this.getDataFolder().mkdirs();
      }

      this.registerCommand("smpsettings", new SMPSettingsCommand());
      this.registerCommand("respawnall", new RespawnAllCommand());
      this.registerCommand("itemlimit", new ItemLimitCommand());
      this.registerCommand("smpstart", new SMPStartCommand());
      this.registerCommand("ritual", new RitualCommand());
      this.registerCommand("ritualcrafts", new RitualCraftCommand());
      this.registerCommand("enchantlimit", new EnchantLimitCommand());
      this.registerCommand("smpkits", new KitCommand());
      this.getServer().getPluginManager().registerEvents(new SMPSettingsCommand(), this);
      ItemLimitManager.init();
      this.getServer().getPluginManager().registerEvents(new ItemLimitListener(this), this);
      RitualManager.init();
      KitManager.init();
      MaceManager.init();
      this.register(new MaceLimitListener());
      this.getServer().getPluginManager().registerEvents(new KitCommandGUI(), this);
      this.getServer().getPluginManager().registerEvents(new KitEditorGUI(), this);
      this.getServer().getPluginManager().registerEvents(new KitJoinListener(), this);
      this.getServer().getPluginManager().registerEvents(new MinimapDisableListener(), this);
      if (this.getConfig().getBoolean("minimap-disabled")) {
         MinimapDisableListener.setEnabled(true);
      }

      this.getServer().getPluginManager().registerEvents(new EnchantedAppleCooldownListener(), this);
      this.getServer().getPluginManager().registerEvents(new TridentCooldownListener(), this);
      this.getServer().getPluginManager().registerEvents(new ShieldCooldownListener(), this);
      this.getServer().getPluginManager().registerEvents(new WindChargeCooldownListener(), this);
      EnchantLimitManager.init(this);
      this.getServer().getPluginManager().registerEvents(new EnchantLimitListener(), this);
      this.getServer().getScheduler().scheduleSyncRepeatingTask(this, () -> {
         if (EnchantLimitManager.get() != null) {
            for(Player player : this.getServer().getOnlinePlayers()) {
               this.checkPlayerInventoryNow(player);
            }
         }

      }, 40L, 40L);
      this.getLogger().info("Enchantment limit system loaded");
      this.register(new BedBombListener());
      this.register(new CPVPBanListener());
      this.register(new DebuffBanListener());
      this.register(new DimensionControlListener());
      this.register(new EnderPearlListener());
      this.register(new HealthDisplayListener());
      HealthDisplayListener.updateHealthDisplay();
      this.register(new InstantRestockListener());
      this.register(new InvisibleDeathsListener());
      this.register(new MaceControlListener());
      this.register(new TntMinecartBanListener());
      this.register(new NetheriteBlockListener());
      this.register(new SpectatorListener());
      this.register(new PvPToggleListener());
      this.register(new PotionLevelTwoBrewListener());
      this.register(new StringDuperListener());
      this.register(new TippedArrowBanListener());
      this.register(new WardenHeartListener());
      this.register(new GraceListener());
      this.register(new RitualListener());
      this.register(new CrafterBlockListener());
      this.getLogger().info("AegisCore enabled successfully!");
   }

   public void onDisable() {
      this.getLogger().info("AegisCore disabled");
      instance = null;
   }

   private void migrateLegacyDataFolder() {
      File legacyFolder = new File(this.getDataFolder().getParentFile(), "SMPUtils");
      File currentFolder = this.getDataFolder();
      if (!legacyFolder.isDirectory() || legacyFolder.equals(currentFolder)) {
         return;
      }

      try {
         Files.createDirectories(currentFolder.toPath());
         try (var files = Files.list(legacyFolder.toPath())) {
            files.filter(Files::isRegularFile).forEach(source -> {
               var destination = currentFolder.toPath().resolve(source.getFileName());
               if (!Files.exists(destination)) {
                  try {
                     Files.copy(source, destination, StandardCopyOption.COPY_ATTRIBUTES);
                  } catch (IOException exception) {
                     this.getLogger().warning("Could not migrate " + source.getFileName() + " from the old SMPUtils folder: " + exception.getMessage());
                  }
               }
            });
         }
         this.getLogger().info("Imported existing settings from the SMPUtils plugin folder.");
      } catch (IOException exception) {
         this.getLogger().warning("Could not import settings from the old SMPUtils folder: " + exception.getMessage());
      }
   }

   private void register(Listener listener) {
      this.getServer().getPluginManager().registerEvents(listener, this);
   }

   private void registerCommand(String name, CommandExecutor executor) {
      PluginCommand command = this.getCommand(name);
      if (command == null) {
         this.getLogger().severe("Command '" + name + "' is not defined in plugin.yml!");
      } else {
         command.setExecutor(executor);
         if (executor instanceof KitCommand) {
            command.setTabCompleter((TabCompleter)executor);
         }

         this.getLogger().info("Registered command: /" + name);
      }
   }

   public static AegisCore get() {
      return instance;
   }

   public void cycleDifficultyClick() {
      World world = (World)this.getServer().getWorlds().get(0);
      switch (world.getDifficulty()) {
         case PEACEFUL -> world.setDifficulty(Difficulty.EASY);
         case EASY -> world.setDifficulty(Difficulty.NORMAL);
         case NORMAL -> world.setDifficulty(Difficulty.HARD);
         case HARD -> world.setDifficulty(Difficulty.PEACEFUL);
         default -> world.setDifficulty(Difficulty.NORMAL);
      }

   }

   public void cycleWeatherClick() {
      World world = (World)this.getServer().getWorlds().get(0);
      if (world.hasStorm() && world.isThundering()) {
         world.setStorm(false);
         world.setThundering(false);
      } else if (world.hasStorm()) {
         world.setThundering(true);
      } else {
         world.setStorm(true);
      }

      this.getServer().getScheduler().runTaskLater(this, () -> {
         world.setStorm(false);
         world.setThundering(false);
      }, 6000L);
   }

   private void checkPlayerInventoryNow(Player player) {
      if (EnchantLimitManager.get() != null) {
         boolean changed = false;

         for(int i = 0; i < player.getInventory().getSize(); ++i) {
            ItemStack item = player.getInventory().getItem(i);
            if (item != null && item.getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item);
               if (!this.areItemsEqual(limited, item)) {
                  player.getInventory().setItem(i, limited);
                  changed = true;
               }
            }
         }

         ItemStack[] armor = player.getInventory().getArmorContents();

         for(int i = 0; i < armor.length; ++i) {
            if (armor[i] != null && armor[i].getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(armor[i]);
               if (!this.areItemsEqual(limited, armor[i])) {
                  armor[i] = limited;
                  changed = true;
               }
            }
         }

         player.getInventory().setArmorContents(armor);
         ItemStack offhand = player.getInventory().getItemInOffHand();
         if (offhand != null && offhand.getType() != Material.AIR) {
            ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(offhand);
            if (!this.areItemsEqual(limited, offhand)) {
               player.getInventory().setItemInOffHand(limited);
               changed = true;
            }
         }

         for(int i = 0; i < player.getEnderChest().getSize(); ++i) {
            ItemStack item = player.getEnderChest().getItem(i);
            if (item != null && item.getType() != Material.AIR) {
               ItemStack limited = EnchantLimitManager.get().applyLimitsToItem(item);
               if (!this.areItemsEqual(limited, item)) {
                  player.getEnderChest().setItem(i, limited);
                  changed = true;
               }
            }
         }

         if (changed) {
            player.updateInventory();
         }

      }
   }

   private boolean areItemsEqual(ItemStack item1, ItemStack item2) {
      if (item1 == null && item2 == null) {
         return true;
      } else if (item1 != null && item2 != null) {
         if (item1.getType() != item2.getType()) {
            return false;
         } else if (!item1.hasItemMeta() && !item2.hasItemMeta()) {
            return true;
         } else if (item1.hasItemMeta() && item2.hasItemMeta()) {
            return item1.getEnchantments().equals(item2.getEnchantments());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
