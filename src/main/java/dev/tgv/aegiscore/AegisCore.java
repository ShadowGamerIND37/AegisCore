package dev.tgv.aegiscore;

import dev.tgv.aegiscore.combat.CombatListener;
import dev.tgv.aegiscore.combat.CombatManager;
import dev.tgv.aegiscore.commands.CommandGate;
import dev.tgv.aegiscore.commands.CommandHandler;
import dev.tgv.aegiscore.config.Settings;
import dev.tgv.aegiscore.features.AntiCheatListener;
import dev.tgv.aegiscore.features.AntiIndicators;
import dev.tgv.aegiscore.features.AntiMinimap;
import dev.tgv.aegiscore.features.AntiXray;
import dev.tgv.aegiscore.features.BookLimiter;
import dev.tgv.aegiscore.features.ChatFilterListener;
import dev.tgv.aegiscore.features.EnchantLimiter;
import dev.tgv.aegiscore.features.FeatureBatch;
import dev.tgv.aegiscore.features.GoldenHeads;
import dev.tgv.aegiscore.features.HeadDropListener;
import dev.tgv.aegiscore.features.HealManager;
import dev.tgv.aegiscore.features.HomeManager;
import dev.tgv.aegiscore.features.InventoryRollbackManager;
import dev.tgv.aegiscore.features.ItemLimiter;
import dev.tgv.aegiscore.features.LootBoxes;
import dev.tgv.aegiscore.features.MaintenanceListener;
import dev.tgv.aegiscore.features.ModBlockerListener;
import dev.tgv.aegiscore.features.NetheriteEnforcer;
import dev.tgv.aegiscore.features.PacketModDetector;
import dev.tgv.aegiscore.features.PaperAntiXray;
import dev.tgv.aegiscore.features.Rituals;
import dev.tgv.aegiscore.features.ServerRules;
import dev.tgv.aegiscore.features.ShieldToggleListener;
import dev.tgv.aegiscore.features.TeleportBackListener;
import dev.tgv.aegiscore.features.TeleportManager;
import dev.tgv.aegiscore.features.TrashListener;
import dev.tgv.aegiscore.features.TreeVeinMiner;
import dev.tgv.aegiscore.features.Utilities;
import dev.tgv.aegiscore.features.VanishManager;
import dev.tgv.aegiscore.features.WorldControlsListener;
import dev.tgv.aegiscore.features.WorldRulesListener;
import dev.tgv.aegiscore.features.modblock.ModCatalog;
import dev.tgv.aegiscore.features.modblock.ModEnforcer;
import dev.tgv.aegiscore.gui.GuiListener;
import dev.tgv.aegiscore.gui.Menus;
import dev.tgv.aegiscore.gui.SearchListener;
import dev.tgv.aegiscore.gui.SearchState;
import dev.tgv.aegiscore.kits.KitManager;
import dev.tgv.aegiscore.listeners.ConsumeListener;
import dev.tgv.aegiscore.listeners.CooldownListener;
import dev.tgv.aegiscore.listeners.CrystalListener;
import dev.tgv.aegiscore.listeners.EnvironmentListener;
import dev.tgv.aegiscore.listeners.MaceShieldListener;
import dev.tgv.aegiscore.listeners.PotionListener;
import dev.tgv.aegiscore.listeners.ProtectionListener;
import dev.tgv.aegiscore.recipes.AnvilRecipeManager;
import dev.tgv.aegiscore.recipes.BrewingRecipeManager;
import dev.tgv.aegiscore.recipes.RecipeManager;
import dev.tgv.aegiscore.util.BossBars;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

public final class AegisCore extends JavaPlugin implements Listener {
   private Settings settings;
   private BossBars bossBars;
   private CombatManager combat;
   private KitManager kits;
   private RecipeManager recipes;
   private AnvilRecipeManager anvilRecipes;
   private InventoryRollbackManager rollbacks;
   private ItemLimiter itemLimiter;
   private EnchantLimiter enchantLimiter;
   private Rituals rituals;
   private ServerRules serverRules;
   private Menus menus;
   private GoldenHeads goldenHeads;
   private MaceShieldListener maceShield;
   private VanishManager vanish;
   private TeleportManager teleports;
   private HealManager heal;
   private MaintenanceListener maintenance;
   private LootBoxes lootBoxes;
   private BookLimiter bookLimiter;
   private SearchState search;
   private ModCatalog modCatalog;
   private ModEnforcer modEnforcer;
   private CommandGate commandGate;
   private Utilities utilities;
   private FeatureBatch featureBatch;
   private HomeManager homes;
   private TreeVeinMiner treeVein;
   private BrewingRecipeManager brewingRecipes;
   private AntiMinimap antiMinimap;
   private PaperAntiXray paperAntiXray;
   private final List<Runnable> packetCleanups = new ArrayList<>();

