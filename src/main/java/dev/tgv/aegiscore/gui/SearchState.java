package dev.tgv.aegiscore.gui;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SearchState {
   private final Map<UUID, Long> awaiting = new ConcurrentHashMap<>();

   public void beginSearch(UUID player) {
      this.awaiting.put(player, System.currentTimeMillis());
   }

   public boolean isAwaiting(UUID player) {
      Long since = (Long)this.awaiting.get(player);
      if (since == null) {
         return false;
      } else if (System.currentTimeMillis() - since > 60000L) {
         this.awaiting.remove(player);
         return false;
      } else {
         return true;
      }
   }

   public void finish(UUID player) {
      this.awaiting.remove(player);
   }
}
