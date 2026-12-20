package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class ChatFilterListener implements Listener {
   private final AegisCore plugin;

   public ChatFilterListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onChat(AsyncChatEvent event) {
      if (this.plugin.settings().bool("chat-filter.enabled")) {
         List<String> words = this.plugin.getConfig().getStringList("chat-filter.words");
         if (!words.isEmpty()) {
            String replacement = this.plugin.settings().getString("chat-filter.replacement");
            if (replacement == null || replacement.isEmpty()) {
               replacement = "***";
            }

            String message = PlainTextComponentSerializer.plainText().serialize(event.message());
            String cleaned = message;

            for(String word : words) {
               if (word != null && !word.isEmpty()) {
                  cleaned = Pattern.compile(Pattern.quote(word), 2).matcher(cleaned).replaceAll(Matcher.quoteReplacement(replacement));
               }
            }

            if (!cleaned.equals(message)) {
               event.message(Component.text(cleaned));
            }

         }
      }
   }
}
