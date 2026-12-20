package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class Utilities implements Listener {
   private final AegisCore plugin;
   private final Set<UUID> god = new HashSet<>();
   private final Set<UUID> frozen = new HashSet<>();
   private final Map<UUID, Long> repairCooldowns = new HashMap<>();
   private final Map<UUID, Location> lastDeath = new HashMap<>();
   private final Map<UUID, ArmorStand> seats = new HashMap<>();

   public Utilities(AegisCore plugin) {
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
      if (this.repairRemaining(player) > 0L && !player.hasPermission("aegiscore.admin")) {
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
      TrashHolder holder = new TrashHolder();
      Inventory trash = Bukkit.createInventory(holder, 36, Component.text("Trash — items here are deleted"));
      holder.attach(trash);
      player.openInventory(trash);
      return trash;
   }

   public void sit(Player player) {
      ArmorStand existing = this.seats.remove(player.getUniqueId());
      if (existing != null) {
         existing.eject();
         existing.remove();
         player.sendMessage(Text.c("&7You stood up."));
         return;
      }

      Location below = player.getLocation().clone().subtract(0.0, 0.3, 0.0);
      ArmorStand seat = player.getWorld().spawn(below, ArmorStand.class, (s) -> {
         s.setInvisible(true);
         s.setMarker(true);
         s.setGravity(false);
         s.setInvulnerable(true);
         s.customName(Text.c("&8sit"));
         s.setCustomNameVisible(false);
      });
      this.seats.put(player.getUniqueId(), seat);
      seat.addPassenger(player);
      player.sendMessage(Text.c("&7Sat down. Jump or /sit again to stand."));
   }

   @EventHandler
   public void onDismount(EntityDismountEvent event) {
      if (event.getEntity() instanceof Player p) {
         ArmorStand seat = this.seats.get(p.getUniqueId());
         if (seat != null && seat.equals(event.getDismounted())) {
            this.seats.remove(p.getUniqueId());
            seat.remove();
         }
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      ArmorStand seat = this.seats.remove(event.getPlayer().getUniqueId());
      if (seat != null) {
         seat.remove();
      }
   }

   public void cleanupSeats() {
      for(ArmorStand seat : this.seats.values()) {
         if (seat != null && seat.isValid()) {
            seat.eject();
            seat.remove();
         }
      }

      this.seats.clear();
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
      Component display = Text.c(rawNick);
      String stripped = PlainTextComponentSerializer.plainText().serialize(display);
      if (stripped.length() > max) {
         player.sendMessage(Text.c("&cNickname too long (max " + max + " chars)."));
      } else {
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

   public static final class TrashHolder implements InventoryHolder {
      private Inventory inventory;

      void attach(Inventory inventory) {
         this.inventory = inventory;
      }

      public Inventory getInventory() {
         return this.inventory;
      }
   }
}
