package eu.fakemoon.smputils.gui;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.config.Settings;
import eu.fakemoon.smputils.kits.Kit;
import eu.fakemoon.smputils.recipes.CustomRecipe;
import eu.fakemoon.smputils.util.Items;
import eu.fakemoon.smputils.util.Text;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class Menus {
   private final SMPUtils plugin;
   private static final String[][] COMMAND_ICONS = new String[][]{{"settings", "COMMAND_BLOCK"}, {"itemlimit", "HOPPER"}, {"invsee", "CHEST"}, {"endersee", "ENDER_CHEST"}, {"invrollback", "WRITABLE_BOOK"}, {"ritual", "ECHO_SHARD"}, {"string", "STRING"}, {"kit", "CHEST_MINECART"}, {"combattime", "CLOCK"}, {"smputils", "COMMAND_BLOCK"}, {"vanish", "GLASS"}, {"tpa", "ENDER_PEARL"}, {"tpaccept", "LIME_DYE"}, {"tpdeny", "RED_DYE"}, {"rtp", "COMPASS"}, {"back", "RECOVERY_COMPASS"}, {"heal", "APPLE"}, {"maintenance", "BARRIER"}, {"lootbox", "BUNDLE"}, {"trash", "COMPOSTER"}, {"repair", "ANVIL"}, {"fly", "FEATHER"}, {"god", "TOTEM_OF_UNDYING"}, {"feed", "COOKED_BEEF"}, {"ec", "ENDER_CHEST"}, {"spawn", "RESPAWN_ANCHOR"}, {"broadcast", "BELL"}, {"afk", "WHITE_BED"}, {"nick", "NAME_TAG"}, {"freeze", "ICE"}, {"sudo", "LEVER"}};

   public Menus(SMPUtils plugin) {
      this.plugin = plugin;
   }

   private Settings s() {
      return this.plugin.settings();
   }

   private String on(String key) {
      return this.s().enabledText(key);
   }

   public void openHub(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.HUB), 6, "          &8sᴍᴘᴜᴛɪʟs sᴇᴛᴛɪɴɢs");
      gui.setItem(4, Items.of(Material.NETHER_STAR).name("&6&lsᴍᴘᴜᴛɪʟs").lore("&7ᴄʟɪᴄᴋ ᴀ ᴛɪʟᴇ ᴛᴏ ᴏᴘᴇɴ ɪᴛs sᴇᴛᴛɪɴɢs", "&7ʜᴏᴘᴘᴇʀ ʙᴏᴛᴛᴏᴍ-ʀɪɢʜᴛ = sᴇᴀʀᴄʜ", "", "&cᴄʀᴇᴅɪᴛs: ғᴀᴋᴇᴍᴏᴏɴ").build());
      gui.setItem(10, Items.of(Material.COMPASS).name("&6ᴄᴏᴍʙᴀᴛ").lore("&7ᴛᴀɢ · ɴᴏ ʀᴇsᴛᴏᴄᴋ · ʟᴏɢ ᴋɪʟʟ", "&7ᴛɪᴍᴇʀ · ᴅɪsᴘʟᴀʏ").build());
      gui.setItem(11, Items.of(Material.CLOCK).name("&6ᴄᴏᴏʟᴅᴏᴡɴs").lore("&7ᴡɪɴᴅ · sʜɪᴇʟᴅ · ɢᴀᴘ · ᴇɢᴀᴘ", "&7ᴘᴇᴀʀʟ · ʜᴇᴀʟ · ᴍᴀᴄᴇ").build());
      gui.setItem(12, Items.of(Material.MACE).name("&6ᴅᴀᴍᴀɢᴇ ʟɪᴍɪᴛᴇʀs").lore("&7ᴍᴀᴄᴇ / sᴘᴇᴀʀ ᴄᴀᴘs").build());
      gui.setItem(13, Items.of(Material.BREWING_STAND).name("&6ᴘᴏᴛɪᴏɴ ʙᴀɴs").lore("&7ᴘᴇʀ-ᴇꜰꜰᴇᴄᴛ ʙᴀɴs").build());
      gui.setItem(14, Items.of(Material.ECHO_SHARD).name("&6ʀɪᴛᴜᴀʟ").lore("&7ʀᴀᴅɪᴜs · ᴅᴜʀᴀᴛɪᴏɴ · ᴄᴏʟᴏᴜʀ").build());
      gui.setItem(15, Items.of(Material.GOLDEN_APPLE).name("&6ɢᴏʟᴅᴇɴ ʜᴇᴀᴅs").lore("&7ᴇɴᴀʙʟᴇᴅ · ᴅʀᴏᴘ · ʜᴇᴀʀᴛs").build());
      gui.setItem(16, Items.of(Material.DIAMOND_SWORD).name("&6ᴇɴᴄʜᴀɴᴛ ᴄᴀᴘs").lore("&7sʜᴀʀᴘɴᴇss · ᴘʀᴏᴛᴇᴄᴛɪᴏɴ · ꜰɪʀᴇ ᴀsᴘᴇᴄᴛ", "&7ʙʀᴇᴀᴄʜ · ᴅᴇɴsɪᴛʏ · ᴘᴏᴡᴇʀ · ᴘᴜɴᴄʜ").build());
      gui.setItem(19, Items.of(Material.CHEST).name("&6ᴋɪᴛs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.kits().all().size()).build());
      gui.setItem(20, Items.of(Material.CRAFTING_TABLE).name("&6ᴄʀᴀꜰᴛɪɴɢ ʀᴇᴄɪᴘᴇs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.recipes().all().size()).build());
      gui.setItem(21, Items.of(Material.ANVIL).name("&6ᴀɴᴠɪʟ ʀᴇᴄɪᴘᴇs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.anvilRecipes().all().size()).build());
      gui.setItem(22, Items.of(Material.FURNACE).name("&6sᴍᴇʟᴛ ʀᴇᴄɪᴘᴇs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.recipes().allSmelt().size()).build());
      gui.setItem(23, Items.of(Material.BREWING_STAND).name("&6ʙʀᴇᴡɪɴɢ ʀᴇᴄɪᴘᴇs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("brewing-recipes.enabled"), "&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.brewingRecipes().all().size()).build());
      gui.setItem(24, Items.of(Material.BUNDLE).name("&6ʟᴏᴏᴛ ʙᴏxᴇs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("loot-boxes.enabled")).build());
      gui.setItem(25, Items.of(Material.DIAMOND_PICKAXE).name("&6ᴛʀᴇᴇ & ᴠᴇɪɴ ᴍɪɴᴇʀ").lore("&7ᴛʀᴇᴇ: " + this.on("tree-miner.enabled"), "&7ᴠᴇɪɴ: " + this.on("vein-miner.enabled")).build());
      gui.setItem(28, Items.of(Material.SPYGLASS).name("&6ᴍᴏᴅ ʙʟᴏᴄᴋᴇʀ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("mod-blocker.enabled"), "&7ᴄᴀᴛᴀʟᴏɢ: &6" + this.plugin.modCatalog().all().size()).build());
      gui.setItem(29, Items.of(Material.IRON_BARS).name("&6ᴀɴᴛɪ-ᴄʜᴇᴀᴛ").lore("&7ᴀɴᴛɪ ᴀʟᴛ: " + this.on("new-features.anti-alt"), "&7ᴀɴᴛɪ ᴠᴘɴ: " + this.on("new-features.anti-vpn")).build());
      gui.setItem(30, Items.of(Material.MAP).name("&6ᴀɴᴛɪ ᴍɪɴɪᴍᴀᴘ").lore("&7xᴀᴇʀᴏ ꜰᴀɪʀ-ᴘʟᴀʏ: " + this.on("anti-minimap.enabled")).build());
      gui.setItem(31, Items.of(Material.NETHER_STAR).name("&6ᴀɴᴛɪ ɪɴᴅɪᴄᴀᴛᴏʀs").lore("&7ʜᴘ: " + this.on("anti-indicators.health"), "&7ᴅᴜʀᴀʙɪʟɪᴛʏ: " + this.on("anti-indicators.durability")).build());
      gui.setItem(32, Items.of(Material.IRON_PICKAXE).name("&6ᴀɴᴛɪ x-ʀᴀʏ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("anti-xray.enabled"), "&8ᴄʜᴜɴᴋ-ᴘᴀᴄᴋᴇᴛ ᴏʙꜰᴜsᴄᴀᴛᴏʀ", "&8ʀᴇǫᴜɪʀᴇs ᴘᴀᴄᴋᴇᴛᴇᴠᴇɴᴛs").build());
      gui.setItem(33, Items.of(Material.NETHERITE_INGOT).name("&6ɴᴇᴛʜᴇʀɪᴛᴇ ʙᴀɴ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("options.neth-ban")).build());
      gui.setItem(34, Items.of(Material.BARRIER).name("&6ᴘʀᴏᴛᴇᴄᴛɪᴏɴs").lore("&7ᴠɪʟʟᴀɢᴇʀ · ʙᴇᴅ · ᴛɴᴛ ᴍɪɴᴇᴄᴀʀᴛ", "&7ɴᴀᴋᴇᴅ · sᴛᴀsɪs · ᴄʀʏsᴛᴀʟ").build());
      gui.setItem(37, Items.of(Material.GRASS_BLOCK).name("&6ᴡᴏʀʟᴅ ʀᴜʟᴇs").lore("&7ʙʟᴏᴄᴋ ᴘʟᴀᴄɪɴɢ · ʙʀᴇᴀᴋɪɴɢ", "&7ᴍᴏʙ sᴘᴀᴡɴ · ɢʀɪᴇꜰ · ᴅɪᴍᴇɴsɪᴏɴs").build());
      gui.setItem(38, Items.of(Material.ENDER_PEARL).name("&6ᴛᴇʟᴇᴘᴏʀᴛ").lore("&7ᴛᴘᴀ: " + this.on("teleport.tpa-enabled"), "&7ʀᴛᴘ: " + this.on("teleport.rtp-enabled"), "&7ʙᴀᴄᴋ: " + this.on("teleport.back-enabled")).build());
      gui.setItem(39, Items.of(Material.OAK_SIGN).name("&6sᴇʀᴠᴇʀ").lore("&7ᴍᴀɪɴᴛᴇɴᴀɴᴄᴇ · ᴄʜᴀᴛ ꜰɪʟᴛᴇʀ", "&7sᴘᴀᴍ ʟɪᴍɪᴛ · ᴍᴜᴛᴇ").build());
      gui.setItem(40, Items.of(Material.LEAD).name("&6ᴜᴛɪʟɪᴛɪᴇs").lore("&7ʀᴇᴘᴀɪʀ · ꜰʟʏ sᴘᴇᴇᴅ · ᴍᴏᴛᴅ", "&7ᴅᴇᴀᴛʜ ᴄᴏᴏʀᴅs · ɴɪᴄᴋ").build());
      gui.setItem(41, Items.of(Material.COMMAND_BLOCK).name("&6ᴄᴏᴍᴍᴀɴᴅs").lore("&7ᴛᴏɢɢʟᴇ ᴀɴʏ sᴍᴘᴜᴛɪʟs ᴄᴏᴍᴍᴀɴᴅ").build());
      gui.setItem(42, Items.of(Material.DIAMOND).name("&6ᴇxᴛʀᴀ ᴛᴏɢɢʟᴇs").lore("&7ᴄᴏʙᴡᴇʙ ᴅᴇᴄᴀʏ · ꜰɪʀᴇ sᴘʀᴇᴀᴅ", "&7ᴘʜᴀɴᴛᴏᴍs · ɪɴᴠ ʀᴏʟʟʙᴀᴄᴋ ·", "&7ʜᴇᴀᴅ ᴅʀᴏᴘs · ᴇᴛᴄ").build());
      gui.setItem(43, Items.of(Material.GOLDEN_HOE).name("&6ꜰᴇᴀᴛᴜʀᴇ ʙᴀᴛᴄʜ").lore("&7ᴀꜰᴋ · ᴅᴇᴀᴛʜ ʙᴀɴ · ᴠᴏɪᴅ ᴛᴘ", "&7ᴛᴏᴛᴇᴍ ᴇꜰꜰᴇᴄᴛs · ᴀɴᴠɪʟ ꜰɪx", "&7ɴᴏ ꜰᴀʟʟɪɴɢ ʙʟᴏᴄᴋs · ᴇᴛᴄ").build());
      gui.setItem(53, Items.of(Material.HOPPER).name("&6sᴇᴀʀᴄʜ").lore("&7ᴛʏᴘᴇ ᴀ ǫᴜᴇʀʏ ɪɴ ᴄʜᴀᴛ ᴀғᴛᴇʀ ᴄʟɪᴄᴋɪɴɢ").build());
      gui.setItem(49, Items.of(Material.BARRIER).name("&6ᴄʟᴏsᴇ").build());
      Gui.border(gui, Material.PURPLE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openPage1(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.SETTINGS_1), 6, "              &8sᴇᴛᴛɪɴɢs");
      gui.setItem(0, Items.of(Material.PAPER).name("&6ʜᴇʟᴘ").lore("&7ᴛᴏ ʟɪᴍɪᴛ ᴀɴ ɪᴛᴇᴍ ᴅᴏ /ɪᴛᴇᴍʟɪᴍɪᴛ <ɴᴜᴍ> ᴡʜɪʟᴇ ʜᴏʟᴅɪɴɢ ᴀɴ ɪᴛᴇᴍ", "&7ᴛᴏ sᴛᴀʀᴛ ᴀ ʀɪᴛᴜᴀʟ ᴅᴏ /ʀɪᴛᴜᴀʟ ᴡʜɪʟᴇ ʜᴏʟᴅɪɴɢ ᴀɴ ɪᴛᴇᴍ", "", "&cᴄʀᴇᴅɪᴛs: ғᴀᴋᴇᴍᴏᴏɴ", "&cᴍʏ ᴅɪsᴄᴏʀᴅ: 1ᴄᴀᴛsᴀʀᴇᴄᴏᴏʟ.").build());
      gui.setItem(10, Items.of(Material.NETHERITE_INGOT).name("&6ɴᴇᴛʜᴇʀɪᴛᴇ ʙᴀɴ: " + this.on("options.neth-ban")).build());
      gui.setItem(11, Items.of(Material.NETHERITE_SWORD).name("&6ᴘᴠᴘ ʙᴀɴ: " + this.on("options.pvp-ban")).build());
      gui.setItem(12, Items.of(Material.END_CRYSTAL).name("&6ᴄʀʏsᴛᴀʟ ᴘᴠᴘ: " + this.on("options.ban-crystal-pvp")).build());
      gui.setItem(13, Items.of(Material.POTION).name("&6ᴘᴏᴛɪᴏɴ ʙᴀɴ").lore("&a▐&7▌ ʟᴍʙ ᴛᴏ ʙᴀɴ/ᴜɴʙᴀɴ ᴘᴏᴛɪᴏɴ ᴇғғᴇᴄᴛs").build());
      gui.setItem(14, Items.of(Material.MACE).name("&6ᴍᴀᴄᴇ").lore("&7ᴏɴᴇ ᴛɪᴍᴇ ᴄʀᴀғᴛ: " + this.on("options.mace-one-time-craft"), "&7ʙᴀɴ ᴛʜᴇ ᴍᴀᴄᴇ: " + this.on("options.ban-mace"), "&7ᴍᴀᴄᴇ sᴛᴜɴs sʜɪᴇʟᴅ: " + this.on("options.mace-stuns-shield"), "", "&a▐&7▌ ʟᴍʙ ғᴏʀ ᴏᴘᴛɪᴏɴ 1", "&7▐&a▌&7 ʀᴍʙ ғᴏʀ ᴏᴘᴛɪᴏɴ 2", "&a ◎&7 ᴅʀᴏᴘ ғᴏʀ ᴏᴘᴛɪᴏɴ 3", "&a ✘&7 sʜɪғᴛ ʟᴍʙ ᴛᴏ ʀᴇsᴇᴛ ᴏɴᴇ ᴛɪᴍᴇ ᴍᴀᴄᴇ").build());
      gui.setItem(15, Items.of(Material.ENDER_PEARL).name("&6ᴘᴇᴀʀʟs").lore("&7ʙᴀɴ ᴘᴇᴀʀʟs: " + this.on("options.ban-pearl"), "&7ʟɪғᴇsᴛᴇᴀʟ ᴘᴇᴀʀʟ: " + this.on("options.lifesteal-pearl")).build());
      gui.setItem(16, Items.of(Material.END_STONE).name("&6ᴅɪᴍᴇɴsɪᴏɴs").lore("&7ᴀʟʟᴏᴡ ɴᴇᴛʜᴇʀ: " + this.on("options.allow-nether"), "&7ᴀʟʟᴏᴡ ᴇɴᴅ: " + this.on("options.allow-end"), "", "&a▐&7▌ ʟᴍʙ ғᴏʀ ᴏᴘᴛɪᴏɴ 1", "&7▐&a▌&7 ʀᴍʙ ғᴏʀ ᴏᴘᴛɪᴏɴ 2").build());
      Items var10002 = Items.of(Material.MACE).name("&6ᴍᴀᴄᴇ ᴄᴏᴏʟᴅᴏᴡɴ");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ᴍᴀᴄᴇ sᴛᴜɴ ᴀғᴛᴇʀ ᴜsᴇ: " + var10006.getInt("numbers.mace-cooldown");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(19, var10002.lore(var10003).build());
      var10002 = Items.of(Material.DIAMOND_SWORD).name("&6sʜᴀʀᴘɴᴇss");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7sʜᴀʀᴘɴᴇss ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.sharpness-level") + "/5";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(20, var10002.lore(var10003).build());
      var10002 = Items.of(Material.DIAMOND_CHESTPLATE).name("&6ᴘʀᴏᴛᴇᴄᴛɪᴏɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴘʀᴏᴛᴇᴄᴛɪᴏɴ ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.protection-level") + "/4";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(21, var10002.lore(var10003).build());
      gui.setItem(22, Items.of(Material.BREWING_STAND).name("&6ᴘᴏᴛɪᴏɴs").lore("&7ʙᴀɴ ᴛɪᴇʀ 2 ᴘᴏᴛɪᴏɴs: " + this.on("options.ban-tier2-potions"), "", "&cɴᴏᴛᴇ: ᴛᴏ ʙᴀɴ sᴘᴇᴄᴇғɪᴄ ᴘᴏᴛɪᴏɴs ᴄʜᴇᴄᴋ ᴛʜᴇ ᴘᴏᴛɪᴏɴ ʙᴀɴ ɪᴄᴏɴ").build());
      gui.setItem(23, Items.of(Material.SPLASH_POTION).name("&6sᴛʀᴇɴɢᴛʜ ʙᴀɴ").lore("&7ʙᴀɴ sᴛʀᴇɴɢᴛʜ ᴘᴏᴛɪᴏɴs: " + this.on("options.ban-strength-potions")).build());
      var10002 = Items.of(Material.WIND_CHARGE).name("&6ᴡɪɴᴅᴄʜᴀʀɢᴇ ᴄᴏᴏʟᴅᴏᴡɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴡɪɴᴅᴄʜᴀʀɢᴇ ᴄᴏᴏʟᴅᴏᴡɴ: " + Settings.num(var10006.getDouble("numbers.windcharge-cooldown"));
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(24, var10002.lore(var10003).build());
      gui.setItem(25, Items.of(Material.NETHER_STAR).name("&6ʜᴇᴀʟᴛʜ ɪɴᴅɪᴄᴀᴛᴏʀ").lore("&7ʙᴜɪʟᴛ-ɪɴ ʜᴇᴀʟᴛʜ ɪɴᴅɪᴄᴀᴛᴏʀ: " + this.on("options.health-indicator")).build());
      var10002 = Items.of(Material.ENDER_PEARL).name("&6ᴇɴᴅᴇʀ ᴘᴇᴀʀʟ ᴄᴏᴏʟᴅᴏᴡɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴘᴇᴀʀʟ ᴄᴏᴏʟᴅᴏᴡɴ: " + var10006.getInt("numbers.pearl-cooldown");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(28, var10002.lore(var10003).build());
      var10002 = Items.of(Material.ENCHANTED_GOLDEN_APPLE).name("&6ᴇɴᴄʜᴀɴᴛᴇᴅ ᴀᴘᴘʟᴇ ᴄᴏᴏʟᴅᴏᴡɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴇɢᴀᴘ ᴄᴏᴏʟᴅᴏᴡɴ: " + var10006.getInt("numbers.egap-cooldown");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(29, var10002.lore(var10003).build());
      gui.setItem(30, Items.of(Material.LEATHER_HELMET).name("&6ɴᴀᴋᴇᴅ ᴘʀᴏᴛᴇᴄᴛɪᴏɴ").lore("&7ɴᴀᴋᴇᴅ ᴘʀᴏᴛᴇᴄᴛɪᴏɴ: " + this.on("options.naked-protection")).build());
      var10002 = Items.of(Material.SHIELD).name("&6sʜɪᴇʟᴅ ᴄᴏᴏʟᴅᴏᴡɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7sʜɪᴇʟᴅ sᴛᴜɴ ᴅᴜʀᴀᴛɪᴏɴ: " + Settings.num(var10006.getDouble("numbers.shield-cooldown"));
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(31, var10002.lore(var10003).build());
      gui.setItem(32, Items.of(Material.VILLAGER_SPAWN_EGG).name("&6ᴠɪʟʟᴀɢᴇʀ ᴋɪʟʟɪɴɢ").lore("&7ʙᴀɴ ᴠɪʟʟᴀɢᴇʀ ᴋɪʟʟɪɴɢ: " + this.on("options.ban-villager-killing")).build());
      gui.setItem(33, Items.of(Material.TNT_MINECART).name("&6ᴛɴᴛ ᴍɪɴᴇᴄᴀʀᴛꜱ").lore("&7ʙᴀɴ ᴛɴᴛ ᴍɪɴᴇᴄᴀʀᴛꜱ: " + this.on("options.ban-minecart")).build());
      var10002 = Items.of(Material.ECHO_SHARD).name("&6ʀɪᴛᴜᴀʟ");
      var10003 = new String[5];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴏʟᴏʀ: " + var10006.getString("ritual.color");
      var10006 = this.s();
      var10003[1] = "&7ᴅᴜʀᴀᴛɪᴏɴ: &6" + var10006.getInt("ritual.duration") + "m";
      var10006 = this.s();
      var10003[2] = "&7ʀᴀᴅɪᴜꜱ: &6" + var10006.getInt("ritual.radius");
      var10003[3] = "";
      var10003[4] = "&7▐&a▌&7 ʀᴍʙ ꜰᴏʀ ᴍᴏʀᴇ ᴏᴘᴛɪᴏɴꜱ";
      gui.setItem(34, var10002.lore(var10003).build());
      gui.setItem(48, Items.of(Material.SPECTRAL_ARROW).name("&6ʟᴀꜱᴛ ᴘᴀɢᴇ").build());
      gui.setItem(49, Items.of(Material.BOOK).name("&6ᴘᴀɢᴇ").lore("&7ᴘᴀɢᴇ: 1").build());
      gui.setItem(50, Items.of(Material.SPECTRAL_ARROW).name("&6ɴᴇxᴛ ᴘᴀɢᴇ").build());
      gui.setItem(53, Items.of(Material.HOPPER).name("&6sᴇᴀʀᴄʜ").lore("&7ᴛʏᴘᴇ ᴀ ǫᴜᴇʀʏ ɪɴ ᴄʜᴀᴛ ᴀғᴛᴇʀ ᴄʟɪᴄᴋɪɴɢ").build());
      Gui.border(gui, Material.ORANGE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openPage2(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.SETTINGS_2), 6, "              &8ᴘᴀɢᴇ 2");
      gui.setItem(0, Items.of(Material.PAPER).name("&6ʜᴇʟᴘ").lore("&7ᴛᴏ ʟɪᴍɪᴛ ᴀɴ ɪᴛᴇᴍ ᴅᴏ /ɪᴛᴇᴍʟɪᴍɪᴛ <ɴᴜᴍ> ᴡʜɪʟᴇ ʜᴏʟᴅɪɴɢ ᴀɴ ɪᴛᴇᴍ", "&7ᴛᴏ sᴛᴀʀᴛ ᴀ ʀɪᴛᴜᴀʟ ᴅᴏ /ʀɪᴛᴜᴀʟ ᴡʜɪʟᴇ ʜᴏʟᴅɪɴɢ ᴀɴ ɪᴛᴇᴍ", "", "&cᴄʀᴇᴅɪᴛs: ғᴀᴋᴇᴍᴏᴏɴ", "&cᴍʏ ᴅɪsᴄᴏʀᴅ: 1ᴄᴀᴛsᴀʀᴇᴄᴏᴏʟ.").build());
      Items var10002 = Items.of(Material.TRIDENT).name("&6ʟᴜɴɢᴇ sᴡᴀᴘ ᴄᴏᴏʟᴅᴏᴡɴ");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ʟᴜɴɢᴇ ᴄᴏᴏʟᴅᴏᴡɴ: " + var10006.getInt("numbers.lunge-swap-cooldown");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(10, var10002.lore(var10003).build());
      gui.setItem(11, Items.of(Material.RED_BED).name("&6ʙᴇᴅ ʙᴏᴍɪɴɢ").lore("&7ʙᴀɴ ʙᴇᴅ ʙᴏᴍɪɴɢ: " + this.on("options.ban-bed-bombing")).build());
      gui.setItem(12, Items.of(Material.SKELETON_SKULL).name("&6sᴘᴇᴄᴛᴀᴛᴏʀ").lore("&7sᴘᴇᴄᴛᴀᴛᴏʀ ᴀғᴛᴇʀ ᴅᴇᴀᴛʜ: " + this.on("options.spec-death")).build());
      gui.setItem(13, Items.of(Material.WHITE_HARNESS).name("&6ʜᴀᴘᴘʏ ɢʜᴀsᴛs").lore("&7ғᴀsᴛᴇʀ ʜᴀᴘᴘʏ ɢʜᴀsᴛs: " + this.on("options.faster-happy-ghast")).build());
      var10002 = Items.of(Material.GOLDEN_APPLE).name("&6ᴀᴘᴘʟᴇ ᴄᴏᴏʟᴅᴏᴡɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ɢᴀᴘ ᴄᴏᴏʟᴅᴏᴡɴ: " + var10006.getInt("numbers.gap-cooldown");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ᴠᴀʟᴜᴇ";
      gui.setItem(14, var10002.lore(var10003).build());
      var10002 = Items.of(Material.COMPASS).name("&6ᴄᴏᴍʙᴀᴛ ʟᴏɢ");
      var10003 = new String[3];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴏᴍʙᴀᴛ ᴛᴀɢ ᴛɪᴍᴇʀ: &6" + var10006.getInt("combat.timer") + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ";
      gui.setItem(15, var10002.lore(var10003).build());
      gui.setItem(16, Items.of(Material.ENDER_CHEST).name("&6ᴇɴᴅᴇʀsᴇᴇ").lore("&7/ᴇɴᴅᴇʀsᴇᴇ <ᴘʟᴀʏᴇʀ>").build());
      var10002 = Items.of(Material.BLAZE_POWDER).name("&6ғɪʀᴇ ᴀsᴘᴇᴄᴛ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ғɪʀᴇ ᴀsᴘᴇᴄᴛ ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.fire-aspect-level") + "/2";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(20, var10002.lore(var10003).build());
      var10002 = Items.of(Material.HEAVY_CORE).name("&6ʙʀᴇᴀᴄʜ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ʙʀᴇᴀᴄʜ ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.breach-level") + "/4";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(21, var10002.lore(var10003).build());
      var10002 = Items.of(Material.MACE).name("&6ᴅᴇɴsɪᴛʏ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴅᴇɴsɪᴛʏ ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.density-level") + "/5";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(22, var10002.lore(var10003).build());
      var10002 = Items.of(Material.BOW).name("&6ᴘᴏᴡᴇʀ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴘᴏᴡᴇʀ ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.power-level") + "/5";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(23, var10002.lore(var10003).build());
      var10002 = Items.of(Material.FEATHER).name("&6ᴘᴜɴᴄʜ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴘᴜɴᴄʜ ʟᴇᴠᴇʟ: " + var10006.getInt("numbers.punch-level") + "/2";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴜᴘɢʀᴀᴅᴇ";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ ᴛᴏ ᴅᴏᴡɴɢʀᴀᴅᴇ";
      gui.setItem(24, var10002.lore(var10003).build());
      gui.setItem(25, Items.of(Material.STRING).name("&6/sᴛʀɪɴɢ").lore("&7ᴀʟʟᴏᴡs ᴛʜᴇ ᴘʟᴀʏᴇʀ ᴛᴏ ᴅᴏ /sᴛʀɪɴɢ " + this.on("options.allow-string-command")).build());
      gui.setItem(19, Items.of(Material.WHITE_BED).name("&6sʟᴇᴇᴘ").lore("&7ᴏɴᴇ ᴘʟᴀʏᴇʀ sʟᴇᴇᴘ " + this.on("options.one-player-sleep")).build());
      gui.setItem(48, Items.of(Material.SPECTRAL_ARROW).name("&6ʙᴀᴄᴋ ᴛᴏ sᴇᴛᴛɪɴɢs").build());
      gui.setItem(49, Items.of(Material.BOOK).name("&6ᴘᴀɢᴇ").lore("&7ᴘᴀɢᴇ: 2").build());
      gui.setItem(50, Items.of(Material.SPECTRAL_ARROW).name("&6ɴᴇxᴛ ᴘᴀɢᴇ").build());
      gui.setItem(53, Items.of(Material.HOPPER).name("&6sᴇᴀʀᴄʜ").lore("&7ᴛʏᴘᴇ ᴀ ǫᴜᴇʀʏ ɪɴ ᴄʜᴀᴛ ᴀғᴛᴇʀ ᴄʟɪᴄᴋɪɴɢ").build());
      Gui.border(gui, Material.YELLOW_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openPage3(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.SETTINGS_3), 6, "              &8ᴘᴀɢᴇ 3");
      gui.setItem(0, Items.of(Material.PAPER).name("&6ʜᴇʟᴘ").lore("&7sʏsᴛᴇᴍs & sᴜʙ-ᴍᴇɴᴜs", "&7ᴄʟɪᴄᴋ ᴀɴʏ ɪᴄᴏɴ ᴛᴏ ᴏᴘᴇɴ ɪᴛs sᴇᴛᴛɪɴɢs", "", "&cᴄʀᴇᴅɪᴛs: ғᴀᴋᴇᴍᴏᴏɴ").build());
      Items var10002 = Items.of(Material.COMPASS).name("&6ᴄᴏᴍʙᴀᴛ");
      String[] var10003 = new String[5];
      Settings var10006 = this.s();
      var10003[0] = "&7ᴛᴀɢ ᴛɪᴍᴇʀ: &6" + var10006.getInt("combat.timer") + "s";
      var10003[1] = "&7ɴᴏ ʀᴇsᴛᴏᴄᴋ: " + this.on("combat.no-restock");
      var10003[2] = "&7ᴋɪʟʟ ᴏɴ ǫᴜɪᴛ: " + this.on("combat.kill-on-quit");
      var10003[3] = "";
      var10003[4] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ";
      gui.setItem(10, var10002.lore(var10003).build());
      gui.setItem(11, Items.of(Material.MACE).name("&6ᴅᴀᴍᴀɢᴇ ʟɪᴍɪᴛᴇʀ").lore("&7ᴍᴀᴄᴇ/sᴘᴇᴀʀ ᴅᴀᴍᴀɢᴇ ᴄᴀᴘ: " + this.on("mace-damage-limiter.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(12, Items.of(Material.GOLDEN_APPLE).name("&6ɢᴏʟᴅᴇɴ ʜᴇᴀᴅs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("golden-heads.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(13, Items.of(Material.CHEST).name("&6ᴋɪᴛs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.kits().all().size(), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(14, Items.of(Material.CRAFTING_TABLE).name("&6ᴄᴜsᴛᴏᴍ ʀᴇᴄɪᴘᴇs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.recipes().all().size(), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(15, Items.of(Material.ANVIL).name("&6ᴀɴᴠɪʟ ʀᴇᴄɪᴘᴇs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.anvilRecipes().all().size(), "&7ᴜsᴇ &6/sᴍᴘᴜᴛɪʟs ᴀɴᴠɪʟ <ɴᴀᴍᴇ>").build());
      gui.setItem(16, Items.of(Material.FURNACE).name("&6sᴍᴇʟᴛ ʀᴇᴄɪᴘᴇs").lore("&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.recipes().allSmelt().size(), "&7ᴜsᴇ &6/sᴍᴘᴜᴛɪʟs sᴍᴇʟᴛ <ɴᴀᴍᴇ>").build());
      gui.setItem(19, Items.of(Material.SPYGLASS).name("&6ᴍᴏᴅ ʙʟᴏᴄᴋᴇʀ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("mod-blocker.enabled"), "&7ᴄᴀᴛᴀʟᴏɢ: &6" + this.plugin.modCatalog().all().size() + " ᴍᴏᴅs", "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(20, Items.of(Material.IRON_BARS).name("&6ᴀɴᴛɪ-ᴄʜᴇᴀᴛ").lore("&7ᴀɴᴛɪ ᴀʟᴛ: " + this.on("new-features.anti-alt"), "&7ᴀɴᴛɪ ᴠᴘɴ: " + this.on("new-features.anti-vpn"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(21, Items.of(Material.NETHERITE_INGOT).name("&6ɴᴇᴛʜᴇʀɪᴛᴇ ʙᴀɴ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("options.neth-ban"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6sᴇʀᴠᴇʀ").lore("&7ᴍᴀɪɴᴛᴇɴᴀɴᴄᴇ: " + this.on("maintenance.enabled"), "&7ᴄʜᴀᴛ ғɪʟᴛᴇʀ: " + this.on("chat-filter.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(23, Items.of(Material.ENDER_PEARL).name("&6ᴛᴇʟᴇᴘᴏʀᴛ").lore("&7ᴛᴘᴀ: " + this.on("teleport.tpa-enabled"), "&7ʀᴛᴘ: " + this.on("teleport.rtp-enabled"), "&7ʙᴀᴄᴋ: " + this.on("teleport.back-enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(24, Items.of(Material.BUNDLE).name("&6ʟᴏᴏᴛ ʙᴏxᴇs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("loot-boxes.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      var10002 = Items.of(Material.ECHO_SHARD).name("&6ʀɪᴛᴜᴀʟ");
      var10003 = new String[5];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴏʟᴏʀ: " + var10006.getString("ritual.color");
      var10006 = this.s();
      var10003[1] = "&7ᴅᴜʀᴀᴛɪᴏɴ: &6" + var10006.getInt("ritual.duration") + "m";
      var10006 = this.s();
      var10003[2] = "&7ʀᴀᴅɪᴜs: &6" + var10006.getInt("ritual.radius");
      var10003[3] = "";
      var10003[4] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ";
      gui.setItem(25, var10002.lore(var10003).build());
      var10002 = Items.of(Material.COBWEB).name("&6ᴄᴏʙᴡᴇʙ ᴅᴇᴄᴀʏ");
      var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("new-features.cobweb-decay"), null, null, null, null};
      var10006 = this.s();
      var10003[1] = "&7ᴅᴇᴄᴀʏ ᴀꜰᴛᴇʀ: &6" + var10006.getInt("new-features.cobweb-decay-seconds") + "s";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      var10003[4] = "&7▐&a▌&7 ʀᴍʙ +ꜱ &7/ ꜱʜɪꜰᴛ ʀᴍʙ -ꜱ";
      gui.setItem(28, var10002.lore(var10003).build());
      gui.setItem(29, Items.of(Material.FIRE_CHARGE).name("&6ꜰɪʀᴇ sᴘʀᴇᴀᴅ").lore("&7ᴅɪsᴀʙʟᴇ ꜰɪʀᴇ sᴘʀᴇᴀᴅ: " + this.on("new-features.disable-fire-spread"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(30, Items.of(Material.PHANTOM_MEMBRANE).name("&6ᴘʜᴀɴᴛᴏᴍs").lore("&7ᴅɪsᴀʙʟᴇ ᴘʜᴀɴᴛᴏᴍs: " + this.on("new-features.disable-phantoms"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(31, Items.of(Material.ENDER_PEARL).name("&6sᴛᴀsɪs ᴄʜᴀᴍʙᴇʀ").lore("&7ʙᴀɴ sᴛᴀsɪs: " + this.on("new-features.ban-stasis-chamber"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(32, Items.of(Material.WRITABLE_BOOK).name("&6ɪɴᴠᴇɴᴛᴏʀʏ ʀᴏʟʟʙᴀᴄᴋ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("new-features.inventory-rollback"), "&7/ɪɴᴠʀᴏʟʟʙᴀᴄᴋ <ᴘʟᴀʏᴇʀ>", "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.SKELETON_SKULL).name("&6ᴍᴏʙ ʜᴇᴀᴅ ᴅʀᴏᴘs");
      var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("player-head-drop.enabled"), null, null, null};
      FileConfiguration var13 = this.plugin.getConfig();
      var10003[1] = "&7ᴄʜᴀɴᴄᴇ: &6" + var13.getDouble("player-head-drop.chance");
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(33, var10002.lore(var10003).build());
      gui.setItem(34, Items.of(Material.STRING).name("&6/sᴛʀɪɴɢ").lore("&7ᴀʟʟᴏᴡ /sᴛʀɪɴɢ: " + this.on("options.allow-string-command"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(38, Items.of(Material.COMMAND_BLOCK).name("&6ᴄᴏᴍᴍᴀɴᴅs").lore("&7ᴛᴏɢɢʟᴇ ᴇᴠᴇʀʏ sᴍᴘᴜᴛɪʟs ᴄᴏᴍᴍᴀɴᴅ", "&7ᴇɴᴀʙʟᴇᴅ / ᴅɪsᴀʙʟᴇᴅ", "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(40, Items.of(Material.LEAD).name("&6ᴜᴛɪʟɪᴛɪᴇs").lore("&7ʀᴇᴘᴀɪʀ ᴄᴅ, ғʟʏ sᴘᴇᴇᴅ, ᴍᴏᴛᴅ,", "&7ᴅᴇᴀᴛʜ ᴄᴏᴏʀᴅs, ɴɪᴄᴋ ᴍᴀx ʟᴇɴ", "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(42, Items.of(Material.DIAMOND_PICKAXE).name("&6ᴛʀᴇᴇ & ᴠᴇɪɴ ᴍɪɴᴇʀ").lore("&7ᴛʀᴇᴇ: " + this.on("tree-miner.enabled"), "&7ᴠᴇɪɴ: " + this.on("vein-miner.enabled"), "&7ʙʀᴇᴡɪɴɢ: " + this.on("brewing-recipes.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(48, Items.of(Material.SPECTRAL_ARROW).name("&6ʟᴀꜱᴛ ᴘᴀɢᴇ").build());
      gui.setItem(49, Items.of(Material.BOOK).name("&6ᴘᴀɢᴇ").lore("&7ᴘᴀɢᴇ: 3").build());
      gui.setItem(50, Items.of(Material.SPECTRAL_ARROW).name("&6ɴᴇxᴛ ᴘᴀɢᴇ").build());
      gui.setItem(53, Items.of(Material.HOPPER).name("&6sᴇᴀʀᴄʜ").lore("&7ᴛʏᴘᴇ ᴀ ǫᴜᴇʀʏ ɪɴ ᴄʜᴀᴛ ᴀғᴛᴇʀ ᴄʟɪᴄᴋɪɴɢ").build());
      Gui.border(gui, Material.PURPLE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openPage4(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.SETTINGS_4), 6, "              &8ᴘᴀɢᴇ 4");
      gui.setItem(0, Items.of(Material.PAPER).name("&6ʜᴇʟᴘ").lore("&7ᴡᴏʀʟᴅ ʀᴜʟᴇs & ǫᴜɪᴄᴋ ᴛᴏɢɢʟᴇs", "&8ʀᴏᴡ 1 : ᴡᴏʀʟᴅ ʀᴜʟᴇs", "&8ʀᴏᴡ 2 : ɢʀɪᴇғɪɴɢ ʙᴀɴs", "&8ʀᴏᴡ 3 : ᴄᴏᴍʙᴀᴛ ᴄᴏᴏʟᴅᴏᴡɴs", "&8ʀᴏᴡ 4 : ᴇɴᴛɪᴛɪᴇs & ᴍɪsᴄ").build());
      gui.setItem(9, Items.of(Material.GRASS_BLOCK).name("&e&lᴡᴏʀʟᴅ").lore("&7ᴡᴏʀʟᴅ ʀᴜʟᴇs & ᴘᴇʀᴍɪssɪᴏɴs").build());
      gui.setItem(18, Items.of(Material.IRON_BARS).name("&c&lʙᴀɴs").lore("&7ᴘʀᴏᴛᴇᴄᴛɪᴏɴs & ɢʀɪᴇғɪɴɢ ʙᴀɴs").build());
      gui.setItem(27, Items.of(Material.CLOCK).name("&b&lᴄᴏᴏʟᴅᴏᴡɴs").lore("&7ᴄᴏᴍʙᴀᴛ ᴄᴏᴏʟᴅᴏᴡɴs").build());
      gui.setItem(36, Items.of(Material.SKELETON_SKULL).name("&d&lᴍɪsᴄ").lore("&7ᴇɴᴛɪᴛʏ / ᴅᴇᴀᴛʜ ʙᴇʜᴀᴠɪᴏᴜʀ").build());
      gui.setItem(10, Items.of(Material.GRASS_BLOCK).name("&6ʙʟᴏᴄᴋ ᴘʟᴀᴄɪɴɢ").lore("&7ᴀʟʟᴏᴡ ʙʟᴏᴄᴋ ᴘʟᴀᴄɪɴɢ: " + this.on("world.block-placing"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(11, Items.of(Material.IRON_PICKAXE).name("&6ʙʟᴏᴄᴋ ʙʀᴇᴀᴋɪɴɢ").lore("&7ᴀʟʟᴏᴡ ʙʟᴏᴄᴋ ʙʀᴇᴀᴋɪɴɢ: " + this.on("world.block-breaking"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(12, Items.of(Material.ZOMBIE_HEAD).name("&6ᴍᴏʙ sᴘᴀᴡɴɪɴɢ").lore("&7ᴀʟʟᴏᴡ ɴᴀᴛᴜʀᴀʟ sᴘᴀᴡɴɪɴɢ: " + this.on("world.mob-spawning"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(13, Items.of(Material.CREEPER_HEAD).name("&6ᴍᴏʙ ɢʀɪᴇғɪɴɢ").lore("&7ᴀʟʟᴏᴡ ᴍᴏʙ ɢʀɪᴇғɪɴɢ: " + this.on("world.mob-griefing"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(14, Items.of(Material.SHIELD).name("&6sʜɪᴇʟᴅ ᴛᴏɢɢʟᴇ").lore("&7sʜɪᴇʟᴅs ᴀʟʟᴏᴡᴇᴅ: " + this.on("shield.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(15, Items.of(Material.WHITE_BED).name("&6ᴏɴᴇ-ᴘʟᴀʏᴇʀ sʟᴇᴇᴘ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("options.one-player-sleep"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(16, Items.of(Material.END_STONE).name("&6ᴅɪᴍᴇɴsɪᴏɴs").lore("&7ᴀʟʟᴏᴡ ɴᴇᴛʜᴇʀ: " + this.on("options.allow-nether"), "&7ᴀʟʟᴏᴡ ᴇɴᴅ: " + this.on("options.allow-end"), "", "&a▐&7▌ ʟᴍʙ ɴᴇᴛʜᴇʀ", "&7▐&a▌&7 ʀᴍʙ ᴇɴᴅ").build());
      gui.setItem(19, Items.of(Material.VILLAGER_SPAWN_EGG).name("&6ᴠɪʟʟᴀɢᴇʀ ᴋɪʟʟɪɴɢ").lore("&7ʙᴀɴɴᴇᴅ: " + this.on("options.ban-villager-killing"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(20, Items.of(Material.RED_BED).name("&6ʙᴇᴅ ʙᴏᴍʙɪɴɢ").lore("&7ʙᴀɴɴᴇᴅ: " + this.on("options.ban-bed-bombing"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(21, Items.of(Material.TNT_MINECART).name("&6ᴛɴᴛ ᴍɪɴᴇᴄᴀʀᴛs").lore("&7ʙᴀɴɴᴇᴅ: " + this.on("options.ban-minecart"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(22, Items.of(Material.LEATHER_HELMET).name("&6ɴᴀᴋᴇᴅ ᴘʀᴏᴛᴇᴄᴛɪᴏɴ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("options.naked-protection"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.WRITTEN_BOOK).name("&6ʙᴏᴏᴋ ʟɪᴍɪᴛ");
      String[] var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("book-limit.enabled"), null, null, null, null};
      Settings var10006 = this.s();
      var10003[1] = "&7ᴍᴀx ᴘᴀɢᴇꜱ: &6" + var10006.getInt("book-limit.max-book-pages");
      var10006 = this.s();
      var10003[2] = "&7ᴍᴀx ᴄʜᴀʀꜱ/ᴘᴀɢᴇ: &6" + var10006.getInt("book-limit.max-page-length");
      var10003[3] = "";
      var10003[4] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(23, var10002.lore(var10003).build());
      gui.setItem(24, Items.of(Material.NETHER_STAR).name("&6ʜᴇᴀʟᴛʜ ɪɴᴅɪᴄᴀᴛᴏʀ").lore("&7ʙᴇʟᴏᴡ-ɴᴀᴍᴇ ʜᴘ: " + this.on("options.health-indicator"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(25, Items.of(Material.SKELETON_SKULL).name("&6sᴘᴇᴄᴛᴀᴛᴏʀ ᴏɴ ᴅᴇᴀᴛʜ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("options.spec-death"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.WIND_CHARGE).name("&6ᴡɪɴᴅᴄʜᴀʀɢᴇ ᴄᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + Settings.num(var10006.getDouble("numbers.windcharge-cooldown")) + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +.5";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -.5";
      gui.setItem(28, var10002.lore(var10003).build());
      var10002 = Items.of(Material.SHIELD).name("&6sʜɪᴇʟᴅ sᴛᴜɴ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴅᴜʀᴀᴛɪᴏɴ: &6" + Settings.num(var10006.getDouble("numbers.shield-cooldown")) + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -1";
      gui.setItem(29, var10002.lore(var10003).build());
      var10002 = Items.of(Material.GOLDEN_APPLE).name("&6ᴀᴘᴘʟᴇ ᴄᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + var10006.getInt("numbers.gap-cooldown") + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -1";
      gui.setItem(30, var10002.lore(var10003).build());
      var10002 = Items.of(Material.ENCHANTED_GOLDEN_APPLE).name("&6ᴇɢᴀᴘ ᴄᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + var10006.getInt("numbers.egap-cooldown") + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -1";
      gui.setItem(31, var10002.lore(var10003).build());
      var10002 = Items.of(Material.ENDER_PEARL).name("&6ᴘᴇᴀʀʟ ᴄᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + var10006.getInt("numbers.pearl-cooldown") + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -1";
      gui.setItem(32, var10002.lore(var10003).build());
      var10002 = Items.of(Material.APPLE).name("&6/ʜᴇᴀʟ ᴄᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + var10006.getInt("heal.cooldown-seconds") + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -1";
      gui.setItem(33, var10002.lore(var10003).build());
      var10002 = Items.of(Material.MACE).name("&6ᴍᴀᴄᴇ ᴄᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7sᴛᴜɴ ᴀғᴛᴇʀ ᴜsᴇ: &6" + var10006.getInt("numbers.mace-cooldown") + "s";
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -1";
      gui.setItem(34, var10002.lore(var10003).build());
      gui.setItem(37, Items.of(Material.WHITE_HARNESS).name("&6ғᴀsᴛ ʜᴀᴘᴘʏ ɢʜᴀsᴛs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("options.faster-happy-ghast"), "&8ᴏɴʟʏ ᴡʜɪʟᴇ ʀɪᴅᴅᴇɴ", "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(38, Items.of(Material.PHANTOM_MEMBRANE).name("&6ᴅɪsᴀʙʟᴇ ᴘʜᴀɴᴛᴏᴍs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("new-features.disable-phantoms"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.COBWEB).name("&6ᴄᴏʙᴡᴇʙ ᴅᴇᴄᴀʏ");
      var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("new-features.cobweb-decay"), null, null, null, null, null};
      var10006 = this.s();
      var10003[1] = "&7ᴅᴇᴄᴀʏ ᴀꜰᴛᴇʀ: &6" + var10006.getInt("new-features.cobweb-decay-seconds") + "s";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      var10003[4] = "&7▐&a▌&7 ʀᴍʙ +5s";
      var10003[5] = "&csʜɪғᴛ ʀᴍʙ -5s";
      gui.setItem(39, var10002.lore(var10003).build());
      gui.setItem(40, Items.of(Material.FIRE_CHARGE).name("&6ꜰɪʀᴇ sᴘʀᴇᴀᴅ").lore("&7ᴅɪsᴀʙʟᴇᴅ: " + this.on("new-features.disable-fire-spread"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(41, Items.of(Material.ENDER_PEARL).name("&6sᴛᴀsɪs ᴄʜᴀᴍʙᴇʀ").lore("&7ʙᴀɴɴᴇᴅ: " + this.on("new-features.ban-stasis-chamber"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(42, Items.of(Material.WRITABLE_BOOK).name("&6ɪɴᴠ ʀᴏʟʟʙᴀᴄᴋ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("new-features.inventory-rollback"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.SKELETON_SKULL).name("&6ᴍᴏʙ ʜᴇᴀᴅ ᴅʀᴏᴘs");
      var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("player-head-drop.enabled"), null, null, null};
      FileConfiguration var30 = this.plugin.getConfig();
      var10003[1] = "&7ᴄʜᴀɴᴄᴇ: &6" + var30.getDouble("player-head-drop.chance");
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(43, var10002.lore(var10003).build());
      gui.setItem(48, Items.of(Material.SPECTRAL_ARROW).name("&6ʟᴀꜱᴛ ᴘᴀɢᴇ").build());
      gui.setItem(49, Items.of(Material.BOOK).name("&6ᴘᴀɢᴇ").lore("&7ᴘᴀɢᴇ: 4").build());
      gui.setItem(53, Items.of(Material.HOPPER).name("&6sᴇᴀʀᴄʜ").lore("&7ᴛʏᴘᴇ ᴀ ǫᴜᴇʀʏ ɪɴ ᴄʜᴀᴛ ᴀғᴛᴇʀ ᴄʟɪᴄᴋɪɴɢ").build());
      Gui.border(gui, Material.LIME_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openModBlocker(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.MOD_BLOCKER), 3, "          &8ᴍᴏᴅ ʙʟᴏᴄᴋᴇʀ");
      Items var10002 = Items.of(Material.SPYGLASS).name("&6ᴇɴᴀʙʟᴇᴅ");
      String[] var10003 = new String[3];
      String var10006 = this.on("mod-blocker.enabled");
      var10003[0] = "&7ᴍᴏᴅ ʙʟᴏᴄᴋᴇʀ: " + var10006;
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(10, var10002.lore(var10003).build());
      var10002 = Items.of(Material.OAK_SIGN).name("&6ᴛʀᴀɴsʟᴀᴛɪᴏɴ ᴄʜᴇᴄᴋ");
      var10003 = new String[4];
      var10006 = this.on("mod-blocker.translation-check");
      var10003[0] = "&7sɪɢɴ-ᴘᴀᴄᴋᴇᴛ ᴅᴇᴛᴇᴄᴛɪᴏɴ: " + var10006;
      var10003[1] = "&8ʀᴇǫᴜɪʀᴇs ᴘᴀᴄᴋᴇᴛᴇᴠᴇɴᴛs";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(11, var10002.lore(var10003).build());
      var10002 = Items.of(Material.WRITABLE_BOOK).name("&6ᴄᴀᴛᴀʟᴏɢ");
      var10003 = new String[3];
      int var12 = this.plugin.modCatalog().all().size();
      var10003[0] = "&7ᴇɴᴛʀɪᴇs: &6" + var12;
      var10003[1] = "&7ᴇᴅɪᴛ &6cheats.yml";
      var10003[2] = "&7ᴛʜᴇɴ &6/sᴍᴘᴜᴛɪʟs ʀᴇʟᴏᴀᴅ";
      gui.setItem(12, var10002.lore(var10003).build());
      var10002 = Items.of(Material.PAPER).name("&6ᴋɪᴄᴋ ᴍᴇssᴀɢᴇ");
      var10003 = new String[3];
      String var13 = this.s().getString("mod-blocker.translation-key");
      var10003[0] = "&7ᴋᴇʏ: &6" + var13;
      var13 = this.s().getString("mod-blocker.translation-fallback");
      var10003[1] = "&7ғᴀʟʟʙᴀᴄᴋ: &f" + var13;
      var10003[2] = "&8ᴜsᴇs ᴍɪɴᴇᴄʀᴀꜰᴛ ᴛʀᴀɴsʟᴀᴛɪᴏɴ ᴋᴇʏs";
      gui.setItem(13, var10002.lore(var10003).build());
      gui.setItem(14, Items.of(Material.NAME_TAG).name("&6ᴅᴇꜰᴀᴜʟᴛ ᴘᴜɴɪsʜᴍᴇɴᴛs").lore("&7ᴄᴏᴍᴍᴀɴᴅs ᴡʜᴇɴ ᴀ ᴍᴏᴅ ʜᴀs ɴᴏɴᴇ:", this.summarizeList(this.plugin.getConfig().getStringList("mod-blocker.default-punishments"))).build());
      var10002 = Items.of(Material.CHAIN).name("&6ʙʀᴀɴᴅ / ᴄʜᴀɴɴᴇʟ");
      var10003 = new String[3];
      int var15 = this.plugin.getConfig().getStringList("mod-blocker.blocked-brands").size();
      var10003[0] = "&7ʙʀᴀɴᴅs: &6" + var15;
      var15 = this.plugin.getConfig().getStringList("mod-blocker.blocked-channels").size();
      var10003[1] = "&7ᴄʜᴀɴɴᴇʟs: &6" + var15;
      var10003[2] = "&8ʟᴇɢᴀᴄʏ ʟɪsᴛs — ᴄᴀᴛᴀʟᴏɢ ᴛᴀᴋᴇs ᴘʀɪᴏʀɪᴛʏ";
      gui.setItem(15, var10002.lore(var10003).build());
      gui.setItem(16, Items.of(Material.REDSTONE_TORCH).name("&6ᴘᴀᴄᴋᴇᴛᴇᴠᴇɴᴛs sᴛᴀᴛᴜs").lore(this.plugin.getServer().getPluginManager().getPlugin("packetevents") != null ? "&aɪɴsᴛᴀʟʟᴇᴅ" : "&cɴᴏᴛ ɪɴsᴛᴀʟʟᴇᴅ", "&8sɪɢɴ ᴘᴀᴄᴋᴇᴛ ᴄʜᴇᴄᴋs ʀᴇǫᴜɪʀᴇ ɪᴛ").build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.LIGHT_BLUE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   private ItemStack buildAntiXrayTile() {
      return Items.of(Material.IRON_PICKAXE).name("&6ᴀɴᴛɪ-xʀᴀʏ").lore("&7ᴄʜᴜɴᴋ-ᴘᴀᴄᴋᴇᴛ ᴏʙꜰᴜsᴄᴀᴛɪᴏɴ: " + this.on("anti-xray.enabled"), "&7ʜɪᴅᴇs ꜰᴜʟʟʏ ᴇɴᴄʟᴏsᴇᴅ ᴏʀᴇs", "&7ʀᴇᴠᴇᴀʟs ᴏʀᴇs ᴡʜᴇɴ ᴍɪɴɪɴɢ ɴᴇᴀʀʙʏ", "&8ʀᴇǫᴜɪʀᴇs ᴘᴀᴄᴋᴇᴛᴇᴠᴇɴᴛs", "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build();
   }

   public void openEnchantCaps(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.ENCHANT_CAPS), 3, "          &8ᴇɴᴄʜᴀɴᴛ ᴄᴀᴘs");
      gui.setItem(10, this.cap(Material.DIAMOND_SWORD, "&6sʜᴀʀᴘɴᴇss", "numbers.sharpness-level", 5));
      gui.setItem(11, this.cap(Material.DIAMOND_CHESTPLATE, "&6ᴘʀᴏᴛᴇᴄᴛɪᴏɴ", "numbers.protection-level", 4));
      gui.setItem(12, this.cap(Material.BLAZE_POWDER, "&6ꜰɪʀᴇ ᴀsᴘᴇᴄᴛ", "numbers.fire-aspect-level", 2));
      gui.setItem(13, this.cap(Material.HEAVY_CORE, "&6ʙʀᴇᴀᴄʜ", "numbers.breach-level", 4));
      gui.setItem(14, this.cap(Material.MACE, "&6ᴅᴇɴsɪᴛʏ", "numbers.density-level", 5));
      gui.setItem(15, this.cap(Material.BOW, "&6ᴘᴏᴡᴇʀ", "numbers.power-level", 5));
      gui.setItem(16, this.cap(Material.FEATHER, "&6ᴘᴜɴᴄʜ", "numbers.punch-level", 2));
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.LIGHT_BLUE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   private ItemStack cap(Material material, String name, String key, int max) {
      Items var10000 = Items.of(material).name(name);
      String[] var10001 = new String[4];
      int var10004 = this.s().getInt(key);
      var10001[0] = "&7ᴍᴀx ʟᴇᴠᴇʟ: &6" + var10004 + "/" + max;
      var10001[1] = "";
      var10001[2] = "&a▌&7▌ ʟᴍʙ +1";
      var10001[3] = "&7▌&a▌ ʀᴍʙ -1";
      return var10000.lore(var10001).build();
   }

   private String summarizeList(List<String> list) {
      if (list.isEmpty()) {
         return "&8(none)";
      } else {
         String first = (String)list.get(0);
         if (first.length() > 40) {
            first = first.substring(0, 37) + "...";
         }

         return list.size() == 1 ? "&f- &f" + first : "&f- &f" + first + " &7(+" + (list.size() - 1) + " more)";
      }
   }

   public void openNetheriteBan(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.NETHERITE_BAN), 3, "          &8ɴᴇᴛʜᴇʀɪᴛᴇ ʙᴀɴ");
      gui.setItem(10, Items.of(Material.NETHERITE_INGOT).name("&6ᴇɴᴀʙʟᴇᴅ").lore("&7ɴᴇᴛʜᴇʀɪᴛᴇ ʙᴀɴ: " + this.on("options.neth-ban"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(12, Items.of(Material.ANVIL).name("&6ʙʟᴏᴄᴋ ᴀɴᴠɪʟ").lore("&7ᴀɴᴠɪʟ ᴜᴘɢʀᴀᴅᴇs: " + this.on("netherite-ban.block-anvil"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(13, Items.of(Material.SMITHING_TABLE).name("&6ʙʟᴏᴄᴋ sᴍɪᴛʜɪɴɢ").lore("&7sᴍɪᴛʜɪɴɢ ᴜᴘɢʀᴀᴅᴇs: " + this.on("netherite-ban.block-smithing"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(14, Items.of(Material.NETHERITE_CHESTPLATE).name("&6sᴛʀɪᴘ ᴡᴏʀɴ ᴏɴ ᴊᴏɪɴ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("netherite-ban.strip-worn"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(15, Items.of(Material.NETHERITE_SWORD).name("&6sᴛʀɪᴘ ɪɴᴠᴇɴᴛᴏʀʏ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("netherite-ban.strip-inventory"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.BLACK_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openTeleport(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.TELEPORT), 3, "          &8ᴛᴇʟᴇᴘᴏʀᴛ");
      Items var10002 = Items.of(Material.ENDER_PEARL).name("&6/ᴛᴘᴀ");
      String[] var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("teleport.tpa-enabled"), null, null, null, null};
      Settings var10006 = this.s();
      var10003[1] = "&7ᴛɪᴍᴇᴏᴜᴛ: &6" + var10006.getInt("teleport.tpa-timeout-seconds") + "s";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      var10003[4] = "&7▐&a▌&7 ʀᴍʙ +5s &7/ ꜱʜɪꜰᴛ ʀᴍʙ -5s";
      gui.setItem(10, var10002.lore(var10003).build());
      var10002 = Items.of(Material.COMPASS).name("&6/ʀᴛᴘ");
      var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("teleport.rtp-enabled"), null, null, null, null, null};
      var10006 = this.s();
      var10003[1] = "&7ᴍɪɴ: &6" + var10006.getInt("teleport.rtp-min-radius");
      var10006 = this.s();
      var10003[2] = "&7ᴍᴀx: &6" + var10006.getInt("teleport.rtp-max-radius");
      var10006 = this.s();
      var10003[3] = "&7ᴄᴏᴏʟᴅᴏᴡɴ: &6" + var10006.getInt("teleport.rtp-cooldown-seconds") + "s";
      var10003[4] = "";
      var10003[5] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(12, var10002.lore(var10003).build());
      var10002 = Items.of(Material.SNOWBALL).name("&6ʀᴛᴘ ᴍɪɴ ʀᴀᴅɪᴜs");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴠᴀʟᴜᴇ: &6" + var10006.getInt("teleport.rtp-min-radius");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +100";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -100";
      gui.setItem(13, var10002.lore(var10003).build());
      var10002 = Items.of(Material.SLIME_BALL).name("&6ʀᴛᴘ ᴍᴀx ʀᴀᴅɪᴜs");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴠᴀʟᴜᴇ: &6" + var10006.getInt("teleport.rtp-max-radius");
      var10003[1] = "";
      var10003[2] = "&a▐&7▌ ʟᴍʙ +500";
      var10003[3] = "&7▐&a▌&7 ʀᴍʙ -500";
      gui.setItem(14, var10002.lore(var10003).build());
      gui.setItem(15, Items.of(Material.CLOCK).name("&6/ʙᴀᴄᴋ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("teleport.back-enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.CYAN_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openServer(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.SERVER), 3, "          &8sᴇʀᴠᴇʀ");
      gui.setItem(10, Items.of(Material.BARRIER).name("&6ᴍᴀɪɴᴛᴇɴᴀɴᴄᴇ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("maintenance.enabled"), "&7ᴋɪᴄᴋs ɴᴏɴ-ᴀᴅᴍɪɴs ᴡʜᴇɴ ᴏɴ", "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.WRITABLE_BOOK).name("&6ᴄʜᴀᴛ ғɪʟᴛᴇʀ");
      String[] var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("chat-filter.enabled"), null, null, null, null};
      FileConfiguration var10006 = this.plugin.getConfig();
      var10003[1] = "&7ᴡᴏʀᴅs: &6" + var10006.getStringList("chat-filter.words").size();
      var10003[2] = "&8ᴇᴅɪᴛ &6config.yml → chat-filter.words";
      var10003[3] = "";
      var10003[4] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(11, var10002.lore(var10003).build());
      var10002 = Items.of(Material.PAPER).name("&6ᴋɪᴄᴋ ᴍᴇssᴀɢᴇ");
      var10003 = new String[2];
      Settings var5 = this.s();
      var10003[0] = "&f" + var5.getString("maintenance.kick-message");
      var10003[1] = "&8ᴇᴅɪᴛ ɪɴ &6config.yml";
      gui.setItem(13, var10002.lore(var10003).build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.RED_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openLootBoxes(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.LOOT_BOXES), 3, "          &8ʟᴏᴏᴛ ʙᴏxᴇs");
      gui.setItem(10, Items.of(Material.BUNDLE).name("&6ᴇɴᴀʙʟᴇᴅ").lore("&7ʟᴏᴏᴛ ʙᴏxᴇs: " + this.on("loot-boxes.enabled"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.NETHERITE_INGOT).name("&6ᴀɴᴄɪᴇɴᴛ ʙᴏx");
      String[] var10003 = new String[4];
      FileConfiguration var10006 = this.plugin.getConfig();
      var10003[0] = "&7ᴄᴏɴᴛᴇɴᴛs: &6" + var10006.getStringList("loot-boxes.ancient-box.contents").size();
      var10003[1] = "&8ᴇᴅɪᴛ ɪɴ &6config.yml";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɢɪᴠᴇ ᴏɴᴇ";
      gui.setItem(12, var10002.lore(var10003).build());
      var10002 = Items.of(Material.TIPPED_ARROW).name("&6ᴛɪᴘᴘᴇᴅ ᴀʀʀᴏᴡ ʙᴏx");
      var10003 = new String[4];
      var10006 = this.plugin.getConfig();
      var10003[0] = "&7ᴄᴏɴᴛᴇɴᴛs: &6" + var10006.getStringList("loot-boxes.tipped-arrow-box.contents").size();
      var10003[1] = "&8ᴇᴅɪᴛ ɪɴ &6config.yml";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɢɪᴠᴇ ᴏɴᴇ";
      gui.setItem(13, var10002.lore(var10003).build());
      var10002 = Items.of(Material.DIAMOND).name("&6ɪᴛᴇᴍ ʙᴏx");
      var10003 = new String[4];
      var10006 = this.plugin.getConfig();
      var10003[0] = "&7ᴄᴏɴᴛᴇɴᴛs: &6" + var10006.getStringList("loot-boxes.item-box.contents").size();
      var10003[1] = "&8ᴇᴅɪᴛ ɪɴ &6config.yml";
      var10003[2] = "";
      var10003[3] = "&a▐&7▌ ʟᴍʙ ᴛᴏ ɢɪᴠᴇ ᴏɴᴇ";
      gui.setItem(14, var10002.lore(var10003).build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.MAGENTA_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openCommands(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.COMMANDS), 6, "            &8ᴄᴏᴍᴍᴀɴᴅs");
      gui.setItem(4, Items.of(Material.PAPER).name("&6ᴇᴠᴇʀʏ sᴍᴘᴜᴛɪʟs ᴄᴏᴍᴍᴀɴᴅ").lore("&7ᴛᴏɢɢʟᴇ ᴇᴀᴄʜ ᴄᴏᴍᴍᴀɴᴅ ᴏɴ/ᴏғғ", "&7ᴀᴅᴍɪɴs ᴀʟᴡᴀʏs ʙʏᴘᴀss ᴅɪsᴀʙʟᴇᴅ ᴄᴏᴍᴍᴀɴᴅs").build());
      int[] contentSlots = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

      for(int i = 0; i < COMMAND_ICONS.length && i < contentSlots.length; ++i) {
         String name = COMMAND_ICONS[i][0];

         Material icon;
         try {
            icon = Material.valueOf(COMMAND_ICONS[i][1]);
         } catch (IllegalArgumentException var8) {
            icon = Material.PAPER;
         }

         boolean on = this.plugin.commandGate().enabled(name);
         gui.setItem(contentSlots[i], Items.of(icon).name((on ? "&a" : "&c") + "/" + name).lore("&7sᴛᴀᴛᴜs: " + (on ? "&aᴇɴᴀʙʟᴇᴅ" : "&cᴅɪsᴀʙʟᴇᴅ"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      }

      gui.setItem(49, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.LIGHT_BLUE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public static String commandNameForSlot(int slot) {
      int[] contentSlots = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

      for(int i = 0; i < contentSlots.length && i < COMMAND_ICONS.length; ++i) {
         if (contentSlots[i] == slot) {
            return COMMAND_ICONS[i][0];
         }
      }

      return null;
   }

   public void openMining(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.MINING), 3, "          &8ᴛʀᴇᴇ & ᴠᴇɪɴ");
      gui.setItem(10, Items.of(Material.OAK_LOG).name("&6ᴛʀᴇᴇ ᴍɪɴᴇʀ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("tree-miner.enabled"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(11, Items.of(Material.LEATHER_BOOTS).name("&6sɴᴇᴀᴋ ᴏɴʟʏ (ᴛʀᴇᴇ)").lore("&7" + this.on("tree-miner.sneak-only"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(12, Items.of(Material.IRON_AXE).name("&6ʀᴇǫᴜɪʀᴇ ᴀxᴇ").lore("&7" + this.on("tree-miner.require-axe"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.HOPPER).name("&6ᴍᴀx ʙʟᴏᴄᴋs (ᴛʀᴇᴇ)");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + var10006.getInt("tree-miner.max-blocks");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +10";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -10";
      gui.setItem(13, var10002.lore(var10003).build());
      gui.setItem(14, Items.of(Material.OAK_LEAVES).name("&6ʙʀᴇᴀᴋ ʟᴇᴀᴠᴇs ᴛᴏᴏ").lore("&7" + this.on("tree-miner.also-leaves"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(19, Items.of(Material.DIAMOND_ORE).name("&6ᴠᴇɪɴ ᴍɪɴᴇʀ").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("vein-miner.enabled"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(20, Items.of(Material.LEATHER_BOOTS).name("&6sɴᴇᴀᴋ ᴏɴʟʏ (ᴠᴇɪɴ)").lore("&7" + this.on("vein-miner.sneak-only"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(21, Items.of(Material.IRON_PICKAXE).name("&6ʀᴇǫᴜɪʀᴇ ᴘɪᴄᴋᴀxᴇ").lore("&7" + this.on("vein-miner.require-pickaxe"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.HOPPER).name("&6ᴍᴀx ʙʟᴏᴄᴋs (ᴠᴇɪɴ)");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴜʀʀᴇɴᴛ: &6" + var10006.getInt("vein-miner.max-blocks");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +8";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -8";
      gui.setItem(22, var10002.lore(var10003).build());
      gui.setItem(23, Items.of(Material.ANVIL).name("&6ᴅᴀᴍᴀɢᴇ ᴛᴏᴏʟ").lore("&7ᴛʀᴇᴇ: " + this.on("tree-miner.damage-tool"), "&7ᴠᴇɪɴ: " + this.on("vein-miner.damage-tool"), "", "&a▌&7▌ ʟᴍʙ ᴛʀᴇᴇ", "&7▌&a▌ ʀᴍʙ ᴠᴇɪɴ").build());
      gui.setItem(16, Items.of(Material.BREWING_STAND).name("&6ʙʀᴇᴡɪɴɢ ʀᴇᴄɪᴘᴇs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("brewing-recipes.enabled"), "&7ᴀᴄᴛɪᴠᴇ: &6" + this.plugin.brewingRecipes().all().size(), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(26, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.LIME_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openUtilities(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.UTILITIES), 3, "          &8ᴜᴛɪʟɪᴛɪᴇs");
      Items var10002 = Items.of(Material.ANVIL).name("&6ʀᴇᴘᴀɪʀ ᴄᴏᴏʟᴅᴏᴡɴ");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ᴄᴏᴏʟᴅᴏᴡɴ: &6" + var10006.getInt("utilities.repair-cooldown-seconds") + "s";
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +10";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -10";
      gui.setItem(10, var10002.lore(var10003).build());
      var10002 = Items.of(Material.FEATHER).name("&6ғʟʏ sᴘᴇᴇᴅ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7sᴘᴇᴇᴅ: &6" + Settings.num(var10006.getDouble("utilities.fly-speed"));
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +.05";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -.05";
      gui.setItem(11, var10002.lore(var10003).build());
      var10002 = Items.of(Material.RESPAWN_ANCHOR).name("&6/sᴘᴀᴡɴ ᴡᴏʀʟᴅ");
      var10003 = new String[2];
      var10006 = this.s();
      var10003[0] = "&7ᴡᴏʀʟᴅ: &6" + var10006.getString("utilities.spawn-world");
      var10003[1] = "&8ᴇᴅɪᴛ ɪɴ &6config.yml";
      gui.setItem(12, var10002.lore(var10003).build());
      var10002 = Items.of(Material.BELL).name("&6ᴍᴏᴛᴅ");
      var10003 = new String[]{"&7ᴇɴᴀʙʟᴇᴅ: " + this.on("utilities.motd-enabled"), null, null, null};
      FileConfiguration var13 = this.plugin.getConfig();
      var10003[1] = "&7ʟɪɴᴇs: &6" + var13.getStringList("utilities.motd").size();
      var10003[2] = "";
      var10003[3] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(13, var10002.lore(var10003).build());
      gui.setItem(14, Items.of(Material.MAP).name("&6ᴅᴇᴀᴛʜ ᴄᴏᴏʀᴅs").lore("&7ᴇɴᴀʙʟᴇᴅ: " + this.on("utilities.death-coords"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.NAME_TAG).name("&6ɴɪᴄᴋ ᴍᴀx ʟᴇɴɢᴛʜ");
      var10003 = new String[4];
      Settings var14 = this.s();
      var10003[0] = "&7ᴍᴀx: &6" + var14.getInt("utilities.nick-max-length");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -1";
      gui.setItem(15, var10002.lore(var10003).build());
      gui.setItem(16, Items.of(Material.COMMAND_BLOCK).name("&6ᴄᴏᴍᴍᴀɴᴅs").lore("&7ᴛᴏɢɢʟᴇ ᴇᴀᴄʜ sᴍᴘᴜᴛɪʟs ᴄᴏᴍᴍᴀɴᴅ", "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴏᴘᴇɴ").build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.LIME_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openPotions(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.POTIONS), 5, "              &8ᴘᴏᴛɪᴏɴ ɢᴜɪ");
      this.potion(gui, 10, "&6sᴛʀᴇɴɢᴛʜ ʙᴀɴ", "strength");
      this.potion(gui, 11, "&6sᴡɪғᴛɴᴇss ʙᴀɴ", "swiftness");
      this.potion(gui, 12, "&6ʀᴇɢᴇɴᴇʀᴀᴛɪᴏɴ ʙᴀɴ", "regeneration");
      this.potion(gui, 13, "&6ʟᴜᴄᴋ ʙᴀɴ", "luck");
      this.potion(gui, 14, "&6ғɪʀᴇ ʀᴇsɪsᴛᴀɴᴄᴇ ʙᴀɴ", "fireresistance");
      this.potion(gui, 15, "&6ɪɴsᴛᴀɴᴛ ʜᴇᴀʟᴛʜ ʙᴀɴ", "healing");
      this.potion(gui, 16, "&6ɪɴsᴛᴀɴᴛ ᴅᴀᴍᴀɢᴇ ʙᴀɴ", "harming");
      this.potion(gui, 19, "&6ᴊᴜᴍᴘ ʙᴏᴏsᴛ ʙᴀɴ", "jump");
      this.potion(gui, 20, "&6ɴɪɢʜᴛ ᴠɪsɪᴏɴ ʙᴀɴ", "nightvision");
      this.potion(gui, 21, "&6ɪɴᴠɪsɪʙɪʟɪᴛʏ ʙᴀɴ", "invisibility");
      this.potion(gui, 22, "&6ᴡᴀᴛᴇʀ ʙʀᴇᴀᴛʜɪɴɢ ʙᴀɴ", "waterbreathing");
      this.potion(gui, 23, "&6sʟᴏᴡ ғᴀʟʟɪɴɢ ʙᴀɴ", "slowfalling");
      this.potion(gui, 24, "&6ᴛᴜʀᴛʟᴇ ᴍᴀsᴛᴇʀ ʙᴀɴ", "turtlemaster");
      this.potion(gui, 25, "&6ᴘᴏɪsᴏɴ ʙᴀɴ", "poison");
      this.potion(gui, 28, "&6ᴡᴇᴀᴋɴᴇss ʙᴀɴ", "weakness");
      this.potion(gui, 29, "&6sʟᴏᴡɴᴇss ʙᴀɴ", "slowness");
      gui.setItem(44, Items.of(Material.SPLASH_POTION).name("&6ʙᴀɴ ᴀʟʟ ᴘᴏᴛɪᴏɴs").lore("&7ʙᴀɴ ᴀʟʟ ᴘᴏᴛɪᴏɴs: " + this.on("potion-bans.all")).build());
      gui.setItem(43, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").lore("&7ɢᴏ ʙᴀᴄᴋ ᴛᴏ ᴍᴀɪɴ sᴇᴛᴛɪɴɢs ɢᴜɪ").build());
      Gui.border(gui, Material.PINK_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   private void potion(Inventory gui, int slot, String name, String key) {
      Items var10002 = Items.of(Material.SPLASH_POTION).name(name);
      String[] var10003 = new String[2];
      String var10006 = this.on("potion-bans." + key);
      var10003[0] = "&7ʙᴀɴ: " + var10006;
      var10006 = this.on("potion-bans-tier2." + key);
      var10003[1] = "&7ʙᴀɴᴛ2: " + var10006;
      gui.setItem(slot, var10002.lore(var10003).build());
   }

   public void openRitual(Player player) {
      Inventory gui = Gui.hopper(new GuiHolder(GuiHolder.Menu.RITUAL), "          &8ʀɪᴛᴜᴀʟ sᴇᴛᴛɪɴɢs");
      gui.setItem(0, Items.of(Material.REDSTONE_TORCH).name("&6ʀɪᴛᴜᴀʟs ᴇɴᴀʙʟᴇᴅ").lore("&7ᴍᴀsᴛᴇʀ: " + this.on("systems.rituals"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.SNOWBALL).name("&6ʀɪᴛᴜᴀʟ ʀᴀᴅɪᴜs");
      String[] var10003 = new String[5];
      Settings var10006 = this.s();
      var10003[0] = "&7ʀᴀᴅɪᴜs: &6" + var10006.getInt("ritual.radius");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ʙʏ 1";
      var10003[3] = "&a▌&7▌ ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ʙʏ 1";
      var10003[4] = "&csʜɪғᴛ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ/ᴅᴇᴄʀᴇᴀsᴇ ʙʏ 10";
      gui.setItem(1, var10002.lore(var10003).build());
      var10002 = Items.of(Material.CLOCK).name("&6ʀɪᴛᴜᴀʟ ᴅᴜʀᴀᴛɪᴏɴ");
      var10003 = new String[5];
      var10006 = this.s();
      var10003[0] = "&7ᴅᴜʀᴀᴛɪᴏɴ: &6" + var10006.getInt("ritual.duration") + "m";
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ʙʏ 1m";
      var10003[3] = "&a▌&7▌ ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ʙʏ 1m";
      var10003[4] = "&csʜɪғᴛ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ/ᴅᴇᴄʀᴇᴀsᴇ ʙʏ 10m";
      gui.setItem(2, var10002.lore(var10003).build());
      var10002 = Items.of(Material.INK_SAC).name("&6ʀɪᴛᴜᴀʟ ᴘᴀʀᴛɪᴄʟᴇ ᴄᴏʟᴏʀ");
      var10003 = new String[3];
      var10006 = this.s();
      var10003[0] = "&7ᴄᴏʟᴏʀ: " + var10006.getString("ritual.color");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴄʏᴄʟᴇ";
      gui.setItem(3, var10002.lore(var10003).build());
      player.openInventory(gui);
   }

   public void openCombat(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.COMBAT), 3, "          &8ᴄᴏᴍʙᴀᴛ sᴇᴛᴛɪɴɢs");
      gui.setItem(16, Items.of(Material.REDSTONE_TORCH).name("&6ᴄᴏᴍʙᴀᴛ ʟᴏɢ ᴇɴᴀʙʟᴇᴅ").lore("&7ᴍᴀsᴛᴇʀ sᴡɪᴛᴄʜ: " + this.on("combat.enabled"), "&8ᴏғғ = ɴᴏ ᴄᴏᴍʙᴀᴛ ᴛᴀɢɢɪɴɢ ᴀᴛ ᴀʟʟ", "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.CLOCK).name("&6ᴄᴏᴍʙᴀᴛ ᴛɪᴍᴇʀ");
      String[] var10003 = new String[5];
      Settings var10006 = this.s();
      var10003[0] = "&7ʜᴏᴡ ʟᴏɴɢ ᴄᴏᴍʙᴀᴛ ᴛᴀɢ ʟᴀsᴛs: &6" + var10006.getInt("combat.timer") + "s";
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ ʙʏ 1";
      var10003[3] = "&7▌&a▌ ʀᴍʙ ᴛᴏ ᴅᴇᴄʀᴇᴀsᴇ ʙʏ 1";
      var10003[4] = "&csʜɪғᴛ ᴛᴏ ɪɴᴄʀᴇᴀsᴇ/ᴅᴇᴄʀᴇᴀsᴇ ʙʏ 10";
      gui.setItem(10, var10002.lore(var10003).build());
      gui.setItem(11, Items.of(Material.CHEST).name("&6ɴᴏ ʀᴇsᴛᴏᴄᴋ").lore("&7ʙʟᴏᴄᴋ ᴄᴏɴᴛᴀɪɴᴇʀs ɪɴ ᴄᴏᴍʙᴀᴛ: " + this.on("combat.no-restock"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(12, Items.of(Material.SKELETON_SKULL).name("&6ʟᴏɢ ᴘᴜɴɪsʜᴍᴇɴᴛ").lore("&7ᴋɪʟʟ ᴘʟᴀʏᴇʀ ᴏɴ ᴄᴏᴍʙᴀᴛ ʟᴏɢ: " + this.on("combat.kill-on-quit"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(13, Items.of(Material.BARRIER).name("&6ʙʟᴏᴄᴋᴇᴅ ᴄᴏᴍᴍᴀɴᴅs").lore("&7ᴄᴏᴍᴍᴀɴᴅs ʙʟᴏᴄᴋᴇᴅ ɪɴ ᴄᴏᴍʙᴀᴛ:", "&8/ᴛᴘᴀ &8/ʜᴏᴍᴇ &8/sᴘᴀᴡɴ &8/ᴛᴘ", "&8/ᴀʜ &8/sʜᴏᴘ &8/ʀᴛᴘ &8/ᴡᴀʀᴘ").build());
      var10002 = Items.of(Material.NAME_TAG).name("&6ᴄᴏᴍʙᴀᴛ ᴅɪsᴘʟᴀʏ");
      var10003 = new String[3];
      var10006 = this.s();
      var10003[0] = "&7" + var10006.getString("combat.display");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      gui.setItem(14, var10002.lore(var10003).build());
      gui.setItem(15, Items.of(Material.SNOWBALL).name("&6ʙᴀɴ ᴄᴏᴍᴍᴀɴᴅs ᴅᴜʀɪɴɢ ᴄᴏᴍʙᴀᴛ").lore("&7ʙʟᴏᴄᴋ ᴄᴏᴍᴍᴀɴᴅs ɪɴ ᴄᴏᴍʙᴀᴛ: " + this.on("combat.ban-commands"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.RED_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openGoldenHeads(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.GOLDEN_HEADS), 3, "          &8ɢᴏʟᴅᴇɴ ʜᴇᴀᴅs");
      gui.setItem(10, Items.of(Material.PLAYER_HEAD).name("&6ᴇɴᴀʙʟᴇᴅ").lore("&7ɢᴏʟᴅᴇɴ ʜᴇᴀᴅs: " + this.on("golden-heads.enabled"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      gui.setItem(12, Items.of(Material.SKELETON_SKULL).name("&6ᴅʀᴏᴘ ᴏɴ ᴅᴇᴀᴛʜ").lore("&7ᴅʀᴏᴘ ʜᴇᴀᴅ ᴏɴ ᴅᴇᴀᴛʜ: " + this.on("golden-heads.drop-on-player-death"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.GOLDEN_APPLE).name("&6ʜᴇᴀʟ ᴀᴍᴏᴜɴᴛ");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ʜᴇᴀʀᴛs ʀᴇsᴛᴏʀᴇᴅ: &6" + var10006.getInt("golden-heads.heal-hearts");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -1";
      gui.setItem(14, var10002.lore(var10003).build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.YELLOW_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openAntiCheat(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.ANTICHEAT), 3, "          &8ᴀɴᴛɪ-ᴄʜᴇᴀᴛ");
      gui.setItem(10, Items.of(Material.PLAYER_HEAD).name("&6ᴀɴᴛɪ ᴀʟᴛ").lore("&7ᴀɴᴛɪ ᴀʟᴛ: " + this.on("new-features.anti-alt"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.PAPER).name("&6ᴍᴀx ᴀᴄᴄᴏᴜɴᴛs / ɪᴘ");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ᴍᴀx ᴀᴄᴄᴏᴜɴᴛs: &6" + var10006.getInt("new-features.max-accounts-per-ip");
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -1";
      gui.setItem(11, var10002.lore(var10003).build());
      gui.setItem(12, Items.of(Material.IRON_BARS).name("&6ᴀɴᴛɪ ᴠᴘɴ").lore("&7ᴀɴᴛɪ ᴠᴘɴ: " + this.on("new-features.anti-vpn"), "&8ʀᴇǫᴜɪʀᴇs ᴏᴜᴛʙᴏᴜɴᴅ ʜᴛᴛᴘ", "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      var10002 = Items.of(Material.NETHER_STAR).name("&6ᴀɴᴛɪ ʜᴇᴀʟᴛʜ ɪɴᴅɪᴄᴀᴛᴏʀ");
      var10003 = new String[]{"&7sᴄʀᴀᴍʙʟᴇ ᴏᴛʜᴇʀ ᴘʟᴀʏᴇʀs' ʜᴘ: " + this.on("anti-indicators.health"), null, null, null, null, null, null};
      var10006 = this.s();
      var10003[1] = "&7ʙᴜᴄᴋᴇᴛ: &6" + Settings.num(var10006.getDouble("anti-indicators.health-bucket"));
      var10003[2] = "&8ʀᴇǫᴜɪʀᴇs ᴘᴀᴄᴋᴇᴛᴇᴠᴇɴᴛs";
      var10003[3] = "";
      var10003[4] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      var10003[5] = "&7▌&a▌ ʀᴍʙ +1 ʙᴜᴄᴋᴇᴛ";
      var10003[6] = "&csʜɪғᴛ ʀᴍʙ -1 ʙᴜᴄᴋᴇᴛ";
      gui.setItem(14, var10002.lore(var10003).build());
      var10002 = Items.of(Material.DAMAGED_ANVIL).name("&6ᴀɴᴛɪ ᴅᴜʀᴀʙɪʟɪᴛʏ ɪɴᴅɪᴄᴀᴛᴏʀ");
      var10003 = new String[]{"&7sᴄʀᴀᴍʙʟᴇ ɪᴛᴇᴍ ᴅᴜʀᴀʙɪʟɪᴛʏ: " + this.on("anti-indicators.durability"), null, null, null, null, null, null, null};
      var10006 = this.s();
      var10003[1] = "&7ʙᴜᴄᴋᴇᴛ: &6" + var10006.getInt("anti-indicators.durability-bucket");
      var10003[2] = "&8ᴏɴʟʏ ᴀғғᴇᴄᴛs ɪᴛᴇᴍs ᴏɴ ᴏᴛʜᴇʀ ᴘʟᴀʏᴇʀs";
      var10003[3] = "&8ʀᴇǫᴜɪʀᴇs ᴘᴀᴄᴋᴇᴛᴇᴠᴇɴᴛs";
      var10003[4] = "";
      var10003[5] = "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ";
      var10003[6] = "&7▌&a▌ ʀᴍʙ +5 ʙᴜᴄᴋᴇᴛ";
      var10003[7] = "&csʜɪғᴛ ʀᴍʙ -5 ʙᴜᴄᴋᴇᴛ";
      gui.setItem(15, var10002.lore(var10003).build());
      gui.setItem(16, Items.of(Material.MAP).name("&6ᴀɴᴛɪ ᴍɪɴɪᴍᴀᴘ").lore("&7xᴀᴇʀᴏ ꜰᴀɪʀ-ᴘʟᴀʏ: " + this.on("anti-minimap.enabled"), "&7ɴᴏ ᴍɪɴɪᴍᴀᴘ: " + this.on("anti-minimap.no-minimap"), "&7ʜɪᴅᴇ ᴘʟᴀʏᴇʀs: " + this.on("anti-minimap.no-radar-players"), "&7ʜɪᴅᴇ ᴍᴏʙs: " + this.on("anti-minimap.no-radar-mobs"), "&7ɴᴇᴛʜᴇʀ: " + this.on("anti-minimap.no-nether-radar"), "&7ᴡᴀʏᴘᴛs: " + this.on("anti-minimap.no-waypoints"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ ᴍᴀsᴛᴇʀ", "&7▌&a▌ ʀᴍʙ ᴄʏᴄʟᴇ sᴜʙ-ᴛᴏɢɢʟᴇs").build());
      gui.setItem(21, this.buildAntiXrayTile());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.RED_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openDamageLimit(Player player) {
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.DAMAGE_LIMIT), 3, "          &8ᴅᴀᴍᴀɢᴇ ʟɪᴍɪᴛᴇʀ");
      gui.setItem(10, Items.of(Material.REDSTONE).name("&6ᴇɴᴀʙʟᴇᴅ").lore("&7ᴅᴀᴍᴀɢᴇ ʟɪᴍɪᴛᴇʀ: " + this.on("mace-damage-limiter.enabled"), "", "&a▌&7▌ ʟᴍʙ ᴛᴏ ᴛᴏɢɢʟᴇ").build());
      Items var10002 = Items.of(Material.MACE).name("&6ᴍᴀx ᴍᴀᴄᴇ ᴅᴀᴍᴀɢᴇ");
      String[] var10003 = new String[4];
      Settings var10006 = this.s();
      var10003[0] = "&7ᴍᴀx: &6" + Settings.num(var10006.getDouble("mace-damage-limiter.max-mace-damage"));
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -1";
      gui.setItem(12, var10002.lore(var10003).build());
      var10002 = Items.of(Material.TRIDENT).name("&6ᴍᴀx sᴘᴇᴀʀ ᴅᴀᴍᴀɢᴇ");
      var10003 = new String[4];
      var10006 = this.s();
      var10003[0] = "&7ᴍᴀx: &6" + Settings.num(var10006.getDouble("mace-damage-limiter.max-spear-damage"));
      var10003[1] = "";
      var10003[2] = "&a▌&7▌ ʟᴍʙ +1";
      var10003[3] = "&7▌&a▌ ʀᴍʙ -1";
      gui.setItem(14, var10002.lore(var10003).build());
      gui.setItem(22, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      Gui.border(gui, Material.ORANGE_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE);
      player.openInventory(gui);
   }

   public void openKits(Player player) {
      List<Kit> kits = this.plugin.kits().all();
      int rows = Math.max(2, Math.min(6, kits.size() / 9 + 2));
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.KITS), rows, "          &8ᴋɪᴛs");
      int slot = 0;

      for(Kit kit : kits) {
         long left = this.plugin.kits().remaining(player, kit);
         String cd = left > 0L ? "&cʀᴇᴀᴅʏ ɪɴ " + left + "s" : "&aʀᴇᴀᴅʏ";
         gui.setItem(slot++, Items.of(kit.icon()).name("&6" + kit.name()).lore("&7ɪᴛᴇᴍs: &6" + kit.items().size(), "&7ᴄᴏᴏʟᴅᴏᴡɴ: &6" + kit.cooldownSeconds() + "s", "&7sᴛᴀᴛᴜs: " + cd, "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴄʟᴀɪᴍ", "&7▐&a▌&7 ꜱʜɪꜰᴛ ʟᴍʙ ᴛᴏ ᴇᴅɪᴛ (ᴀᴅᴍɪɴ)").build());
      }

      int last = rows * 9 - 1;
      if (player.hasPermission("smputils.admin")) {
         gui.setItem(last - 1, Items.of(Material.LIME_DYE).name("&aᴄʀᴇᴀᴛᴇ ᴋɪᴛ").lore("&7ᴜsᴇ &6/ᴋɪᴛ ᴄʀᴇᴀᴛᴇ <ɴᴀᴍᴇ>").build());
      }

      gui.setItem(last, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      player.openInventory(gui);
   }

   public void openKitEdit(Player player, String kitName) {
      Kit kit = this.plugin.kits().get(kitName);
      if (kit == null) {
         player.sendMessage(Text.c("&cThat kit no longer exists."));
      } else {
         Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.KIT_EDIT, kit.name()), 6, "          &8ᴇᴅɪᴛ: &6" + kit.name());
         List<ItemStack> items = kit.items();

         for(int i = 0; i < items.size() && i < 45; ++i) {
            gui.setItem(i, (ItemStack)items.get(i));
         }

         Gui.fill(gui, 45, 46, 47, 48, 49, 50, 51, 52, 53);
         gui.setItem(45, Items.of(Material.CLOCK).name("&6ᴄᴏᴏʟᴅᴏᴡɴ: &6" + kit.cooldownSeconds() + "s").lore("&a▌&7▌ ʟᴍʙ +1 &7/ ꜱʜɪꜰᴛ +10", "&7▌&a▌ ʀᴍʙ -1 &7/ ꜱʜɪꜰᴛ -10").build());
         gui.setItem(49, Items.of(Material.LIME_DYE).name("&aꜱᴀᴠᴇ & ᴄʟᴏsᴇ").lore("&7ꜱᴀᴠᴇꜱ ᴛʜᴇ ɪᴛᴇᴍꜱ ᴀʙᴏᴠᴇ").build());
         gui.setItem(52, Items.of(Material.RED_DYE).name("&cᴅᴇʟᴇᴛᴇ ᴋɪᴛ").build());
         gui.setItem(53, Items.of(Material.BARRIER).name("&6ᴄᴀɴᴄᴇʟ").build());
         player.openInventory(gui);
      }
   }

   public void openRecipes(Player player) {
      List<CustomRecipe> recipes = this.plugin.recipes().all();
      int rows = Math.max(2, Math.min(6, recipes.size() / 9 + 2));
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.RECIPES), rows, "          &8ᴄᴜsᴛᴏᴍ ʀᴇᴄɪᴘᴇs");
      int slot = 0;

      for(CustomRecipe recipe : recipes) {
         Material icon = recipe.result() != null ? recipe.result().getType() : Material.PAPER;
         int var10001 = slot++;
         Items var10002 = Items.of(icon);
         String var10003 = recipe.name();
         gui.setItem(var10001, var10002.name("&6" + var10003).lore("&7ᴠᴀʟɪᴅ: " + (recipe.isValid() ? "&aʏᴇꜱ" : "&cɴᴏ"), "", "&a▐&7▌ ʟᴍʙ ᴛᴏ ᴇᴅɪᴛ").build());
      }

      int last = rows * 9 - 1;
      if (player.hasPermission("smputils.admin")) {
         gui.setItem(last - 1, Items.of(Material.LIME_DYE).name("&aᴄʀᴇᴀᴛᴇ ʀᴇᴄɪᴘᴇ").lore("&7ᴜsᴇ &6/ꜱᴍᴘᴜᴛɪʟs ʀᴇᴄɪᴘᴇ <ɴᴀᴍᴇ>").build());
      }

      gui.setItem(last, Items.of(Material.BARRIER).name("&6ʙᴀᴄᴋ").build());
      player.openInventory(gui);
   }

   public void openRecipeEdit(Player player, String recipeName) {
      CustomRecipe recipe = this.plugin.recipes().get(recipeName);
      if (recipe == null) {
         player.sendMessage(Text.c("&cThat recipe no longer exists."));
      } else {
         Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.RECIPE_EDIT, recipe.name()), 5, "          &8ʀᴇᴄɪᴘᴇ: &6" + recipe.name());
         Gui.fill(gui, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 13, 14, 15, 16, 17, 18, 22, 25, 26, 27, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 42, 43);
         int[] gridSlots = new int[]{10, 11, 12, 19, 20, 21, 28, 29, 30};
         Material[] grid = recipe.grid();

         for(int i = 0; i < 9; ++i) {
            gui.setItem(gridSlots[i], grid[i] != null && !grid[i].isAir() ? new ItemStack(grid[i]) : null);
         }

         gui.setItem(24, recipe.result() == null ? null : recipe.result().clone());
         gui.setItem(23, Items.of(Material.LIME_DYE).name("&aꜱᴀᴠᴇ").lore("&7ꜱᴀᴠᴇ ᴛʜᴇ 3x3 ɢʀɪᴅ + ʀᴇꜱᴜʟᴛ").build());
         gui.setItem(41, Items.of(Material.RED_DYE).name("&cᴅᴇʟᴇᴛᴇ ʀᴇᴄɪᴘᴇ").build());
         gui.setItem(44, Items.of(Material.BARRIER).name("&6ᴄᴀɴᴄᴇʟ").build());
         player.openInventory(gui);
      }
   }
}
