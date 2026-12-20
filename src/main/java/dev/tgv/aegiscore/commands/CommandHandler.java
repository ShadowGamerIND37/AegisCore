package dev.tgv.aegiscore.commands;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.config.Settings;
import dev.tgv.aegiscore.features.LootBoxes;
import dev.tgv.aegiscore.gui.Gui;
import dev.tgv.aegiscore.gui.GuiHolder;
import dev.tgv.aegiscore.kits.Kit;
import dev.tgv.aegiscore.recipes.AnvilRecipeManager;
import dev.tgv.aegiscore.recipes.BrewingRecipeManager;
import dev.tgv.aegiscore.recipes.RecipeManager;
import dev.tgv.aegiscore.util.Text;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

public final class CommandHandler implements CommandExecutor, TabCompleter {
   private static final Pattern SAFE_KEY = Pattern.compile("^[a-zA-Z0-9_-]+$");
   private final AegisCore plugin;
   private final Map<UUID, UUID> lastMsg = new HashMap<>();

   public CommandHandler(AegisCore plugin) {
      this.plugin = plugin;
   }

   private boolean admin(CommandSender sender) {
      return sender.hasPermission("aegiscore.admin");
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
      String name = command.getName().toLowerCase(Locale.ROOT);
      CommandGate gate = this.plugin.commandGate();
      if (!gate.check(sender, name)) {
         return true;
      } else {
         switch (name) {
            case "settings":
               Object var22 = this.requirePlayer(sender);
               if (var22 instanceof Player) {
                  Player p = (Player)var22;
                  if (this.admin(sender)) {
                     this.plugin.menus().openHub(p);
                  }
               }
               break;
            case "itemlimit":
               this.itemLimit(sender, args);
               break;
            case "invsee":
               this.invsee(sender, args);
               break;
            case "endersee":
               this.endersee(sender, args);
               break;
            case "invrollback":
               this.invrollback(sender, args);
               break;
            case "ritual":
               Object var21 = this.requirePlayer(sender);
               if (var21 instanceof Player) {
                  Player p = (Player)var21;
                  this.plugin.rituals().start(p);
               }
               break;
            case "string":
               this.string(sender);
               break;
            case "kit":
               this.kit(sender, args);
               break;
            case "combattime":
               Settings var24 = this.plugin.settings();
               sender.sendMessage(Text.c("&cCombatLog &7- &cThis server's combat time: " + var24.getInt("combat.timer") + " seconds"));
               break;
            case "aegiscore":
               this.aegiscore(sender, args);
               break;
            case "vanish":
               this.vanish(sender);
               break;
            case "tpa":
               this.tpa(sender, args);
               break;
            case "tpaccept":
               this.tpaccept(sender);
               break;
            case "tpdeny":
               this.tpdeny(sender);
               break;
            case "rtp":
               Object var20 = this.requirePlayer(sender);
               if (var20 instanceof Player) {
                  Player p = (Player)var20;
                  this.plugin.teleports().rtp(p);
               }
               break;
            case "back":
               Object var19 = this.requirePlayer(sender);
               if (var19 instanceof Player) {
                  Player p = (Player)var19;
                  this.plugin.teleports().back(p);
               }
               break;
            case "heal":
               this.heal(sender, args);
               break;
            case "maintenance":
               this.maintenance(sender);
               break;
            case "lootbox":
               this.lootbox(sender, args);
               break;
            case "trash":
               Object var18 = this.requirePlayer(sender);
               if (var18 instanceof Player) {
                  Player p = (Player)var18;
                  this.plugin.utilities().openTrash(p);
               }
               break;
            case "repair":
               Object var17 = this.requirePlayer(sender);
               if (var17 instanceof Player) {
                  Player p = (Player)var17;
                  this.plugin.utilities().repair(p);
               }
               break;
            case "fly":
               this.fly(sender, args);
               break;
            case "god":
               this.god(sender, args);
               break;
            case "feed":
               this.feed(sender, args);
               break;
            case "ec":
               Object var10 = this.requirePlayer(sender);
               if (var10 instanceof Player) {
                  Player p = (Player)var10;
                  p.openInventory(p.getEnderChest());
               }
               break;
            case "spawn":
               this.spawn(sender);
               break;
            case "broadcast":
               this.broadcast(sender, args);
               break;
            case "afk":
               this.afk(sender);
               break;
            case "nick":
               this.nick(sender, args);
               break;
            case "freeze":
               this.freeze(sender, args);
               break;
            case "sudo":
               this.sudo(sender, args);
               break;
            case "home":
               this.home(sender, args);
               break;
            case "sethome":
               this.sethome(sender, args);
               break;
            case "delhome":
               this.delhome(sender, args);
               break;
            case "homes":
               this.homes(sender);
               break;
            case "reply":
               this.reply(sender, args);
               break;
            case "unbreakable":
               this.unbreakable(sender);
               break;
            case "mute":
               this.mute(sender, args);
               break;
            case "banitem":
               this.banitem(sender);
               break;
            case "sit":
               this.sit(sender);
               break;
            case "recipes":
               this.recipes(sender);
               break;
            case "discord":
               Settings var23 = this.plugin.settings();
               sender.sendMessage(Text.c("&bDiscord: &f" + var23.getString("external-links.discord")));
               break;
            case "store":
               Settings var10001 = this.plugin.settings();
               sender.sendMessage(Text.c("&bStore: &f" + var10001.getString("external-links.store")));
               break;
            case "settickrate":
               this.settickrate(sender, args);
               break;
            case "pvp":
               this.pvp(sender);
               break;
            default:
               return false;
         }

         return true;
      }
   }

