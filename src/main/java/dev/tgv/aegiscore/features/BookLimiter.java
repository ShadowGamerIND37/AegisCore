package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class BookLimiter implements Listener {
   private final AegisCore plugin;

   public BookLimiter(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onEditBook(PlayerEditBookEvent event) {
      if (this.plugin.settings().bool("book-limit.enabled")) {
         int maxPages = Math.max(0, this.plugin.settings().getInt("book-limit.max-book-pages"));
         int maxChars = Math.max(0, this.plugin.settings().getInt("book-limit.max-page-length"));
         BookMeta meta = event.getNewBookMeta();
         List<Component> pages = meta.pages();
         boolean modified = false;
         if (pages.size() > maxPages) {
            pages = new ArrayList(pages.subList(0, maxPages));
            modified = true;
         }

         List<Component> trimmed = new ArrayList(pages.size());

         for(Component page : pages) {
            String plain = PlainTextComponentSerializer.plainText().serialize(page);
            if (plain.length() > maxChars) {
               trimmed.add(Component.text(plain.substring(0, maxChars)));
               modified = true;
            } else {
               trimmed.add(page);
            }
         }

         if (modified) {
            meta.pages(trimmed);
            event.setNewBookMeta(meta);
            event.getPlayer().sendMessage(Text.c("&cBook trimmed to the server limit."));
         }

      }
   }

   public void sweep() {
      if (this.plugin.settings().bool("book-limit.enabled")) {
         int maxPages = Math.max(0, this.plugin.settings().getInt("book-limit.max-book-pages"));
         int maxChars = Math.max(0, this.plugin.settings().getInt("book-limit.max-page-length"));

         for(Player player : this.plugin.getServer().getOnlinePlayers()) {
            for(ItemStack item : player.getInventory().getContents()) {
               if (item != null && (item.getType() == Material.WRITTEN_BOOK || item.getType() == Material.WRITABLE_BOOK)) {
                  ItemMeta var10 = item.getItemMeta();
                  if (var10 instanceof BookMeta) {
                     BookMeta meta = (BookMeta)var10;
                     boolean bad = meta.pages().size() > maxPages;
                     if (!bad) {
                        for(Component page : meta.pages()) {
                           if (PlainTextComponentSerializer.plainText().serialize(page).length() > maxChars) {
                              bad = true;
                              break;
                           }
                        }
                     }

                     if (bad) {
                        player.getInventory().remove(item);
                        player.sendMessage(Text.c("&cA book exceeded the server limits and was removed."));
                     }
                  }
               }
            }
         }

      }
   }
}
