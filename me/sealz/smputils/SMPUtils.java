package me.sealz.smputils;

import me.sealz.smputils.commands.EnchantLimitCommand;
import me.sealz.smputils.commands.KitCommand;
import me.sealz.smputils.commands.RespawnAllCommand;
import me.sealz.smputils.commands.RitualCommand;
import me.sealz.smputils.commands.RitualCraftCommand;
import me.sealz.smputils.commands.SMPSettingsCommand;
import me.sealz.smputils.commands.SMPStartCommand;
import me.sealz.smputils.enchantlimits.EnchantLimitManager;
import me.sealz.smputils.itemlimits.ItemLimitCommand;
import me.sealz.smputils.itemlimits.ItemLimitListener;
import me.sealz.smputils.itemlimits.ItemLimitManager;
import me.sealz.smputils.kits.KitCommandGUI;
import me.sealz.smputils.kits.KitEditorGUI;
import me.sealz.smputils.kits.KitJoinListener;
import me.sealz.smputils.kits.KitManager;
import me.sealz.smputils.listeners.BedBombListener;
import me.sealz.smputils.listeners.CPVPBanListener;
import me.sealz.smputils.listeners.CrafterBlockListener;
import me.sealz.smputils.listeners.DebuffBanListener;
import me.sealz.smputils.listeners.DimensionControlListener;
import me.sealz.smputils.listeners.EnchantLimitListener;
import me.sealz.smputils.listeners.EnchantedAppleCooldownListener;
import me.sealz.smputils.listeners.EnderPearlListener;
import me.sealz.smputils.listeners.GraceListener;
import me.sealz.smputils.listeners.HealthDisplayListener;
import me.sealz.smputils.listeners.InstantRestockListener;
import me.sealz.smputils.listeners.InvisibleDeathsListener;
import me.sealz.smputils.listeners.MaceControlListener;
import me.sealz.smputils.listeners.MinimapDisableListener;
import me.sealz.smputils.listeners.NetheriteBlockListener;
import me.sealz.smputils.listeners.PotionLevelTwoBrewListener;
import me.sealz.smputils.listeners.PvPToggleListener;
import me.sealz.smputils.listeners.ShieldCooldownListener;
import me.sealz.smputils.listeners.SpectatorListener;
import me.sealz.smputils.listeners.StringDuperListener;
import me.sealz.smputils.listeners.TippedArrowBanListener;
import me.sealz.smputils.listeners.TntMinecartBanListener;
import me.sealz.smputils.listeners.TridentCooldownListener;
import me.sealz.smputils.listeners.WardenHeartListener;
import me.sealz.smputils.listeners.WindChargeCooldownListener;
import me.sealz.smputils.maces.MaceLimitListener;
import me.sealz.smputils.maces.MaceManager;
import me.sealz.smputils.rituals.RitualListener;
import me.sealz.smputils.rituals.RitualManager;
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

public final class SMPUtils extends JavaPlugin {
   private static SMPUtils instance;

   public void onEnable() {
      instance = this;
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

   public static SMPUtils get() {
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