   private void home(CommandSender sender, String[] args) {
      if (sender instanceof Player p) {
         String name = args.length >= 1 ? args[0] : "home";
         Location loc = this.plugin.homes().get(p, name);
         if (loc == null) {
            p.sendMessage(Text.c("&cNo home named &6" + name));
         } else {
            this.plugin.teleports().recordLast(p, p.getLocation());
            p.teleport(loc);
            p.sendMessage(Text.c("&aTeleported to &6" + name));
         }
      }
   }

   private void sethome(CommandSender sender, String[] args) {
      if (sender instanceof Player p) {
         String name = args.length >= 1 ? args[0] : "home";
         if (!SAFE_KEY.matcher(name).matches()) {
            p.sendMessage(Text.c("&cHome names may only use letters, numbers, '-' and '_'."));
         } else if (!this.plugin.homes().set(p, name)) {
            p.sendMessage(Text.c("&cHome limit reached. Use /delhome first."));
         } else {
            p.sendMessage(Text.c("&aHome &6" + name + " &aset."));
         }
      }
   }

   private void delhome(CommandSender sender, String[] args) {
      if (sender instanceof Player p) {
         if (args.length >= 1) {
            p.sendMessage(this.plugin.homes().delete(p, args[0]) ? Text.c("&aDeleted home &6" + args[0]) : Text.c("&cNo such home."));
            return;
         }
      }

   }

   private void homes(CommandSender sender) {
      if (sender instanceof Player p) {
         List<String> list = this.plugin.homes().list(p);
         if (list.isEmpty()) {
            p.sendMessage(Text.c("&7You have no homes."));
         } else {
            p.sendMessage(Text.c("&aHomes: &6" + String.join(", ", list)));
         }
      }
   }

   public void noteMessage(Player from, Player to) {
      this.lastMsg.put(to.getUniqueId(), from.getUniqueId());
   }

   private void reply(CommandSender sender, String[] args) {
      if (sender instanceof Player p) {
         if (args.length >= 1) {
            UUID id = (UUID)this.lastMsg.get(p.getUniqueId());
            if (id == null) {
               p.sendMessage(Text.c("&cNobody to reply to."));
               return;
            }

            Player target = Bukkit.getPlayer(id);
            if (target == null) {
               p.sendMessage(Text.c("&cThey're offline."));
               return;
            }

            String msg = String.join(" ", args);
            String var10001 = p.getName();
            target.sendMessage(Text.c("&7[" + var10001 + " → you] &f" + msg));
            var10001 = target.getName();
            p.sendMessage(Text.c("&7[you → " + var10001 + "] &f" + msg));
            this.noteMessage(p, target);
            return;
         }
      }

   }

   private void unbreakable(CommandSender sender) {
      if (sender instanceof Player p) {
         if (this.admin(sender)) {
            ItemStack item = p.getInventory().getItemInMainHand();
            if (item != null && !item.getType().isAir()) {
               ItemMeta meta = item.getItemMeta();
               if (meta == null) {
                  return;
               }

               boolean now = !meta.isUnbreakable();
               meta.setUnbreakable(now);
               item.setItemMeta(meta);
               p.sendMessage(Text.c(now ? "&aItem is now unbreakable." : "&7Item is no longer unbreakable."));
               return;
            }

            p.sendMessage(Text.c("&cHold the item to toggle."));
            return;
         }
      }

   }

