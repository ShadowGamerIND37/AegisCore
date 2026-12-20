package dev.tgv.aegiscore.gui;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.config.Keys;
import dev.tgv.aegiscore.features.LootBoxes;
import dev.tgv.aegiscore.kits.Kit;
import dev.tgv.aegiscore.recipes.CustomRecipe;
import dev.tgv.aegiscore.util.Text;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public final class GuiListener implements Listener {
   private static final int[] RECIPE_GRID = new int[]{10, 11, 12, 19, 20, 21, 28, 29, 30};
   private static final int RECIPE_RESULT = 24;
   private final AegisCore plugin;
   private final Menus menus;
   private final Set<UUID> skipKitSaveOnClose = new HashSet<>();
   private int miniMapCycle = 0;
   private static final List<String> RITUAL_COLORS = List.of("&9Blue", "&eYellow", "&bAqua", "&dFuchsia", "&aLime", "&6Orange", "&5Purple", "&fWhite", "&0Black", "&7Gray", "&cRed", "&2Green");

   public GuiListener(AegisCore plugin, Menus menus) {
      this.plugin = plugin;
      this.menus = menus;
   }

   @EventHandler
   public void onClick(InventoryClickEvent event) {
      InventoryHolder holder = event.getInventory().getHolder();
      if (holder instanceof GuiHolder gui) {
         HumanEntity var5 = event.getWhoClicked();
         if (var5 instanceof Player player) {
            GuiHolder.Menu menu = gui.menu();
            if (menu == GuiHolder.Menu.KIT_EDIT) {
               this.handleKitEdit(event, gui, player);
            } else if (menu == GuiHolder.Menu.RECIPE_EDIT) {
               this.handleRecipeEdit(event, gui, player);
            } else {
               event.setCancelled(true);
               int slot = event.getRawSlot();
               if (slot >= 0 && slot < event.getInventory().getSize()) {
                  boolean admin = player.hasPermission("aegiscore.admin");
                  ClickType click = event.getClick();
                  if (slot == 53 && (menu == GuiHolder.Menu.SETTINGS_1 || menu == GuiHolder.Menu.SETTINGS_2 || menu == GuiHolder.Menu.SETTINGS_3 || menu == GuiHolder.Menu.SETTINGS_4 || menu == GuiHolder.Menu.HUB) && event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.HOPPER) {
                     this.plugin.search().beginSearch(player.getUniqueId());
                     player.closeInventory();
                     player.sendMessage(Text.c("&aType your search query in chat. You have 60 seconds."));
                  } else {
                     switch (menu) {
                        case SETTINGS_1:
                           if (admin) {
                              this.page1(player, slot, click);
                           }
                           break;
                        case SETTINGS_2:
                           if (admin) {
                              this.page2(player, slot, click);
                           }
                           break;
                        case SETTINGS_3:
                           if (admin) {
                              this.page3(player, slot, click);
                           }
                           break;
                        case SETTINGS_4:
                           if (admin) {
                              this.page4(player, slot, click);
                           }
                           break;
                        case MOD_BLOCKER:
                           if (admin) {
                              this.modBlocker(player, slot, click);
                           }
                           break;
                        case NETHERITE_BAN:
                           if (admin) {
                              this.netheriteBan(player, slot, click);
                           }
                           break;
                        case TELEPORT:
                           if (admin) {
                              this.teleport(player, slot, click);
                           }
                           break;
                        case SERVER:
                           if (admin) {
                              this.server(player, slot, click);
                           }
                           break;
                        case LOOT_BOXES:
                           if (admin) {
                              this.lootBoxes(player, slot, click);
                           }
                           break;
                        case COMMANDS:
                           if (admin) {
                              this.commands(player, slot, click);
                           }
                           break;
                        case UTILITIES:
                           if (admin) {
                              this.utilities(player, slot, click);
                           }
                           break;
                        case MINING:
                           if (admin) {
                              this.mining(player, slot, click);
                           }
                           break;
                        case HUB:
                           if (admin) {
                              this.hub(player, slot, click);
                           }
                           break;
                        case POTIONS:
                           if (admin) {
                              this.potions(player, slot, click);
                           }
                           break;
                        case RITUAL:
                           if (admin) {
                              this.ritual(player, slot, click);
                           }
                           break;
                        case COMBAT:
                           if (admin) {
                              this.combat(player, slot, click);
                           }
                           break;
                        case GOLDEN_HEADS:
                           if (admin) {
                              this.goldenHeads(player, slot, click);
                           }
                           break;
                        case ANTICHEAT:
                           if (admin) {
                              this.antiCheat(player, slot, click);
                           }
                           break;
                        case DAMAGE_LIMIT:
                           if (admin) {
                              this.damageLimit(player, slot, click);
                           }
                           break;
                        case ENCHANT_CAPS:
                           if (admin) {
                              this.enchantCaps(player, slot, click);
                           }
                           break;
                        case KITS:
                           this.kits(player, slot, click, admin);
                           break;
                        case RECIPES:
                           if (admin) {
                              this.recipes(player, slot, click);
                           }
                           break;
                        case VIEW_ONLY:
                           if (slot == event.getInventory().getSize() - 1 && event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.BARRIER) {
                              player.closeInventory();
                           }
                     }

                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onDrag(InventoryDragEvent event) {
      InventoryHolder holder = event.getInventory().getHolder();
      if (holder instanceof GuiHolder gui) {
         GuiHolder.Menu menu = gui.menu();
         if (menu != GuiHolder.Menu.KIT_EDIT && menu != GuiHolder.Menu.RECIPE_EDIT) {
            event.setCancelled(true);
            return;
         }

         int top = event.getInventory().getSize();
         for(int raw : event.getRawSlots()) {
            if (raw >= 0 && raw < top) {
               if (menu == GuiHolder.Menu.KIT_EDIT) {
                  if (raw >= 45) {
                     event.setCancelled(true);
                     return;
                  }
               } else if (!this.isEditableRecipeSlot(raw)) {
                  event.setCancelled(true);
                  return;
               }
            }
         }
      }
   }

   private boolean isEditableRecipeSlot(int raw) {
      if (raw == 24) {
         return true;
      }

      for(int g : RECIPE_GRID) {
         if (g == raw) {
            return true;
         }
      }

      return false;
   }

   private void addInt(String key, int step, int ltMax) {
      int v = this.plugin.settings().getInt(key);
      if (v < ltMax) {
         int next = (int)Math.min((long)ltMax, (long)v + (long)step);
         this.plugin.settings().setInt(key, next);
      }

   }

   private void subInt(String key, int step, int gtMin) {
      int v = this.plugin.settings().getInt(key);
      if (v > gtMin) {
         int next = (int)Math.max((long)gtMin, (long)v - (long)step);
         this.plugin.settings().setInt(key, next);
      }

   }

   private void addDouble(String key, double step, double ltMax) {
      double v = this.plugin.settings().getDouble(key);
      if (v < ltMax) {
         double next = Math.min(ltMax, (double)Math.round((v + step) * 100.0) / 100.0);
         this.plugin.settings().setDouble(key, next);
      }

   }

   private void subDouble(String key, double step, double gtMin) {
      double v = this.plugin.settings().getDouble(key);
      if (v > gtMin) {
         double next = Math.max(gtMin, (double)Math.round((v - step) * 100.0) / 100.0);
         this.plugin.settings().setDouble(key, next);
      }

   }

   private boolean left(ClickType c) {
      return c == ClickType.LEFT;
   }

   private boolean right(ClickType c) {
      return c == ClickType.RIGHT;
   }

   private boolean shiftLeft(ClickType c) {
      return c == ClickType.SHIFT_LEFT;
   }

   private boolean shiftRight(ClickType c) {
      return c == ClickType.SHIFT_RIGHT;
   }

   private boolean drop(ClickType c) {
      return c == ClickType.DROP || c == ClickType.CONTROL_DROP;
   }

   private void page1(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.neth-ban");
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.pvp-ban");
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-crystal-pvp");
            break;
         case 13:
            if (this.left(c)) {
               this.menus.openPotions(p);
               Gui.click(p);
            }

            return;
         case 14:
            if (this.left(c)) {
               this.plugin.settings().toggle("options.mace-one-time-craft");
            } else if (this.right(c)) {
               this.plugin.settings().toggle("options.ban-mace");
            } else if (this.drop(c)) {
               this.plugin.settings().toggle("options.mace-stuns-shield");
            } else {
               if (!this.shiftLeft(c)) {
                  return;
               }

               this.plugin.settings().setBool("state.mace-crafted", false);
               p.sendMessage(Text.c("&aOne time craft mace has been reset!"));
            }
            break;
         case 15:
            if (this.left(c)) {
               this.plugin.settings().toggle("options.ban-pearl");
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.plugin.settings().toggle("options.lifesteal-pearl");
            }
            break;
         case 16:
            if (this.left(c)) {
               this.plugin.settings().toggle("options.allow-nether");
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.plugin.settings().toggle("options.allow-end");
            }
            break;
         case 17:
         case 18:
         case 26:
         case 27:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         default:
            return;
         case 19:
            if (this.left(c)) {
               this.addInt("numbers.mace-cooldown", 1, 20);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.mace-cooldown", 1, 1);
            }
            break;
         case 20:
            if (this.left(c)) {
               this.addInt("numbers.sharpness-level", 1, 5);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.sharpness-level", 1, 1);
            }
            break;
         case 21:
            if (this.left(c)) {
               this.addInt("numbers.protection-level", 1, 4);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.protection-level", 1, 1);
            }
            break;
         case 22:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-tier2-potions");
            break;
         case 23:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-strength-potions");
            break;
         case 24:
            if (this.left(c)) {
               this.addDouble("numbers.windcharge-cooldown", (double)0.5F, (double)5.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("numbers.windcharge-cooldown", (double)0.5F, (double)0.5F);
            }
            break;
         case 25:
            if (!this.left(c)) {
               return;
            }

            boolean now = this.plugin.settings().toggle("options.health-indicator");
            this.plugin.serverRules().applyHealthIndicator(now);
            break;
         case 28:
            if (this.left(c)) {
               this.addInt("numbers.pearl-cooldown", 1, 20);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.pearl-cooldown", 1, 0);
            }
            break;
         case 29:
            if (this.left(c)) {
               this.addInt("numbers.egap-cooldown", 1, 20);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.egap-cooldown", 1, 1);
            }
            break;
         case 30:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.naked-protection");
            break;
         case 31:
            if (this.left(c)) {
               this.addDouble("numbers.shield-cooldown", (double)1.0F, (double)20.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("numbers.shield-cooldown", (double)1.0F, (double)1.0F);
            }
            break;
         case 32:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-villager-killing");
            break;
         case 33:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-minecart");
            break;
         case 34:
            if (this.left(c) || this.right(c)) {
               this.menus.openRitual(p);
               Gui.click(p);
            }

            return;
         case 50:
            if (this.left(c)) {
               this.menus.openPage2(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openPage1(p);
      Gui.click(p);
   }

   private void page2(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.addInt("numbers.lunge-swap-cooldown", 1, 100);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.lunge-swap-cooldown", 1, 1);
            }
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-bed-bombing");
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.spec-death");
            break;
         case 13:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.faster-happy-ghast");
            break;
         case 14:
            if (this.left(c)) {
               this.addInt("numbers.gap-cooldown", 1, 20);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.gap-cooldown", 1, 1);
            }
            break;
         case 15:
            if (this.left(c)) {
               this.menus.openCombat(p);
               Gui.click(p);
            }

            return;
         case 16:
         case 17:
         case 18:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 49:
         default:
            return;
         case 19:
            if (!this.left(c)) {
               return;
            }

            boolean now = this.plugin.settings().toggle("options.one-player-sleep");
            this.plugin.serverRules().applyOnePlayerSleep(now);
            break;
         case 20:
            if (this.left(c)) {
               this.addInt("numbers.fire-aspect-level", 1, 2);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.fire-aspect-level", 1, 0);
            }
            break;
         case 21:
            if (this.left(c)) {
               this.addInt("numbers.breach-level", 1, 4);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.breach-level", 1, 0);
            }
            break;
         case 22:
            if (this.left(c)) {
               this.addInt("numbers.density-level", 1, 5);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.density-level", 1, 0);
            }
            break;
         case 23:
            if (this.left(c)) {
               this.addInt("numbers.power-level", 1, 5);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.power-level", 1, 0);
            }
            break;
         case 24:
            if (this.left(c)) {
               this.addInt("numbers.punch-level", 1, 2);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.punch-level", 1, 0);
            }
            break;
         case 25:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.allow-string-command");
            break;
         case 48:
            if (this.left(c)) {
               this.menus.openHub(p);
               Gui.click(p);
            }

            return;
         case 50:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openPage2(p);
      Gui.click(p);
   }

   private void page3(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.menus.openCombat(p);
               Gui.click(p);
            }

            return;
         case 11:
            if (this.left(c)) {
               this.menus.openDamageLimit(p);
               Gui.click(p);
            }

            return;
         case 12:
            if (this.left(c)) {
               this.menus.openGoldenHeads(p);
               Gui.click(p);
            }

            return;
         case 13:
            if (this.left(c)) {
               this.menus.openKits(p);
               Gui.click(p);
            }

            return;
         case 14:
            if (this.left(c)) {
               this.menus.openRecipes(p);
               Gui.click(p);
            }

            return;
         case 15:
            if (this.left(c)) {
               p.sendMessage(Text.c("&7Create an anvil recipe: &6/aegiscore anvil <name> <first> <second> [cost]"));
            }

            return;
         case 16:
            if (this.left(c)) {
               p.sendMessage(Text.c("&7Create a smelt recipe: &6/aegiscore smelt <name> <input> [xp] [ticks]"));
            }

            return;
         case 17:
         case 18:
         case 26:
         case 27:
         case 35:
         case 36:
         case 37:
         case 39:
         case 41:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 49:
         default:
            return;
         case 19:
            if (this.left(c)) {
               this.menus.openModBlocker(p);
               Gui.click(p);
            }

            return;
         case 20:
            if (this.left(c)) {
               this.menus.openAntiCheat(p);
               Gui.click(p);
            }

            return;
         case 21:
            if (this.left(c)) {
               this.menus.openNetheriteBan(p);
               Gui.click(p);
            }

            return;
         case 22:
            if (this.left(c)) {
               this.menus.openServer(p);
               Gui.click(p);
            }

            return;
         case 23:
            if (this.left(c)) {
               this.menus.openTeleport(p);
               Gui.click(p);
            }

            return;
         case 24:
            if (this.left(c)) {
               this.menus.openLootBoxes(p);
               Gui.click(p);
            }

            return;
         case 25:
            if (this.left(c)) {
               this.menus.openRitual(p);
               Gui.click(p);
            }

            return;
         case 28:
            if (this.left(c)) {
               this.plugin.settings().toggle("new-features.cobweb-decay");
            } else if (this.right(c)) {
               this.addInt("new-features.cobweb-decay-seconds", 5, 300);
            } else {
               if (!this.shiftRight(c)) {
                  return;
               }

               this.subInt("new-features.cobweb-decay-seconds", 5, 5);
            }
            break;
         case 29:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.disable-fire-spread");
            break;
         case 30:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.disable-phantoms");
            break;
         case 31:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.ban-stasis-chamber");
            break;
         case 32:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.inventory-rollback");
            break;
         case 33:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("player-head-drop.enabled");
            break;
         case 34:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.allow-string-command");
            break;
         case 38:
            if (this.left(c)) {
               this.menus.openCommands(p);
               Gui.click(p);
            }

            return;
         case 40:
            if (this.left(c)) {
               this.menus.openUtilities(p);
               Gui.click(p);
            }

            return;
         case 42:
            if (this.left(c)) {
               this.menus.openMining(p);
               Gui.click(p);
            }

            return;
         case 48:
            if (this.left(c)) {
               this.menus.openPage2(p);
               Gui.click(p);
            }

            return;
         case 50:
            if (this.left(c)) {
               this.menus.openPage4(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openPage3(p);
      Gui.click(p);
   }

   private void page4(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("world.block-placing");
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("world.block-breaking");
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("world.mob-spawning");
            break;
         case 13:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("world.mob-griefing");
            break;
         case 14:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("shield.enabled");
            break;
         case 15:
            if (!this.left(c)) {
               return;
            }

            boolean now = this.plugin.settings().toggle("options.one-player-sleep");
            this.plugin.serverRules().applyOnePlayerSleep(now);
            break;
         case 16:
            if (this.left(c)) {
               this.plugin.settings().toggle("options.allow-nether");
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.plugin.settings().toggle("options.allow-end");
            }
            break;
         case 17:
         case 18:
         case 26:
         case 27:
         case 35:
         case 36:
         case 44:
         case 45:
         case 46:
         case 47:
         default:
            return;
         case 19:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-villager-killing");
            break;
         case 20:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-bed-bombing");
            break;
         case 21:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.ban-minecart");
            break;
         case 22:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.naked-protection");
            break;
         case 23:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("book-limit.enabled");
            break;
         case 24:
            if (!this.left(c)) {
               return;
            }

            boolean healthNow = this.plugin.settings().toggle("options.health-indicator");
            this.plugin.serverRules().applyHealthIndicator(healthNow);
            break;
         case 25:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.spec-death");
            break;
         case 28:
            if (this.left(c)) {
               this.addDouble("numbers.windcharge-cooldown", (double)0.5F, (double)20.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("numbers.windcharge-cooldown", (double)0.5F, (double)0.0F);
            }
            break;
         case 29:
            if (this.left(c)) {
               this.addDouble("numbers.shield-cooldown", (double)1.0F, (double)20.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("numbers.shield-cooldown", (double)1.0F, (double)0.0F);
            }
            break;
         case 30:
            if (this.left(c)) {
               this.addInt("numbers.gap-cooldown", 1, 120);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.gap-cooldown", 1, 0);
            }
            break;
         case 31:
            if (this.left(c)) {
               this.addInt("numbers.egap-cooldown", 1, 3600);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.egap-cooldown", 1, 0);
            }
            break;
         case 32:
            if (this.left(c)) {
               this.addInt("numbers.pearl-cooldown", 1, 120);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.pearl-cooldown", 1, 0);
            }
            break;
         case 33:
            if (this.left(c)) {
               this.addInt("heal.cooldown-seconds", 1, 3600);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("heal.cooldown-seconds", 1, 0);
            }
            break;
         case 34:
            if (this.left(c)) {
               this.addInt("numbers.mace-cooldown", 1, 60);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.mace-cooldown", 1, 1);
            }
            break;
         case 37:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.faster-happy-ghast");
            break;
         case 38:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.disable-phantoms");
            break;
         case 39:
            if (this.left(c)) {
               this.plugin.settings().toggle("new-features.cobweb-decay");
            } else if (this.right(c)) {
               this.addInt("new-features.cobweb-decay-seconds", 5, 300);
            } else {
               if (!this.shiftRight(c)) {
                  return;
               }

               this.subInt("new-features.cobweb-decay-seconds", 5, 5);
            }
            break;
         case 40:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.disable-fire-spread");
            break;
         case 41:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.ban-stasis-chamber");
            break;
         case 42:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.inventory-rollback");
            break;
         case 43:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("player-head-drop.enabled");
            break;
         case 48:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openPage4(p);
      Gui.click(p);
   }

   private void modBlocker(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("mod-blocker.enabled");
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("mod-blocker.translation-check");
            break;
         case 12:
            if (this.left(c)) {
               this.plugin.modCatalog().load();
               p.sendMessage(Text.c("&aReloaded &6" + this.plugin.modCatalog().all().size() + " &amod entries."));
            }

            return;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
         default:
            return;
      }

      this.menus.openModBlocker(p);
      Gui.click(p);
   }

   private void netheriteBan(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("options.neth-ban");
            break;
         case 11:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         default:
            return;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("netherite-ban.block-anvil");
            break;
         case 13:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("netherite-ban.block-smithing");
            break;
         case 14:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("netherite-ban.strip-worn");
            break;
         case 15:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("netherite-ban.strip-inventory");
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openNetheriteBan(p);
      Gui.click(p);
   }

   private void teleport(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.plugin.settings().toggle("teleport.tpa-enabled");
            } else if (this.right(c)) {
               this.addInt("teleport.tpa-timeout-seconds", 5, 600);
            } else {
               if (!this.shiftRight(c)) {
                  return;
               }

               this.subInt("teleport.tpa-timeout-seconds", 5, 10);
            }
            break;
         case 11:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         default:
            return;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("teleport.rtp-enabled");
            break;
         case 13:
            if (this.left(c)) {
               this.addInt("teleport.rtp-min-radius", 100, 100000);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("teleport.rtp-min-radius", 100, 0);
            }
            break;
         case 14:
            if (this.left(c)) {
               this.addInt("teleport.rtp-max-radius", 500, 1000000);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("teleport.rtp-max-radius", 500, 500);
            }
            break;
         case 15:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("teleport.back-enabled");
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openTeleport(p);
      Gui.click(p);
   }

   private void server(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            boolean now = this.plugin.settings().toggle("maintenance.enabled");
            if (now) {
               this.plugin.maintenance().kickNonAdmins();
            }
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("chat-filter.enabled");
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
         default:
            return;
      }

      this.menus.openServer(p);
      Gui.click(p);
   }

   private void lootBoxes(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.plugin.settings().toggle("loot-boxes.enabled");
               this.menus.openLootBoxes(p);
               Gui.click(p);
               return;
            }

            return;
         case 11:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         default:
            return;
         case 12:
            if (this.left(c)) {
               p.getInventory().addItem(new ItemStack[]{this.plugin.lootBoxes().make(LootBoxes.BoxType.ANCIENT)});
               p.sendMessage(Text.c("&aGiven an Ancient Box."));
            }

            return;
         case 13:
            if (this.left(c)) {
               p.getInventory().addItem(new ItemStack[]{this.plugin.lootBoxes().make(LootBoxes.BoxType.TIPPED)});
               p.sendMessage(Text.c("&aGiven a Tipped Arrow Box."));
            }

            return;
         case 14:
            if (this.left(c)) {
               p.getInventory().addItem(new ItemStack[]{this.plugin.lootBoxes().make(LootBoxes.BoxType.ITEM)});
               p.sendMessage(Text.c("&aGiven an Item Box."));
            }

            return;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

      }
   }

   private void commands(Player p, int slot, ClickType c) {
      if (slot == 49) {
         if (this.left(c)) {
            this.menus.openUtilities(p);
            Gui.click(p);
         }

      } else {
         String name = Menus.commandNameForSlot(slot);
         if (name != null) {
            if (this.left(c)) {
               this.plugin.settings().toggle(Keys.command(name));
               this.menus.openCommands(p);
               Gui.click(p);
            }
         }
      }
   }

   private void hub(Player p, int slot, ClickType c) {
      if (this.left(c)) {
         switch (slot) {
            case 10:
               this.menus.openCombat(p);
               break;
            case 11:
               this.menus.openPage4(p);
               break;
            case 12:
               this.menus.openDamageLimit(p);
               break;
            case 13:
               this.menus.openPotions(p);
               break;
            case 14:
               this.menus.openRitual(p);
               break;
            case 15:
               this.menus.openGoldenHeads(p);
               break;
            case 16:
               this.menus.openEnchantCaps(p);
               break;
            case 17:
            case 18:
            case 26:
            case 27:
            case 35:
            case 36:
            case 44:
            case 45:
            case 46:
            case 47:
            case 48:
            default:
               return;
            case 19:
               this.menus.openKits(p);
               break;
            case 20:
               this.menus.openRecipes(p);
               break;
            case 21:
               p.sendMessage(Text.c("&7Create an anvil recipe: &6/aegiscore anvil <name> <first> <second> [cost]"));
               break;
            case 22:
               p.sendMessage(Text.c("&7Create a smelt recipe: &6/aegiscore smelt <name> <input> [xp] [ticks]"));
               break;
            case 23:
               this.menus.openMining(p);
               break;
            case 24:
               this.menus.openLootBoxes(p);
               break;
            case 25:
               this.menus.openMining(p);
               break;
            case 28:
               this.menus.openModBlocker(p);
               break;
            case 29:
               this.menus.openAntiCheat(p);
               break;
            case 30:
               this.menus.openAntiCheat(p);
               break;
            case 31:
               this.menus.openAntiCheat(p);
               break;
            case 32:
               this.menus.openAntiCheat(p);
               break;
            case 33:
               this.menus.openNetheriteBan(p);
               break;
            case 34:
               this.menus.openPage4(p);
               break;
            case 37:
               this.menus.openPage4(p);
               break;
            case 38:
               this.menus.openTeleport(p);
               break;
            case 39:
               this.menus.openServer(p);
               break;
            case 40:
               this.menus.openUtilities(p);
               break;
            case 41:
               this.menus.openCommands(p);
               break;
            case 42:
               this.menus.openPage3(p);
               break;
            case 43:
               this.menus.openPage3(p);
               break;
            case 49:
               p.closeInventory();
               return;
         }

         Gui.click(p);
      }
   }

   private void cycleMinimapSubtoggle() {
      String[] keys = new String[]{"anti-minimap.no-minimap", "anti-minimap.no-radar-players", "anti-minimap.no-radar-mobs", "anti-minimap.no-nether-radar", "anti-minimap.no-waypoints"};
      this.plugin.settings().toggle(keys[this.miniMapCycle % keys.length]);
      ++this.miniMapCycle;
   }

   private void mining(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("tree-miner.enabled");
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("tree-miner.sneak-only");
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("tree-miner.require-axe");
            break;
         case 13:
            if (this.left(c)) {
               this.addInt("tree-miner.max-blocks", 10, 1000);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("tree-miner.max-blocks", 10, 10);
            }
            break;
         case 14:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("tree-miner.also-leaves");
            break;
         case 15:
         case 17:
         case 18:
         case 24:
         case 25:
         default:
            return;
         case 16:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("brewing-recipes.enabled");
            break;
         case 19:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("vein-miner.enabled");
            break;
         case 20:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("vein-miner.sneak-only");
            break;
         case 21:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("vein-miner.require-pickaxe");
            break;
         case 22:
            if (this.left(c)) {
               this.addInt("vein-miner.max-blocks", 8, 256);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("vein-miner.max-blocks", 8, 8);
            }
            break;
         case 23:
            if (this.left(c)) {
               this.plugin.settings().toggle("tree-miner.damage-tool");
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.plugin.settings().toggle("vein-miner.damage-tool");
            }
            break;
         case 26:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openMining(p);
      Gui.click(p);
   }

   private void utilities(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.addInt("utilities.repair-cooldown-seconds", 10, 3600);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("utilities.repair-cooldown-seconds", 10, 0);
            }
            break;
         case 11:
            if (this.left(c)) {
               this.addDouble("utilities.fly-speed", 0.05, (double)1.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("utilities.fly-speed", 0.05, 0.05);
            }
            break;
         case 12:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         default:
            return;
         case 13:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("utilities.motd-enabled");
            break;
         case 14:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("utilities.death-coords");
            break;
         case 15:
            if (this.left(c)) {
               this.addInt("utilities.nick-max-length", 1, 48);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("utilities.nick-max-length", 1, 1);
            }
            break;
         case 16:
            if (this.left(c)) {
               this.menus.openCommands(p);
               Gui.click(p);
            }

            return;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openUtilities(p);
      Gui.click(p);
   }

   private void potions(Player p, int slot, ClickType c) {
      if (slot == 43) {
         if (this.left(c)) {
            this.menus.openPage1(p);
            Gui.click(p);
         }

      } else if (slot == 44) {
         if (this.left(c)) {
            this.plugin.settings().toggle("potion-bans.all");
            this.menus.openPotions(p);
            Gui.click(p);
         }

      } else {
         String key = this.potionKey(slot);
         if (key != null) {
            if (this.left(c)) {
               this.plugin.settings().toggle("potion-bans." + key);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.plugin.settings().toggle("potion-bans-tier2." + key);
            }

            this.menus.openPotions(p);
            Gui.click(p);
         }
      }
   }

   private String potionKey(int slot) {
      String var10000;
      switch (slot) {
         case 10:
            var10000 = "strength";
            break;
         case 11:
            var10000 = "swiftness";
            break;
         case 12:
            var10000 = "regeneration";
            break;
         case 13:
            var10000 = "luck";
            break;
         case 14:
            var10000 = "fireresistance";
            break;
         case 15:
            var10000 = "healing";
            break;
         case 16:
            var10000 = "harming";
            break;
         case 17:
         case 18:
         case 26:
         case 27:
         default:
            var10000 = null;
            break;
         case 19:
            var10000 = "jump";
            break;
         case 20:
            var10000 = "nightvision";
            break;
         case 21:
            var10000 = "invisibility";
            break;
         case 22:
            var10000 = "waterbreathing";
            break;
         case 23:
            var10000 = "slowfalling";
            break;
         case 24:
            var10000 = "turtlemaster";
            break;
         case 25:
            var10000 = "poison";
            break;
         case 28:
            var10000 = "weakness";
            break;
         case 29:
            var10000 = "slowness";
      }

      return var10000;
   }

   private void ritual(Player p, int slot, ClickType c) {
      if (slot == 0) {
         if (!this.left(c)) {
            return;
         }

         this.plugin.settings().toggle("systems.rituals");
      } else if (slot == 1) {
         if (this.left(c)) {
            this.addInt("ritual.radius", 1, Integer.MAX_VALUE);
         } else if (this.shiftLeft(c)) {
            this.addInt("ritual.radius", 10, Integer.MAX_VALUE);
         } else if (this.right(c)) {
            this.subInt("ritual.radius", 1, 1);
         } else {
            if (!this.shiftRight(c)) {
               return;
            }

            this.subInt("ritual.radius", 10, 10);
         }
      } else if (slot == 2) {
         if (this.left(c)) {
            this.addInt("ritual.duration", 1, Integer.MAX_VALUE);
         } else if (this.shiftLeft(c)) {
            this.addInt("ritual.duration", 10, Integer.MAX_VALUE);
         } else if (this.right(c)) {
            this.subInt("ritual.duration", 1, 1);
         } else {
            if (!this.shiftRight(c)) {
               return;
            }

            this.subInt("ritual.duration", 10, 10);
         }
      } else {
         if (slot != 3) {
            return;
         }

         this.cycleColor(this.left(c) ? 1 : (this.right(c) ? -1 : 0));
      }

      this.menus.openRitual(p);
      Gui.click(p);
   }

   private void cycleColor(int direction) {
      if (direction != 0) {
         String current = this.plugin.settings().getString("ritual.color");
         int idx = RITUAL_COLORS.indexOf(current);
         if (idx < 0) {
            idx = 0;
         }

         idx = (idx + direction + RITUAL_COLORS.size()) % RITUAL_COLORS.size();
         this.plugin.settings().setString("ritual.color", (String)RITUAL_COLORS.get(idx));
      }
   }

   private void combat(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.addInt("combat.timer", 1, Integer.MAX_VALUE);
            } else if (this.shiftLeft(c)) {
               this.addInt("combat.timer", 10, Integer.MAX_VALUE);
            } else if (this.right(c)) {
               this.subInt("combat.timer", 1, 1);
            } else {
               if (!this.shiftRight(c)) {
                  return;
               }

               this.subInt("combat.timer", 10, 10);
            }
            break;
         case 11:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("combat.no-restock");
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("combat.kill-on-quit");
            break;
         case 13:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         default:
            return;
         case 14:
            if (!this.left(c)) {
               return;
            }

            String display = this.plugin.settings().getString("combat.display");
            this.plugin.settings().setString("combat.display", "actionbar".equalsIgnoreCase(display) ? "bossbar" : "actionbar");
            break;
         case 15:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("combat.ban-commands");
            break;
         case 16:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("combat.enabled");
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openCombat(p);
      Gui.click(p);
   }

   private void goldenHeads(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("golden-heads.enabled");
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("golden-heads.drop-on-player-death");
            break;
         case 14:
            if (this.left(c)) {
               this.addInt("golden-heads.heal-hearts", 1, 20);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("golden-heads.heal-hearts", 1, 0);
            }
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
         default:
            return;
      }

      this.menus.openGoldenHeads(p);
      Gui.click(p);
   }

   private void antiCheat(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.anti-alt");
            break;
         case 11:
            if (this.left(c)) {
               this.addInt("new-features.max-accounts-per-ip", 1, 20);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("new-features.max-accounts-per-ip", 1, 1);
            }
            break;
         case 12:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("new-features.anti-vpn");
            break;
         case 13:
         case 17:
         case 18:
         case 19:
         case 20:
         default:
            return;
         case 14:
            if (this.left(c)) {
               this.plugin.settings().toggle("anti-indicators.health");
            } else if (this.right(c)) {
               this.addDouble("anti-indicators.health-bucket", (double)1.0F, (double)20.0F);
            } else {
               if (!this.shiftRight(c)) {
                  return;
               }

               this.subDouble("anti-indicators.health-bucket", (double)1.0F, (double)1.0F);
            }
            break;
         case 15:
            if (this.left(c)) {
               this.plugin.settings().toggle("anti-indicators.durability");
            } else if (this.right(c)) {
               this.addInt("anti-indicators.durability-bucket", 5, 500);
            } else {
               if (!this.shiftRight(c)) {
                  return;
               }

               this.subInt("anti-indicators.durability-bucket", 5, 5);
            }
            break;
         case 16:
            if (this.left(c)) {
               this.plugin.settings().toggle("anti-minimap.enabled");
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.cycleMinimapSubtoggle();
            }
            break;
         case 21:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("anti-xray.enabled");
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openAntiCheat(p);
      Gui.click(p);
   }

   private void damageLimit(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (!this.left(c)) {
               return;
            }

            this.plugin.settings().toggle("mace-damage-limiter.enabled");
            break;
         case 12:
            if (this.left(c)) {
               this.addDouble("mace-damage-limiter.max-mace-damage", (double)1.0F, (double)1000.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("mace-damage-limiter.max-mace-damage", (double)1.0F, (double)1.0F);
            }
            break;
         case 14:
            if (this.left(c)) {
               this.addDouble("mace-damage-limiter.max-spear-damage", (double)1.0F, (double)1000.0F);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subDouble("mace-damage-limiter.max-spear-damage", (double)1.0F, (double)1.0F);
            }
            break;
         case 22:
            if (this.left(c)) {
               this.menus.openPage3(p);
               Gui.click(p);
            }

            return;
         default:
            return;
      }

      this.menus.openDamageLimit(p);
      Gui.click(p);
   }

   private void enchantCaps(Player p, int slot, ClickType c) {
      switch (slot) {
         case 10:
            if (this.left(c)) {
               this.addInt("numbers.sharpness-level", 1, 5);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.sharpness-level", 1, 1);
            }
            break;
         case 11:
            if (this.left(c)) {
               this.addInt("numbers.protection-level", 1, 4);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.protection-level", 1, 1);
            }
            break;
         case 12:
            if (this.left(c)) {
               this.addInt("numbers.fire-aspect-level", 1, 2);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.fire-aspect-level", 1, 0);
            }
            break;
         case 13:
            if (this.left(c)) {
               this.addInt("numbers.breach-level", 1, 4);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.breach-level", 1, 0);
            }
            break;
         case 14:
            if (this.left(c)) {
               this.addInt("numbers.density-level", 1, 5);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.density-level", 1, 0);
            }
            break;
         case 15:
            if (this.left(c)) {
               this.addInt("numbers.power-level", 1, 5);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.power-level", 1, 0);
            }
            break;
         case 16:
            if (this.left(c)) {
               this.addInt("numbers.punch-level", 1, 2);
            } else {
               if (!this.right(c)) {
                  return;
               }

               this.subInt("numbers.punch-level", 1, 0);
            }
            break;
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         default:
            return;
         case 22:
            if (this.left(c)) {
               this.menus.openHub(p);
               Gui.click(p);
            }

            return;
      }

      this.menus.openEnchantCaps(p);
      Gui.click(p);
   }

   private void kits(Player p, int slot, ClickType c, boolean admin) {
      List<Kit> all = this.plugin.kits().all();
      int size = p.getOpenInventory().getTopInventory().getSize();
      if (slot == size - 1) {
         if (this.left(c)) {
            this.menus.openPage3(p);
            Gui.click(p);
         }

      } else if (admin && slot == size - 2) {
         p.sendMessage(Text.c("&7Use &6/kit create <name> &7to make a new kit."));
      } else {
         if (slot < all.size()) {
            Kit kit = (Kit)all.get(slot);
            if (this.shiftLeft(c) && admin) {
               this.menus.openKitEdit(p, kit.name());
               Gui.click(p);
            } else if (this.left(c)) {
               this.plugin.kits().claim(p, kit);
               this.menus.openKits(p);
            }
         }

      }
   }

   private void recipes(Player p, int slot, ClickType c) {
      List<CustomRecipe> all = this.plugin.recipes().all();
      int size = p.getOpenInventory().getTopInventory().getSize();
      if (slot == size - 1) {
         if (this.left(c)) {
            this.menus.openPage3(p);
            Gui.click(p);
         }

      } else if (slot == size - 2) {
         p.sendMessage(Text.c("&7Use &6/aegiscore recipe <name> &7to make a new recipe."));
      } else {
         if (slot < all.size() && this.left(c)) {
            this.menus.openRecipeEdit(p, ((CustomRecipe)all.get(slot)).name());
            Gui.click(p);
         }

      }
   }

   private void handleKitEdit(InventoryClickEvent event, GuiHolder gui, Player player) {
      if (!player.hasPermission("aegiscore.admin")) {
         event.setCancelled(true);
      } else {
         int raw = event.getRawSlot();
         int top = event.getInventory().getSize();
         if (raw >= 45 && raw < top) {
            event.setCancelled(true);
            String name = gui.context();
            switch (raw) {
               case 45:
                  Kit kit = this.plugin.kits().get(name);
                  if (kit != null) {
                     this.saveKit(event.getInventory(), name);
                     ClickType c = event.getClick();
                     if (this.shiftLeft(c)) {
                        kit.setCooldownSeconds(kit.cooldownSeconds() + 10);
                     } else if (this.left(c)) {
                        kit.setCooldownSeconds(kit.cooldownSeconds() + 1);
                     } else if (this.shiftRight(c)) {
                        kit.setCooldownSeconds(kit.cooldownSeconds() - 10);
                     } else if (this.right(c)) {
                        kit.setCooldownSeconds(kit.cooldownSeconds() - 1);
                     }

                     this.plugin.kits().save();
                     this.menus.openKitEdit(player, name);
                  }
               case 46:
               case 47:
               case 48:
               case 50:
               case 51:
               default:
                  break;
               case 49:
                  this.saveKit(event.getInventory(), name);
                  player.closeInventory();
                  player.sendMessage(Text.c("&aKit &6" + name + " &asaved."));
                  break;
               case 52:
                  this.plugin.kits().delete(name);
                  player.closeInventory();
                  player.sendMessage(Text.c("&cKit &6" + name + " &cdeleted."));
                  break;
               case 53:
                  this.skipKitSaveOnClose.add(player.getUniqueId());
                  player.closeInventory();
                  player.sendMessage(Text.c("&7Cancelled kit edit."));
            }
         }

      }
   }

   private void saveKit(Inventory inv, String name) {
      Kit kit = this.plugin.kits().get(name);
      if (kit != null) {
         List<ItemStack> items = new ArrayList();

         for(int i = 0; i < 45; ++i) {
            ItemStack item = inv.getItem(i);
            if (item != null && !item.getType().isAir()) {
               items.add(item.clone());
            }
         }

         kit.setItems(items);
         this.plugin.kits().save();
      }
   }

   @EventHandler
   public void onClose(InventoryCloseEvent event) {
      InventoryHolder var3 = event.getInventory().getHolder();
      if (var3 instanceof GuiHolder gui) {
         if (gui.menu() == GuiHolder.Menu.KIT_EDIT && gui.context() != null) {
            if (this.skipKitSaveOnClose.remove(event.getPlayer().getUniqueId())) {
               return;
            }

            this.saveKit(event.getInventory(), gui.context());
         }
      }

   }

   private void handleRecipeEdit(InventoryClickEvent event, GuiHolder gui, Player player) {
      if (!player.hasPermission("aegiscore.admin")) {
         event.setCancelled(true);
      } else {
         int raw = event.getRawSlot();
         int top = event.getInventory().getSize();
         if (raw >= top && event.isShiftClick()) {
            event.setCancelled(true);
         } else if (raw >= 0 && raw < top) {
            if (!this.isEditableRecipeSlot(raw)) {
               event.setCancelled(true);
               String name = gui.context();
               if (raw == 23) {
                  this.saveRecipe(event.getInventory(), name);
                  player.closeInventory();
                  player.sendMessage(Text.c("&aRecipe &6" + name + " &asaved."));
               } else if (raw == 41) {
                  this.plugin.recipes().delete(name);
                  player.closeInventory();
                  player.sendMessage(Text.c("&cRecipe &6" + name + " &cdeleted."));
               } else if (raw == 44) {
                  player.closeInventory();
               }

            }
         }
      }
   }

   private void saveRecipe(Inventory inv, String name) {
      CustomRecipe recipe = this.plugin.recipes().createOrGet(name);
      Material[] grid = new Material[9];

      for(int i = 0; i < 9; ++i) {
         ItemStack item = inv.getItem(RECIPE_GRID[i]);
         grid[i] = item != null && !item.getType().isAir() ? item.getType() : Material.AIR;
      }

      ItemStack result = inv.getItem(24);
      CustomRecipe updated = new CustomRecipe(name, grid, result == null ? null : result.clone());
      this.plugin.recipes().put(updated);
   }
}
