package me.sealz.smputils.listeners;

import me.sealz.smputils.SMPUtils;
import me.sealz.smputils.maces.MaceManager;
import me.sealz.smputils.rituals.RitualManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.inventory.ItemStack;

public class CrafterBlockListener implements Listener {
   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onCrafterCraft(CrafterCraftEvent event) {
      ItemStack result = event.getResult();
      if (result != null && !result.getType().isAir()) {
         Block block = event.getBlock();
         Material type = result.getType();
         boolean isRitualBypass = RitualManager.isRitualItem(type);
         boolean isMace = type == Material.MACE;
         boolean maceBanActive = SMPUtils.get().getConfig().getBoolean("mace-ban", false);
         boolean maceLimitActive = SMPUtils.get().getConfig().getBoolean("mace-limit", false);
         boolean shouldBlockMace = false;
         String maceReason = "";
         if (isMace) {
            if (maceBanActive) {
               shouldBlockMace = true;
               maceReason = "maces are banned";
            } else if (maceLimitActive && MaceManager.get().isAtLimit()) {
               shouldBlockMace = true;
               maceReason = "the mace limit has been reached";
            }
         }

         if (isRitualBypass || shouldBlockMace) {
            event.setCancelled(true);
            Location loc = block.getLocation();
            block.breakNaturally();
            String prefix = isRitualBypass ? "§c§l[EXPLOIT]" : "§c§l[MACE LIMIT]";
            String reason = isRitualBypass ? "a ritual item" : maceReason;
            String alertMsg = prefix + " §cA Crafter at §f" + loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ() + " §cwas destroyed for attempting to craft " + reason + "!";
            Bukkit.getOnlinePlayers().stream().filter((p) -> p.isOp() || p.hasPermission("smputils.settings")).forEach((p) -> p.sendMessage(alertMsg));
            if (isRitualBypass) {
               Bukkit.getLogger().info("[SMPUtils] DESTROYED crafter attempting to craft ritual item: " + String.valueOf(type));
            }
         }

      }
   }
}