   private void mute(CommandSender sender, String[] args) {
      if (this.admin(sender) && args.length >= 1) {
         Player target = Bukkit.getPlayerExact(args[0]);
         if (target == null) {
            sender.sendMessage(Text.c("&cNo such player."));
         } else {
            Set<UUID> muted = this.plugin.featureBatch().mutedSet();
            if (muted.remove(target.getUniqueId())) {
               sender.sendMessage(Text.c("&aUnmuted &6" + target.getName()));
               target.sendMessage(Text.c("&aYou can chat again."));
            } else {
               muted.add(target.getUniqueId());
               sender.sendMessage(Text.c("&aMuted &6" + target.getName()));
               target.sendMessage(Text.c("&cYou have been muted."));
            }

         }
      }
   }

   private void banitem(CommandSender sender) {
      if (sender instanceof Player p) {
         if (this.admin(sender)) {
            ItemStack held = p.getInventory().getItemInMainHand();
            if (held != null && !held.getType().isAir()) {
               ArrayList<String> list = new ArrayList(this.plugin.getConfig().getStringList("item-ban.banned"));
               String name = held.getType().name();
               boolean added;
               if (list.contains(name)) {
                  list.remove(name);
                  added = false;
               } else {
                  list.add(name);
                  added = true;
               }

               this.plugin.getConfig().set("item-ban.banned", list);
               this.plugin.saveConfig();
               p.sendMessage(Text.c(added ? "&aBanned &6" + name : "&aUnbanned &6" + name));
               return;
            }

            p.sendMessage(Text.c("&cHold the item to ban/unban."));
            return;
         }
      }

   }

   private void sit(CommandSender sender) {
      if (sender instanceof Player p) {
         this.plugin.utilities().sit(p);
      }
   }

   private void recipes(CommandSender sender) {
      int var10001 = this.plugin.recipes().all().size();
      sender.sendMessage(Text.c("&aCustom shaped: &6" + var10001 + " &a| anvil: &6" + this.plugin.anvilRecipes().all().size() + " &a| smelt: &6" + this.plugin.recipes().allSmelt().size()));
   }

