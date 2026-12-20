package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class Utilities implements Listener {
   private final SMPUtils plugin;
   private final Set<UUID> god = new HashSet();
   private final Set<UUID> frozen = new HashSet();
   private final Map<UUID, Long> repairCooldowns = new HashMap();
   private final Map<UUID, Location> lastDeath = new HashMap();

   public Utilities(SMPUtils plugin) {
      this.plugin = plugin;
   }

   public boolean toggleGod(Player player) {
      UUID id = player.getUniqueId();
      if (this.god.remove(id)) {
         return false;
      } else {
         this.god.add(id);
         return true;
      }
   }

   public boolean isGod(Player player) {
      return this.god.contains(player.getUniqueId());
   }

   @EventHandler
   public void onDamage(EntityDamageEvent event) {
      Entity var3 = event.getEntity();
      if (var3 instanceof Player p) {
         if (this.god.contains(p.getUniqueId())) {
            event.setCancelled(true);
         }
      }

   }

   public boolean toggleFreeze(Player target) {
      UUID id = target.getUniqueId();
      if (this.frozen.remove(id)) {
         target.sendMessage(Text.c("&aYou are no longer frozen."));
         return false;
      } else {
         this.frozen.add(id);
         target.sendMessage(Text.c("&cYou have been frozen by an admin."));
         return true;
      }
   }

   public boolean isFrozen(UUID uuid) {
      return this.frozen.contains(uuid);
   }

   @EventHandler
   public void onMove(PlayerMoveEvent event) {
      if (this.frozen.contains(event.getPlayer().getUniqueId())) {
         if (event.getTo() != null) {
            if (event.getFrom().getX() != event.getTo().getX() || event.getFrom().getY() != event.getTo().getY() || event.getFrom().getZ() != event.getTo().getZ()) {
               event.setTo(event.getFrom());
            }
         }
      }
   }

   public boolean toggleFly(Player player) {
      boolean now = !player.getAllowFlight();
      player.setAllowFlight(now);
      player.setFlying(now && !player.isOnGround());
      if (now) {
         float speed = (float)this.plugin.getConfig().getDouble("utilities.fly-speed", 0.1);
         player.setFlySpeed(Math.max(0.05F, Math.min(1.0F, speed)));
      } else {
         player.setFlySpeed(0.1F);
      }

      return now;
   }

   public void feed(Player target) {
      target.setFoodLevel(20);
      target.setSaturation(20.0F);
   }

   public long repairRemaining(Player player) {
      long cd = (long)this.plugin.getConfig().getInt("utilities.repair-cooldown-seconds", 300) * 1000L;
      long last = (Long)this.repairCooldowns.getOrDefault(player.getUniqueId(), 0L);
      long diff = last + cd - System.currentTimeMillis();
      return diff <= 0L ? 0L : (diff + 999L) / 1000L;
   }

   public boolean repair(Player player) {
      if (this.repairRemaining(player) > 0L && !player.hasPermission("smputils.admin")) {
         long var10001 = this.repairRemaining(player);
         player.sendMessage(Text.c("&cWait &6" + var10001 + "s &cbefore repairing again."));
         return false;
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (item != null && !item.getType().isAir()) {
            ItemMeta var4 = item.getItemMeta();
            if (var4 instanceof Damageable) {
               Damageable dmg = (Damageable)var4;
               if (dmg.getDamage() != 0) {
                  dmg.setDamage(0);
                  item.setItemMeta(dmg);
                  this.repairCooldowns.put(player.getUniqueId(), System.currentTimeMillis());
                  player.sendMessage(Text.c("&aRepaired."));
                  return true;
               }
            }

            player.sendMessage(Text.c("&cThat item can't be repaired or isn't damaged."));
            return false;
         } else {
            player.sendMessage(Text.c("&cHold the item you want to repair."));
            return false;
         }
      }
   }

   public Inventory openTrash(Player player) {
      Inventory trash = Bukkit.createInventory(player, 36, Component.text("Trash — items here are deleted"));
      player.openInventory(trash);
      return trash;
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      if (this.plugin.getConfig().getBoolean("utilities.motd-enabled", true)) {
         for(String line : this.plugin.getConfig().getStringList("utilities.motd")) {
            event.getPlayer().sendMessage(Text.c(line.replace("%player%", event.getPlayer().getName())));
         }

      }
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent event) {
      Player p = event.getEntity();
      this.lastDeath.put(p.getUniqueId(), p.getLocation().clone());
   }

   @EventHandler
   public void onRespawn(PlayerRespawnEvent event) {
      if (this.plugin.getConfig().getBoolean("utilities.death-coords", true)) {
         Location loc = (Location)this.lastDeath.get(event.getPlayer().getUniqueId());
         if (loc != null) {
            Player var10000 = event.getPlayer();
            int var10001 = loc.getBlockX();
            var10000.sendMessage(Text.c("&7You died at &6" + var10001 + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + " &7(" + loc.getWorld().getName() + ")"));
         }
      }
   }

   public void setNick(Player player, String rawNick) {
      int max = this.plugin.getConfig().getInt("utilities.nick-max-length", 16);
      String stripped = ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', rawNick));
      if (stripped.length() > max) {
         player.sendMessage(Text.c("&cNickname too long (max " + max + " chars)."));
      } else {
         Component display = Text.c(rawNick);
         player.displayName(display);
         player.playerListName(display);
         player.sendMessage(Text.c("&aNick set."));
      }
   }

   public void clearNick(Player player) {
      player.displayName(Component.text(player.getName()));
      player.playerListName(Component.text(player.getName()));
      player.sendMessage(Text.c("&aNick cleared."));
   }
}