   public void onEnable() {
      this.settings = new Settings(this);
      this.bossBars = new BossBars();
      this.combat = new CombatManager(this);
      this.kits = new KitManager(this);
      this.recipes = new RecipeManager(this);
      this.anvilRecipes = new AnvilRecipeManager(this);
      this.rollbacks = new InventoryRollbackManager(this);
      this.itemLimiter = new ItemLimiter(this);
      this.enchantLimiter = new EnchantLimiter(this);
      this.rituals = new Rituals(this);
      this.serverRules = new ServerRules(this);
      this.menus = new Menus(this);
      this.goldenHeads = new GoldenHeads(this);
      this.maceShield = new MaceShieldListener(this);
      this.vanish = new VanishManager(this);
      this.teleports = new TeleportManager(this);
      this.heal = new HealManager(this);
      this.maintenance = new MaintenanceListener(this);
      this.lootBoxes = new LootBoxes(this);
      this.bookLimiter = new BookLimiter(this);
      this.search = new SearchState();
      this.modCatalog = new ModCatalog(this);
      this.modEnforcer = new ModEnforcer(this);
      this.modCatalog.load();
      this.commandGate = new CommandGate(this);
      this.utilities = new Utilities(this);
      this.featureBatch = new FeatureBatch(this);
      this.homes = new HomeManager(this);
      this.homes.load();
      this.treeVein = new TreeVeinMiner(this);
      this.brewingRecipes = new BrewingRecipeManager(this);
      this.brewingRecipes.load();
      this.antiMinimap = new AntiMinimap(this);
      this.paperAntiXray = new PaperAntiXray(this);
      this.kits.load();
      this.recipes.load();
      this.anvilRecipes.load();
      this.rollbacks.load();
      this.goldenHeads.registerRecipe();
      this.serverRules.applyAll();
      this.combat.start();
      this.registerListeners();
      this.registerCommands();
      this.scheduleTasks();
      this.getLogger().info("AegisCore enabled.");
   }

   public void onDisable() {
      for(Runnable cleanup : this.packetCleanups) {
         try {
            cleanup.run();
         } catch (Throwable t) {
            this.getLogger().warning("Packet listener cleanup error: " + t.getMessage());
         }
      }

      this.packetCleanups.clear();
      if (this.rituals != null) {
         this.rituals.cleanup();
      }

      if (this.utilities != null) {
         this.utilities.cleanupSeats();
      }

      if (this.combat != null) {
         this.combat.stop();
      }

      if (this.bossBars != null) {
         this.bossBars.deleteAll();
      }

      if (this.kits != null) {
         this.kits.save();
      }

      if (this.recipes != null) {
         this.recipes.save();
      }

      if (this.anvilRecipes != null) {
         this.anvilRecipes.save();
      }

      if (this.rollbacks != null) {
         this.rollbacks.save();
      }

   }

   private void registerListeners() {
      PluginManager pm = this.getServer().getPluginManager();
      pm.registerEvents(this, this);
      pm.registerEvents(new GuiListener(this, this.menus), this);
      pm.registerEvents(new CombatListener(this), this);
      pm.registerEvents(new PotionListener(this), this);
      pm.registerEvents(this.maceShield, this);
      pm.registerEvents(new CooldownListener(this), this);
      pm.registerEvents(new ConsumeListener(this), this);
      pm.registerEvents(new CrystalListener(this), this);
      pm.registerEvents(new ProtectionListener(this), this);
      pm.registerEvents(new EnvironmentListener(this), this);
      pm.registerEvents(new WorldRulesListener(this), this);
      pm.registerEvents(new AntiCheatListener(this), this);
      pm.registerEvents(this.goldenHeads, this);
      pm.registerEvents(new WorldControlsListener(this), this);
      pm.registerEvents(new ShieldToggleListener(this), this);
      pm.registerEvents(this.maintenance, this);
      pm.registerEvents(new ChatFilterListener(this), this);
      pm.registerEvents(new TeleportBackListener(this), this);
      pm.registerEvents(new ModBlockerListener(this), this);
      pm.registerEvents(this.bookLimiter, this);
      pm.registerEvents(new HeadDropListener(this), this);
      pm.registerEvents(this.lootBoxes, this);
      pm.registerEvents(new NetheriteEnforcer(this), this);
      pm.registerEvents(this.anvilRecipes, this);
      pm.registerEvents(new SearchListener(this), this);
      pm.registerEvents(this.utilities, this);
      pm.registerEvents(new TrashListener(), this);
      pm.registerEvents(this.featureBatch, this);
      pm.registerEvents(this.treeVein, this);
      pm.registerEvents(this.brewingRecipes, this);
      pm.registerEvents(this.antiMinimap, this);
      BukkitScheduler var10000 = this.getServer().getScheduler();
      FeatureBatch var10002 = this.featureBatch;
      Objects.requireNonNull(var10002);
      var10000.runTaskTimer(this, var10002::autoAfkTick, 600L, 600L);
      var10000 = this.getServer().getScheduler();
      var10002 = this.featureBatch;
      Objects.requireNonNull(var10002);
      var10000.runTaskTimer(this, var10002::mergeXpOrbs, 40L, 40L);
      if (pm.getPlugin("packetevents") != null) {
         try {
            PacketModDetector pmd = new PacketModDetector(this);
            pm.registerEvents(pmd, this);
            this.packetCleanups.add(pmd::unregister);
            this.getLogger().info("PacketEvents detected: translation-key mod check available.");
         } catch (Throwable t) {
            this.getLogger().warning("Could not initialise PacketModDetector: " + t.getMessage());
         }

         try {
            AntiIndicators ai = new AntiIndicators(this);
            this.packetCleanups.add(ai::unregister);
            this.getLogger().info("Anti-indicators module armed (health + durability filters).");
         } catch (Throwable t) {
            this.getLogger().warning("Could not initialise AntiIndicators: " + t.getMessage());
         }

         try {
            AntiXray axray = new AntiXray(this);
            pm.registerEvents(axray, this);
            this.packetCleanups.add(axray::unregister);
            this.getLogger().info("Anti-XRay module armed (chunk-packet obfuscator).");
         } catch (Throwable t) {
            this.getLogger().warning("Could not initialise AntiXray: " + t.getMessage());
         }
      } else {
         if (this.settings.bool("mod-blocker.translation-check")) {
            this.getLogger().warning("mod-blocker.translation-check is enabled but the PacketEvents plugin is not installed. Falling back to brand + channel checks only.");
         }

         if (this.settings.bool("anti-indicators.health") || this.settings.bool("anti-indicators.durability")) {
            this.getLogger().warning("anti-indicators are enabled but PacketEvents is not installed. Install PacketEvents to activate them.");
         }
      }

   }

