package eu.fakemoon.smputils;

import eu.fakemoon.smputils.combat.CombatListener;
import eu.fakemoon.smputils.combat.CombatManager;
import eu.fakemoon.smputils.commands.CommandGate;
import eu.fakemoon.smputils.commands.CommandHandler;
import eu.fakemoon.smputils.config.Settings;
import eu.fakemoon.smputils.features.AntiCheatListener;
import eu.fakemoon.smputils.features.AntiIndicators;
import eu.fakemoon.smputils.features.AntiMinimap;
import eu.fakemoon.smputils.features.AntiXray;
import eu.fakemoon.smputils.features.BookLimiter;
import eu.fakemoon.smputils.features.ChatFilterListener;
import eu.fakemoon.smputils.features.EnchantLimiter;
import eu.fakemoon.smputils.features.FeatureBatch;
import eu.fakemoon.smputils.features.GoldenHeads;
import eu.fakemoon.smputils.features.HeadDropListener;
import eu.fakemoon.smputils.features.HealManager;
import eu.fakemoon.smputils.features.HomeManager;
import eu.fakemoon.smputils.features.InventoryRollbackManager;
import eu.fakemoon.smputils.features.ItemLimiter;
import eu.fakemoon.smputils.features.LootBoxes;
import eu.fakemoon.smputils.features.MaintenanceListener;
import eu.fakemoon.smputils.features.ModBlockerListener;
import eu.fakemoon.smputils.features.NetheriteEnforcer;
import eu.fakemoon.smputils.features.PacketModDetector;
import eu.fakemoon.smputils.features.PaperAntiXray;
import eu.fakemoon.smputils.features.Rituals;
import eu.fakemoon.smputils.features.ServerRules;
import eu.fakemoon.smputils.features.ShieldToggleListener;
import eu.fakemoon.smputils.features.TeleportBackListener;
import eu.fakemoon.smputils.features.TeleportManager;
import eu.fakemoon.smputils.features.TrashListener;
import eu.fakemoon.smputils.features.TreeVeinMiner;
import eu.fakemoon.smputils.features.Utilities;
import eu.fakemoon.smputils.features.VanishManager;
import eu.fakemoon.smputils.features.WorldControlsListener;
import eu.fakemoon.smputils.features.WorldRulesListener;
import eu.fakemoon.smputils.features.modblock.ModCatalog;
import eu.fakemoon.smputils.features.modblock.ModEnforcer;
import eu.fakemoon.smputils.gui.GuiListener;
import eu.fakemoon.smputils.gui.Menus;
import eu.fakemoon.smputils.gui.SearchListener;
import eu.fakemoon.smputils.gui.SearchState;
import eu.fakemoon.smputils.kits.KitManager;
import eu.fakemoon.smputils.listeners.ConsumeListener;
import eu.fakemoon.smputils.listeners.CooldownListener;
import eu.fakemoon.smputils.listeners.CrystalListener;
import eu.fakemoon.smputils.listeners.EnvironmentListener;
import eu.fakemoon.smputils.listeners.MaceShieldListener;
import eu.fakemoon.smputils.listeners.PotionListener;
import eu.fakemoon.smputils.listeners.ProtectionListener;
import eu.fakemoon.smputils.recipes.AnvilRecipeManager;
import eu.fakemoon.smputils.recipes.BrewingRecipeManager;
import eu.fakemoon.smputils.recipes.RecipeManager;
import eu.fakemoon.smputils.util.BossBars;
import java.util.Objects;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

public final class SMPUtils extends JavaPlugin implements Listener {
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
      this.getLogger().info("SMPUtils enabled.");
   }

   public void onDisable() {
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
            pm.registerEvents(new PacketModDetector(this), this);
            this.getLogger().info("PacketEvents detected: translation-key mod check available.");
         } catch (Throwable t) {
            this.getLogger().warning("Could not initialise PacketModDetector: " + t.getMessage());
         }

         try {
            new AntiIndicators(this);
            this.getLogger().info("Anti-indicators module armed (health + durability filters).");
         } catch (Throwable t) {
            this.getLogger().warning("Could not initialise AntiIndicators: " + t.getMessage());
         }

         try {
            AntiXray axray = new AntiXray(this);
            pm.registerEvents(axray, this);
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

      for(String name : new String[]{"settings", "itemlimit", "invsee", "endersee", "invrollback", "ritual", "string", "kit", "combattime", "smputils", "vanish", "tpa", "tpaccept", "tpdeny", "rtp", "back", "heal", "maintenance", "lootbox", "trash", "repair", "fly", "god", "feed", "ec", "spawn", "broadcast", "afk", "nick", "freeze", "sudo", "home", "sethome", "delhome", "homes", "reply", "unbreakable", "mute", "banitem", "sit", "recipes", "discord", "store", "settickrate", "pvp"}) {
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
