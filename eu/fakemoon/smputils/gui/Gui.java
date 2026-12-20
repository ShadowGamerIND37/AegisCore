package eu.fakemoon.smputils.gui;

import eu.fakemoon.smputils.util.Items;
import eu.fakemoon.smputils.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class Gui {
   private Gui() {
   }

   public static Inventory chest(GuiHolder holder, int rows, String title) {
      Inventory inv = Bukkit.createInventory(holder, rows * 9, Text.title(title));
      holder.attach(inv);
      return inv;
   }

   public static Inventory hopper(GuiHolder holder, String title) {
      Inventory inv = Bukkit.createInventory(holder, InventoryType.HOPPER, Text.title(title));
      holder.attach(inv);
      return inv;
   }

   public static void click(Player player) {
      player.playSound(player.getLocation(), Sound.BLOCK_COMPARATOR_CLICK, 1.0F, 1.0F);
   }

   public static void fill(Inventory inv, int... slots) {
      for(int slot : slots) {
         inv.setItem(slot, Items.pane());
      }

   }

   public static void border(Inventory inv, Material accent, Material side, Material inner) {
      int size = inv.getSize();
      int rows = size / 9;
      ItemStack corner = Items.pane(Material.BLACK_STAINED_GLASS_PANE);
      ItemStack a = Items.pane(accent);
      ItemStack s = Items.pane(side);
      ItemStack i = Items.pane(inner);

      for(int slot = 0; slot < size; ++slot) {
         if (inv.getItem(slot) == null) {
            int row = slot / 9;
            int col = slot % 9;
            boolean top = row == 0;
            boolean bot = row == rows - 1;
            boolean left = col == 0;
            boolean right = col == 8;
            if (!top && !bot || !left && !right) {
               if (!top && !bot) {
                  if (!left && !right) {
                     inv.setItem(slot, i);
                  } else {
                     inv.setItem(slot, s);
                  }
               } else {
                  inv.setItem(slot, a);
               }
            } else {
               inv.setItem(slot, corner);
            }
         }
      }

   }
}