   private void settickrate(CommandSender sender, String[] args) {
      if (this.admin(sender) && args.length >= 1) {
         float rate;
         try {
            rate = Float.parseFloat(args[0]);
         } catch (NumberFormatException var5) {
            sender.sendMessage(Text.c("&cNumber required."));
            return;
         }

         if (Float.isFinite(rate) && !(rate < 1.0F) && !(rate > 10000.0F)) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tick rate " + rate);
            sender.sendMessage(Text.c("&aTick rate set to &6" + rate));
         } else {
            sender.sendMessage(Text.c("&cTick rate must be a finite number between 1 and 10000."));
         }
      }
   }

   private void pvp(CommandSender sender) {
      if (sender instanceof Player p) {
         if (!this.plugin.settings().bool("pvp-toggle.enabled")) {
            p.sendMessage(Text.c("&c/pvp is disabled on this server."));
         } else {
            boolean now = this.plugin.featureBatch().togglePvp(p);
            p.sendMessage(Text.c(now ? "&aPvP enabled for you." : "&7PvP disabled for you."));
         }
      }
   }

   private void fly(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         Player var10000;
         if (sender instanceof Player) {
            Player p = (Player)sender;
            var10000 = p;
         } else {
            var10000 = null;
         }

         Player target = var10000;
         if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               sender.sendMessage(Text.c("&cNo such player online."));
               return;
            }
         }

         if (target == null) {
            sender.sendMessage(Text.c("&cConsole must specify a player."));
         } else {
            boolean now = this.plugin.utilities().toggleFly(target);
            target.sendMessage(Text.c(now ? "&aFlight enabled." : "&7Flight disabled."));
            if (!sender.equals(target)) {
               sender.sendMessage(Text.c("&aToggled flight for &6" + target.getName()));
            }

         }
      }
   }

   private void god(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         Player var10000;
         if (sender instanceof Player) {
            Player p = (Player)sender;
            var10000 = p;
         } else {
            var10000 = null;
         }

         Player target = var10000;
         if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               sender.sendMessage(Text.c("&cNo such player online."));
               return;
            }
         }

         if (target == null) {
            sender.sendMessage(Text.c("&cConsole must specify a player."));
         } else {
            boolean now = this.plugin.utilities().toggleGod(target);
            target.sendMessage(Text.c(now ? "&aGod mode enabled." : "&7God mode disabled."));
            if (!sender.equals(target)) {
               sender.sendMessage(Text.c((now ? "&aEnabled" : "&7Disabled") + " god mode for &6" + target.getName()));
            }
         }
      }
   }

   private void feed(CommandSender sender, String[] args) {
      if (sender instanceof Player self) {
         Player target = self;
         if (args.length >= 1) {
            if (!this.admin(sender)) {
               self.sendMessage(Text.c("&cOnly admins can feed others."));
               return;
            }

            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               self.sendMessage(Text.c("&cNo such player online."));
               return;
            }
         }

         this.plugin.utilities().feed(target);
         target.sendMessage(Text.c("&aYou feel full."));
      }
   }

   private void spawn(CommandSender sender) {
      if (sender instanceof Player player) {
         String worldName = this.plugin.settings().getString("utilities.spawn-world");
         World world = worldName != null && !worldName.isEmpty() ? Bukkit.getWorld(worldName) : player.getWorld();
         if (world == null) {
            world = player.getWorld();
         }

         this.plugin.teleports().recordLast(player, player.getLocation());
         player.teleport(world.getSpawnLocation());
         player.sendMessage(Text.c("&aTeleported to spawn."));
      }
   }

   private void broadcast(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         if (args.length < 1) {
            sender.sendMessage(Text.c("&cUsage: /broadcast <message>"));
         } else {
            String msg = String.join(" ", args);
            Bukkit.getServer().broadcast(Text.c("&6[Broadcast] &f" + msg));
         }
      }
   }

   private void afk(CommandSender sender) {
      if (sender instanceof Player p) {
         if (p.hasMetadata("aegiscore_afk")) {
            p.removeMetadata("aegiscore_afk", this.plugin);
            Bukkit.getServer().broadcast(Text.c("&7" + p.getName() + " is no longer AFK."));
         } else {
            p.setMetadata("aegiscore_afk", new FixedMetadataValue(this.plugin, true));
            Bukkit.getServer().broadcast(Text.c("&7" + p.getName() + " is now AFK."));
         }

      }
   }

   private void nick(CommandSender sender, String[] args) {
      if (sender instanceof Player p) {
         if (args.length < 1) {
            p.sendMessage(Text.c("&cUsage: /nick <name|off>"));
         } else if (args[0].equalsIgnoreCase("off")) {
            this.plugin.utilities().clearNick(p);
         } else {
            this.plugin.utilities().setNick(p, String.join(" ", args));
         }
      }
   }

   private void freeze(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         if (args.length < 1) {
            sender.sendMessage(Text.c("&cUsage: /freeze <player>"));
         } else {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               sender.sendMessage(Text.c("&cNo such player online."));
            } else {
               boolean now = this.plugin.utilities().toggleFreeze(target);
               sender.sendMessage(Text.c((now ? "&aFroze " : "&aUnfroze ") + "&6" + target.getName()));
            }
         }
      }
   }

   private void sudo(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         if (args.length < 2) {
            sender.sendMessage(Text.c("&cUsage: /sudo <player> <command>"));
         } else {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               sender.sendMessage(Text.c("&cNo such player online."));
            } else {
               String command = String.join(" ", (CharSequence[])Arrays.copyOfRange(args, 1, args.length));
               if (command.startsWith("/")) {
                  command = command.substring(1);
               }

               target.performCommand(command);
               String var10001 = target.getName();
               sender.sendMessage(Text.c("&aForced &6" + var10001 + " &ato run &f/" + command));
            }
         }
      }
   }

   private void vanish(CommandSender sender) {
      if (sender instanceof Player player) {
         if (this.admin(sender)) {
            boolean now = this.plugin.vanish().toggle(player);
            player.sendMessage(Text.c(now ? "&7You are now vanished." : "&aYou are now visible."));
            return;
         }
      }

   }

   private void tpa(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (args.length < 1) {
            player.sendMessage(Text.c("&cUsage: /tpa <player>"));
         } else {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target != null && !target.equals(player)) {
               this.plugin.teleports().requestTpa(player, target);
            } else {
               player.sendMessage(Text.c("&cNo such player online."));
            }
         }
      }
   }

   private void tpaccept(CommandSender sender) {
      if (sender instanceof Player p) {
         this.plugin.teleports().accept(p);
      }

   }

   private void tpdeny(CommandSender sender) {
      if (sender instanceof Player p) {
         this.plugin.teleports().deny(p);
      }

   }

   private void heal(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         Player target = player;
         if (args.length >= 1) {
            if (!this.admin(sender)) {
               player.sendMessage(Text.c("&cOnly admins can heal others."));
               return;
            }

            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               player.sendMessage(Text.c("&cNo such player online."));
               return;
            }
         }

         this.plugin.heal().heal(player, target);
      }
   }

   private void maintenance(CommandSender sender) {
      if (this.admin(sender)) {
         boolean now = this.plugin.settings().toggle("maintenance.enabled");
         sender.sendMessage(Text.c(now ? "&aMaintenance mode enabled." : "&aMaintenance mode disabled."));
         if (now) {
            this.plugin.maintenance().kickNonAdmins();
         }

      }
   }

   private void lootbox(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         if (args.length < 2) {
            sender.sendMessage(Text.c("&cUsage: /lootbox <ancient|tipped|item> <player>"));
         } else {
            LootBoxes.BoxType type;
            try {
               type = LootBoxes.BoxType.valueOf(args[0].toUpperCase());
            } catch (IllegalArgumentException var5) {
               sender.sendMessage(Text.c("&cUnknown box type."));
               return;
            }

            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
               sender.sendMessage(Text.c("&cNo such player online."));
            } else {
               target.getInventory().addItem(new ItemStack[]{this.plugin.lootBoxes().make(type)}).values().forEach((o) -> target.getWorld().dropItem(target.getLocation(), o));
               String var10001 = type.name();
               sender.sendMessage(Text.c("&aGave a &6" + var10001 + " &abox to &6" + target.getName()));
            }
         }
      }
   }

   private Object requirePlayer(CommandSender sender) {
      if (!(sender instanceof Player)) {
         sender.sendMessage(Text.c("&cOnly players can use that."));
         return null;
      } else {
         return sender;
      }
   }

   private void itemLimit(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (this.admin(sender)) {
            if (args.length < 1) {
               player.sendMessage(Text.c("&cUsage: /itemlimit <number>"));
               return;
            }

            int limit;
            try {
               limit = Integer.parseInt(args[0]);
            } catch (NumberFormatException var7) {
               player.sendMessage(Text.c("&cThat's not a number!"));
               return;
            }

            ItemStack held = player.getInventory().getItemInMainHand();
            if (held != null && !held.getType().isAir()) {
               if (limit < 0) {
                  player.sendMessage(Text.c("&cLimit must be 0 or higher!"));
                  return;
               }

               Material type = held.getType();
               if (limit == 0) {
                  if (this.plugin.itemLimiter().getLimit(type) >= 0) {
                     this.plugin.itemLimiter().removeLimit(type);
                     player.sendMessage(Text.c("&aRemoved limit for &6" + type.name()));
                  } else {
                     player.sendMessage(Text.c("&7No limit is set for &6" + type.name()));
                  }

                  return;
               }

               this.plugin.itemLimiter().setLimit(type, limit);
               String var10001 = type.name();
               player.sendMessage(Text.c("&aSet limit for &6" + var10001 + " &ato &6" + limit));
               return;
            }

            player.sendMessage(Text.c("&cYou must be holding an item!"));
            return;
         }
      }

   }

   private void invsee(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (this.admin(sender)) {
            if (args.length < 1) {
               player.sendMessage(Text.c("&cUsage: /invsee <player>"));
               return;
            }

            Player online = Bukkit.getPlayerExact(args[0]);
            if (online != null) {
               player.openInventory(online.getInventory());
               return;
            }

            OfflinePlayer target = Bukkit.getOfflinePlayerIfCached(args[0]);
            if (target != null && this.plugin.rollbacks().hasSnapshot(target)) {
               Inventory view = Gui.chest(new GuiHolder(GuiHolder.Menu.VIEW_ONLY), 5, "        &8" + args[0] + " &7(snapshot)");
               List<ItemStack> latest = this.plugin.rollbacks().latestSnapshot(target);
               if (latest != null) {
                  for(int i = 0; i < latest.size() && i < view.getSize(); ++i) {
                     view.setItem(i, (ItemStack)latest.get(i));
                  }
               }

               player.openInventory(view);
               player.sendMessage(Text.c("&7Showing the last saved snapshot (read-only)."));
               return;
            }

            player.sendMessage(Text.c("&cThat player is offline and has no saved inventory snapshot."));
            return;
         }
      }

   }

   private void endersee(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (this.admin(sender)) {
            if (args.length < 1) {
               player.sendMessage(Text.c("&cUsage: /endersee <player>"));
               return;
            }

            Player online = Bukkit.getPlayerExact(args[0]);
            if (online == null) {
               player.sendMessage(Text.c("&cThat player must be online to view their ender chest."));
               return;
            }

            player.openInventory(online.getEnderChest());
            return;
         }
      }

   }

   private void invrollback(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (this.admin(sender)) {
            if (args.length < 1) {
               player.sendMessage(Text.c("&cUsage: /invrollback <player>"));
               return;
            }

            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
               player.sendMessage(Text.c("&cThat player must be online to restore their inventory."));
               return;
            }

            if (this.plugin.rollbacks().restoreLatest(target)) {
               player.sendMessage(Text.c("&aRestored &6" + target.getName() + "&a's last inventory snapshot."));
               target.sendMessage(Text.c("&aYour inventory was rolled back by an admin."));
            } else {
               player.sendMessage(Text.c("&cNo inventory snapshot found for that player."));
            }

            return;
         }
      }

   }

   private void string(CommandSender sender) {
      if (sender instanceof Player player) {
         if (!this.plugin.settings().bool("options.allow-string-command")) {
            player.sendMessage(Text.c("&cThe /string command is currently disabled."));
         } else {
            ItemStack string = new ItemStack(Material.STRING, 64);

            for(int i = 0; i < 31; ++i) {
               player.getInventory().addItem(new ItemStack[]{string.clone()}).values().forEach((o) -> player.getWorld().dropItem(player.getLocation(), o));
            }

            player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.STRING, 50)}).values().forEach((o) -> player.getWorld().dropItem(player.getLocation(), o));
            player.sendMessage(Text.c("&aHere's your string!"));
         }
      }
   }

   private void kit(CommandSender sender, String[] args) {
      if (sender instanceof Player player) {
         if (!this.plugin.settings().bool("systems.kits") && !this.admin(sender)) {
            player.sendMessage(Text.c("&cKits are disabled on this server."));
         } else if (args.length == 0) {
            this.plugin.menus().openKits(player);
         } else {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("create") && this.admin(sender) && args.length >= 2) {
               if (!SAFE_KEY.matcher(args[1]).matches()) {
                  player.sendMessage(Text.c("&cKit names may only use letters, numbers, '-' and '_'."));
                  return;
               }

               this.plugin.kits().createOrGet(args[1]);
               this.plugin.kits().save();
               player.sendMessage(Text.c("&aCreated kit &6" + args[1].toLowerCase() + "&a. Shift-click it in /kit to edit."));
               this.plugin.menus().openKitEdit(player, args[1]);
            } else if (sub.equals("delete") && this.admin(sender) && args.length >= 2) {
               this.plugin.kits().delete(args[1]);
               player.sendMessage(Text.c("&cDeleted kit &6" + args[1].toLowerCase()));
            } else if (sub.equals("give") && this.admin(sender) && args.length >= 3) {
               Kit kit = this.plugin.kits().get(args[1]);
               Player target = Bukkit.getPlayerExact(args[2]);
               if (kit == null) {
                  player.sendMessage(Text.c("&cNo such kit."));
               } else if (target == null) {
                  player.sendMessage(Text.c("&cNo such player online."));
               } else {
                  for(ItemStack it : kit.items()) {
                     if (it != null && !it.getType().isAir()) {
                        target.getInventory().addItem(new ItemStack[]{it.clone()}).values().forEach((o) -> target.getWorld().dropItem(target.getLocation(), o));
                     }
                  }

                  target.sendMessage(Text.c("&aYou received kit &6" + kit.name() + "&a."));
                  String var10001 = kit.name();
                  player.sendMessage(Text.c("&aGave kit &6" + var10001 + " &ato &6" + target.getName()));
               }
            } else {
               Kit kit = this.plugin.kits().get(args[0]);
               if (kit == null) {
                  player.sendMessage(Text.c("&cNo such kit."));
               } else {
                  this.plugin.kits().claim(player, kit);
               }
            }
         }
      }
   }

   private void aegiscore(CommandSender sender, String[] args) {
      if (this.admin(sender)) {
         if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            this.plugin.settings().reload();
            this.plugin.kits().load();
            this.plugin.recipes().load();
            this.plugin.anvilRecipes().load();
            this.plugin.brewingRecipes().load();
            this.plugin.homes().load();
            this.plugin.modCatalog().load();
            this.plugin.serverRules().applyAll();
            sender.sendMessage(Text.c("&aAegisCore reloaded."));
         } else if (args.length >= 3 && args[0].equalsIgnoreCase("set")) {
            String key = args[1];
            if (!this.plugin.getConfig().contains(key) || this.plugin.getConfig().isConfigurationSection(key)) {
               sender.sendMessage(Text.c("&cUnknown setting key: &6" + key));
               return;
            }

            Object current = this.plugin.getConfig().get(key);
            String raw = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            if (current instanceof Boolean) {
               if (!raw.equalsIgnoreCase("true") && !raw.equalsIgnoreCase("false")) {
                  sender.sendMessage(Text.c("&cExpected true or false for &6" + key));
                  return;
               }

               this.plugin.settings().setBool(key, Boolean.parseBoolean(raw));
            } else if (current instanceof Integer || current instanceof Long) {
               try {
                  this.plugin.settings().setInt(key, Integer.parseInt(raw));
               } catch (NumberFormatException var10) {
                  sender.sendMessage(Text.c("&cExpected a whole number for &6" + key));
                  return;
               }
            } else if (current instanceof Number) {
               try {
                  double val = Double.parseDouble(raw);
                  if (!Double.isFinite(val)) {
                     sender.sendMessage(Text.c("&cExpected a finite number for &6" + key));
                     return;
                  }

                  this.plugin.settings().setDouble(key, val);
               } catch (NumberFormatException var11) {
                  sender.sendMessage(Text.c("&cExpected a number for &6" + key));
                  return;
               }
            } else {
               this.plugin.settings().setString(key, raw);
            }

            sender.sendMessage(Text.c("&aSet &6" + key + " &ato &f" + raw));
         } else if (args.length >= 2 && args[0].equalsIgnoreCase("recipe") && sender instanceof Player player) {
            if (!SAFE_KEY.matcher(args[1]).matches()) {
               player.sendMessage(Text.c("&cRecipe names may only use letters, numbers, '-' and '_'."));
               return;
            }

            this.plugin.recipes().createOrGet(args[1]);
            this.plugin.recipes().save();
            this.plugin.menus().openRecipeEdit(player, args[1]);
         } else if (args.length >= 4 && args[0].equalsIgnoreCase("anvil") && sender instanceof Player player) {
            if (!SAFE_KEY.matcher(args[1]).matches()) {
               player.sendMessage(Text.c("&cRecipe names may only use letters, numbers, '-' and '_'."));
               return;
            }

            Material first = Material.matchMaterial(args[2]);
            Material second = Material.matchMaterial(args[3]);
            if (first == null || second == null) {
               player.sendMessage(Text.c("&cUnknown material in arg 3 or 4."));
               return;
            }

            int cost = 5;
            if (args.length >= 5) {
               try {
                  cost = Integer.parseInt(args[4]);
                  if (cost < 0) {
                     player.sendMessage(Text.c("&cCost must be 0 or higher."));
                     return;
                  }
               } catch (NumberFormatException var12) {
                  player.sendMessage(Text.c("&cCost must be a whole number."));
                  return;
               }
            }

            ItemStack held = player.getInventory().getItemInMainHand();
            if (held != null && !held.getType().isAir()) {
               String id = args[1].toLowerCase(Locale.ROOT);
               this.plugin.anvilRecipes().put(new AnvilRecipeManager.AnvilRecipe(id, first, second, held.clone(), cost));
               player.sendMessage(Text.c("&aSaved anvil recipe &6" + id));
            } else {
               player.sendMessage(Text.c("&cHold the result item in your main hand."));
            }
         } else if (args.length >= 2 && args[0].equalsIgnoreCase("anvildel")) {
            this.plugin.anvilRecipes().delete(args[1]);
            sender.sendMessage(Text.c("&cDeleted anvil recipe &6" + args[1]));
         } else if (args.length >= 3 && args[0].equalsIgnoreCase("smelt") && sender instanceof Player player) {
            if (!SAFE_KEY.matcher(args[1]).matches()) {
               player.sendMessage(Text.c("&cRecipe names may only use letters, numbers, '-' and '_'."));
               return;
            }

            Material input = Material.matchMaterial(args[2]);
            if (input == null) {
               player.sendMessage(Text.c("&cUnknown input material."));
               return;
            }

            float xp = 0.1F;
            if (args.length >= 4) {
               try {
                  xp = Float.parseFloat(args[3]);
                  if (!Float.isFinite(xp) || xp < 0.0F) {
                     player.sendMessage(Text.c("&cExperience must be 0 or higher."));
                     return;
                  }
               } catch (NumberFormatException var13) {
                  player.sendMessage(Text.c("&cExperience must be a number."));
                  return;
               }
            }

            int ticks = 200;
            if (args.length >= 5) {
               try {
                  ticks = Integer.parseInt(args[4]);
                  if (ticks < 1) {
                     player.sendMessage(Text.c("&cCook ticks must be at least 1."));
                     return;
                  }
               } catch (NumberFormatException var14) {
                  player.sendMessage(Text.c("&cCook ticks must be a whole number."));
                  return;
               }
            }

            ItemStack held = player.getInventory().getItemInMainHand();
            if (held != null && !held.getType().isAir()) {
               String id = args[1].toLowerCase(Locale.ROOT);
               this.plugin.recipes().putSmelt(new RecipeManager.SmeltRecipe(id, input, held.clone(), xp, ticks));
               player.sendMessage(Text.c("&aSaved smelt recipe &6" + id));
            } else {
               player.sendMessage(Text.c("&cHold the result item in your main hand."));
            }
         } else if (args.length >= 2 && args[0].equalsIgnoreCase("smeltdel")) {
            this.plugin.recipes().deleteSmelt(args[1]);
            sender.sendMessage(Text.c("&cDeleted smelt recipe &6" + args[1]));
         } else if (args.length >= 4 && args[0].equalsIgnoreCase("brew") && sender instanceof Player player) {
            if (!SAFE_KEY.matcher(args[1]).matches()) {
               player.sendMessage(Text.c("&cRecipe names may only use letters, numbers, '-' and '_'."));
               return;
            }

            Material ing = Material.matchMaterial(args[2]);
            Material base = Material.matchMaterial(args[3]);
            if (ing != null && base != null) {
               ItemStack held = player.getInventory().getItemInMainHand();
               if (held != null && !held.getType().isAir()) {
                  this.plugin.brewingRecipes().put(new BrewingRecipeManager.BrewingRecipe(args[1].toLowerCase(Locale.ROOT), ing, base, held.clone()));
                  player.sendMessage(Text.c("&aSaved brewing recipe &6" + args[1]));
               } else {
                  player.sendMessage(Text.c("&cHold the result item in your main hand."));
               }
            } else {
               player.sendMessage(Text.c("&cUnknown material in arg 3 or 4."));
            }
         } else if (args.length >= 2 && args[0].equalsIgnoreCase("brewdel")) {
            this.plugin.brewingRecipes().delete(args[1]);
            sender.sendMessage(Text.c("&cDeleted brewing recipe &6" + args[1]));
         } else {
            sender.sendMessage(Text.c("&6AegisCore &7- &f/aegiscore reload | set <key> <value> | recipe <name> | anvil <name> <first> <second> [cost] | anvildel <name> | smelt <name> <input> [xp] [ticks] | smeltdel <name> | brew <name> <ingredient> <base> | brewdel <name>"));
         }
      }
   }

   public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
      String name = command.getName().toLowerCase(Locale.ROOT);
      if (args.length == 1) {
         switch (name) {
            case "invsee":
            case "endersee":
            case "invrollback":
            case "tpa":
            case "heal":
            case "fly":
            case "god":
            case "feed":
            case "freeze":
            case "sudo":
            case "mute":
               return this.onlineNames();
            case "lootbox":
               return this.admin(sender) ? List.of("ancient", "tipped", "item") : Collections.emptyList();
            case "kit":
               List<String> options = new ArrayList<>();
               if (this.admin(sender)) {
                  options.add("create");
                  options.add("delete");
                  options.add("give");
               }

               this.plugin.kits().all().forEach((k) -> options.add(k.name()));
               return options;
            case "aegiscore":
               return this.admin(sender) ? List.of("reload", "set", "recipe", "anvil", "anvildel", "smelt", "smeltdel", "brew", "brewdel") : Collections.emptyList();
         }
      } else if (args.length == 2) {
         if (name.equals("lootbox") && this.admin(sender)) {
            return this.onlineNames();
         }

         if (name.equals("kit") && this.admin(sender) && (args[0].equalsIgnoreCase("delete") || args[0].equalsIgnoreCase("give"))) {
            List<String> kits = new ArrayList<>();
            this.plugin.kits().all().forEach((k) -> kits.add(k.name()));
            return kits;
         }

         if (name.equals("aegiscore") && this.admin(sender)) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("set")) {
               List<String> keys = new ArrayList<>();
               this.collectLeafKeys("", this.plugin.getConfig(), keys);
               return keys;
            }

            if (sub.equals("anvildel")) {
               List<String> out = new ArrayList<>();
               this.plugin.anvilRecipes().all().forEach((r) -> out.add(r.name()));
               return out;
            }

            if (sub.equals("smeltdel")) {
               List<String> out = new ArrayList<>();
               this.plugin.recipes().allSmelt().forEach((r) -> out.add(r.name()));
               return out;
            }

            if (sub.equals("brewdel")) {
               List<String> out = new ArrayList<>();
               this.plugin.brewingRecipes().all().forEach((r) -> out.add(r.name()));
               return out;
            }
         }
      } else if (args.length == 3 && name.equals("kit") && this.admin(sender) && args[0].equalsIgnoreCase("give")) {
         return this.onlineNames();
      }

      return Collections.emptyList();
   }

   private List<String> onlineNames() {
      List<String> names = new ArrayList<>();

      for(Player p : Bukkit.getOnlinePlayers()) {
         names.add(p.getName());
      }

      return names;
   }

   private void collectLeafKeys(String prefix, ConfigurationSection sec, List<String> out) {
      for(String key : sec.getKeys(false)) {
         String full = prefix.isEmpty() ? key : prefix + "." + key;
         Object v = sec.get(key);
         if (v instanceof ConfigurationSection sub) {
            this.collectLeafKeys(full, sub, out);
         } else {
            out.add(full);
         }
      }

   }
}
