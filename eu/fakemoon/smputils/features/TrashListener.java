package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.util.Text;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class TrashListener implements Listener {
   private static final String TRASH_TITLE = "Trash — items here are deleted";

   @EventHandler
   public void onClose(InventoryCloseEvent event) {
      String title = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
      if ("Trash — items here are deleted".equals(title)) {
         Inventory inv = event.getInventory();
         boolean hadItems = false;

         for(ItemStack item : inv.getContents()) {
            if (item != null && !item.getType().isAir()) {
               hadItems = true;
               break;
            }
         }

         inv.clear();
         if (hadItems) {
            event.getPlayer().sendMessage(Text.c("&7Trash emptied."));
         }

      }
   }
}
