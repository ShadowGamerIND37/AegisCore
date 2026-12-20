package eu.fakemoon.smputils.gui;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Items;
import eu.fakemoon.smputils.util.Text;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;

public final class SearchListener implements Listener {
   private final SMPUtils plugin;

   public SearchListener(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onChat(AsyncChatEvent event) {
      Player player = event.getPlayer();
      if (this.plugin.search().isAwaiting(player.getUniqueId())) {
         this.plugin.search().finish(player.getUniqueId());
         event.setCancelled(true);
         String query = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
         this.plugin.getServer().getScheduler().runTask(this.plugin, () -> this.openResults(player, query));
      }
   }

   private void openResults(Player player, String query) {
      String q = query.toLowerCase(Locale.ROOT);
      List<String> matches = this.collectMatchingKeys(q);
      int rows = Math.max(2, Math.min(6, matches.size() / 9 + 2));
      Inventory gui = Gui.chest(new GuiHolder(GuiHolder.Menu.VIEW_ONLY, "search:" + q), rows, "         &8sᴇᴀʀᴄʜ: &6" + query);
      int slot = 0;

      for(String key : matches) {
         if (slot >= rows * 9 - 1) {
            break;
         }

         Object value = this.plugin.getConfig().get(key);
         gui.setItem(slot++, Items.of(Material.PAPER).name("&6" + key).lore("&7value: &f" + String.valueOf(value), "", "&8ᴜsᴇ &6/sᴍᴘᴜᴛɪʟs sᴇᴛ " + key + " <value> &8ᴛᴏ ᴇᴅɪᴛ").build());
      }

      gui.setItem(rows * 9 - 1, Items.of(Material.BARRIER).name("&6ᴄʟᴏsᴇ").build());
      player.openInventory(gui);
      int var11 = matches.size();
      player.sendMessage(Text.c("&aFound &6" + var11 + " &amatches for &6" + query));
   }

   private List<String> collectMatchingKeys(String q) {
      List<String> out = new ArrayList();
      this.walk("", this.plugin.getConfig(), q, out);
      return out;
   }

   private void walk(String prefix, ConfigurationSection sec, String q, List<String> out) {
      for(String key : sec.getKeys(false)) {
         String full = prefix.isEmpty() ? key : prefix + "." + key;
         Object v = sec.get(key);
         if (v instanceof ConfigurationSection sub) {
            this.walk(full, sub, q, out);
         } else if (full.toLowerCase(Locale.ROOT).contains(q)) {
            out.add(full);
         }
      }

   }
}