   private void registerCommands() {
      CommandHandler handler = new CommandHandler(this);

      for(String name : new String[]{"settings", "itemlimit", "invsee", "endersee", "invrollback", "ritual", "string", "kit", "combattime", "aegiscore", "vanish", "tpa", "tpaccept", "tpdeny", "rtp", "back", "heal", "maintenance", "lootbox", "trash", "repair", "fly", "god", "feed", "ec", "spawn", "broadcast", "afk", "nick", "freeze", "sudo", "home", "sethome", "delhome", "homes", "reply", "unbreakable", "mute", "banitem", "sit", "recipes", "discord", "store", "settickrate", "pvp"}) {
         PluginCommand cmd = this.getCommand(name);
         if (cmd != null) {
            cmd.setExecutor(handler);
            cmd.setTabCompleter(handler);
         }
      }

   }

   private void scheduleTasks() {
      BukkitScheduler var10000 = this.getServer().getScheduler();
      EnchantLimiter var10002 = this.enchantLimiter;
      Objects.requireNonNull(var10002);
      var10000.runTaskTimer(this, var10002::run, 60L, 60L);
      var10000 = this.getServer().getScheduler();
      ItemLimiter var4 = this.itemLimiter;
      Objects.requireNonNull(var4);
      var10000.runTaskTimer(this, var4::run, 60L, 60L);
      var10000 = this.getServer().getScheduler();
      MaceShieldListener var5 = this.maceShield;
      Objects.requireNonNull(var5);
      var10000.runTaskTimer(this, var5::purgeMaces, 100L, 100L);
      var10000 = this.getServer().getScheduler();
      BookLimiter var6 = this.bookLimiter;
      Objects.requireNonNull(var6);
      var10000.runTaskTimer(this, var6::sweep, 200L, 200L);
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      this.vanish.refreshFor(event.getPlayer());
   }

   public Settings settings() {
      return this.settings;
   }

   public BossBars bossBars() {
      return this.bossBars;
   }

   public CombatManager combat() {
      return this.combat;
   }

   public KitManager kits() {
      return this.kits;
   }

   public RecipeManager recipes() {
      return this.recipes;
   }

   public AnvilRecipeManager anvilRecipes() {
      return this.anvilRecipes;
   }

   public InventoryRollbackManager rollbacks() {
      return this.rollbacks;
   }

   public ItemLimiter itemLimiter() {
      return this.itemLimiter;
   }

   public Rituals rituals() {
      return this.rituals;
   }

   public ServerRules serverRules() {
      return this.serverRules;
   }

   public Menus menus() {
      return this.menus;
   }

   public VanishManager vanish() {
      return this.vanish;
   }

   public TeleportManager teleports() {
      return this.teleports;
   }

   public HealManager heal() {
      return this.heal;
   }

   public MaintenanceListener maintenance() {
      return this.maintenance;
   }

   public LootBoxes lootBoxes() {
      return this.lootBoxes;
   }

   public BookLimiter bookLimiter() {
      return this.bookLimiter;
   }

   public SearchState search() {
      return this.search;
   }

   public ModCatalog modCatalog() {
      return this.modCatalog;
   }

   public ModEnforcer modEnforcer() {
      return this.modEnforcer;
   }

   public CommandGate commandGate() {
      return this.commandGate;
   }

   public Utilities utilities() {
      return this.utilities;
   }

   public FeatureBatch featureBatch() {
      return this.featureBatch;
   }

   public HomeManager homes() {
      return this.homes;
   }

   public TreeVeinMiner treeVein() {
      return this.treeVein;
   }

   public BrewingRecipeManager brewingRecipes() {
      return this.brewingRecipes;
   }

   public AntiMinimap antiMinimap() {
      return this.antiMinimap;
   }

   public PaperAntiXray paperAntiXray() {
      return this.paperAntiXray;
   }
}
