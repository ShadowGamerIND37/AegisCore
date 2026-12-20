package eu.fakemoon.smputils.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GuiHolder implements InventoryHolder {
   private final Menu menu;
   private final String context;
   private Inventory inventory;

   public GuiHolder(Menu menu) {
      this(menu, (String)null);
   }

   public GuiHolder(Menu menu, @Nullable String context) {
      this.menu = menu;
      this.context = context;
   }

   public Menu menu() {
      return this.menu;
   }

   public @Nullable String context() {
      return this.context;
   }

   void attach(Inventory inventory) {
      this.inventory = inventory;
   }

   public @NotNull Inventory getInventory() {
      return this.inventory;
   }

   public static enum Menu {
      SETTINGS_1,
      SETTINGS_2,
      SETTINGS_3,
      SETTINGS_4,
      POTIONS,
      RITUAL,
      COMBAT,
      KITS,
      KIT_EDIT,
      RECIPES,
      RECIPE_EDIT,
      GOLDEN_HEADS,
      ANTICHEAT,
      DAMAGE_LIMIT,
      VIEW_ONLY,
      MOD_BLOCKER,
      NETHERITE_BAN,
      TELEPORT,
      SERVER,
      LOOT_BOXES,
      COMMANDS,
      UTILITIES,
      HUB,
      COOLDOWNS,
      ENCHANT_CAPS,
      WORLD_RULES,
      PROTECTIONS,
      CUSTOM_ITEMS,
      BOX_RULES,
      MINING,
      BREWING;

      // $FF: synthetic method
      private static Menu[] $values() {
         return new Menu[]{SETTINGS_1, SETTINGS_2, SETTINGS_3, SETTINGS_4, POTIONS, RITUAL, COMBAT, KITS, KIT_EDIT, RECIPES, RECIPE_EDIT, GOLDEN_HEADS, ANTICHEAT, DAMAGE_LIMIT, VIEW_ONLY, MOD_BLOCKER, NETHERITE_BAN, TELEPORT, SERVER, LOOT_BOXES, COMMANDS, UTILITIES, HUB, COOLDOWNS, ENCHANT_CAPS, WORLD_RULES, PROTECTIONS, CUSTOM_ITEMS, BOX_RULES, MINING, BREWING};
      }
   }
}
