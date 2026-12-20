package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.SmallCaps;
import dev.tgv.aegiscore.util.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Rituals {
   private final AegisCore plugin;
   private final List<ActiveRitual> active = new ArrayList<>();
   private static final Map<String, Color> COLORS;

   public Rituals(AegisCore plugin) {
      this.plugin = plugin;
   }

   public void cleanup() {
      for(ActiveRitual r : new ArrayList<>(this.active)) {
         r.abortAndRefund();
      }

      this.active.clear();
   }

   public void start(final Player player) {
      if (!this.plugin.settings().bool("systems.rituals")) {
         player.sendMessage(Text.c("&cRituals are disabled on this server."));
      } else {
         ItemStack tool = player.getInventory().getItemInMainHand();
         if (tool != null && !tool.getType().isAir()) {
            final ItemStack ritualItem = tool.clone();
            player.getInventory().setItemInMainHand((ItemStack)null);
            int bx = player.getLocation().getBlockX();
            int by = player.getLocation().getBlockY();
            int bz = player.getLocation().getBlockZ();
            final String name = SmallCaps.of(ritualItem.getType().name().replace('_', ' '));
            final Location loc = player.getLocation().clone().add((double)0.0F, (double)1.0F, (double)0.0F);
            loc.setPitch(0.0F);
            player.getWorld().playSound(loc, Sound.ENTITY_WITHER_SPAWN, 1.0F, 1.0F);
            this.plugin.getServer().broadcast(Text.c("&6&l" + player.getName() + " &5has started a ritual at &6&l(" + bx + ", " + by + ", " + bz + ") &5in"));
            Server var10000 = this.plugin.getServer();
            String var10001 = player.getWorld().getName();
            var10000.broadcast(Text.c("&a" + var10001 + " &5for &6" + name));
            Location eyes = player.getEyeLocation();
            final TextDisplay nameDisplay = (TextDisplay)player.getWorld().spawn(eyes, TextDisplay.class, (td) -> {
               td.text(Text.c("&d" + name));
               td.setBillboard(Billboard.CENTER);
            });
            final TextDisplay timeDisplay = (TextDisplay)player.getWorld().spawn(eyes.clone().subtract((double)0.0F, 0.3, (double)0.0F), TextDisplay.class, (td) -> td.setBillboard(Billboard.CENTER));
            final ItemDisplay itemDisplay = (ItemDisplay)player.getWorld().spawn(loc, ItemDisplay.class, (id) -> {
               id.setItemStack(ritualItem);
               id.setGlowing(true);
               id.setTransformation(new Transformation(new Vector3f(), new AxisAngle4f(), new Vector3f(0.5F, 0.5F, 0.5F), new AxisAngle4f()));
            });
            final Color color = (Color)COLORS.getOrDefault(this.plugin.settings().getString("ritual.color"), Color.BLUE);
            final double radius = (double)Math.max(1, this.plugin.settings().getInt("ritual.radius")) / (double)2.0F;
            final int totalSeconds = Math.max(1, this.plugin.settings().getInt("ritual.duration")) * 60;
            final ActiveRitual[] handle = new ActiveRitual[1];
            BukkitRunnable task = new BukkitRunnable() {
               int ticks = totalSeconds * 20;
               float spin = 0.0F;

               public void run() {
                  if (this.ticks > 0 && player.isOnline()) {
                     int secondsLeft = this.ticks / 20;
                     int minutes = secondsLeft / 60;
                     int secs = secondsLeft % 60;
                     String time = minutes + ":" + (secs < 10 ? "0" + secs : String.valueOf(secs));
                     timeDisplay.text(Text.c("&e" + time));
                     Rituals.this.plugin.bossBars().update(player, "ritual", "&dRitual: " + name, (double)secondsLeft, (double)totalSeconds, BarColor.PINK);
                     Rituals.this.drawSphere(loc, radius, color);
                     this.spin += 0.18F;
                     itemDisplay.setInterpolationDuration(3);
                     itemDisplay.setInterpolationDelay(0);
                     itemDisplay.setTransformation(new Transformation(new Vector3f(), (new Quaternionf()).rotateY(this.spin), new Vector3f(0.5F, 0.5F, 0.5F), new Quaternionf()));
                     this.ticks -= 2;
                  } else {
                     this.finish();
                     this.cancel();
                  }
               }

               private void finish() {
                  if (handle[0] != null) {
                     Rituals.this.active.remove(handle[0]);
                  }

                  if (loc.getWorld() != null) {
                     loc.getWorld().strikeLightningEffect(loc);
                  }

                  Rituals.this.plugin.getServer().broadcast(Text.c("&dThe Ritual for &6" + name + " &dhas ended!"));
                  Rituals.this.plugin.bossBars().delete(player, "ritual");
                  nameDisplay.remove();
                  timeDisplay.remove();
                  itemDisplay.remove();
                  if (Rituals.this.plugin.isEnabled()) {
                     Rituals.this.plugin.getServer().getScheduler().runTaskLater(Rituals.this.plugin, () -> {
                        if (loc.getWorld() != null) {
                           loc.getWorld().dropItem(loc, ritualItem);
                        }

                     }, 20L);
                  } else if (loc.getWorld() != null) {
                     loc.getWorld().dropItem(loc, ritualItem);
                  }
               }
            };
            handle[0] = new ActiveRitual(task, player, loc, ritualItem, nameDisplay, timeDisplay, itemDisplay);
            this.active.add(handle[0]);
            task.runTaskTimer(this.plugin, 0L, 2L);
         } else {
            player.sendMessage(Text.c("&cYou're not holding any item!"));
         }
      }
   }

   private final class ActiveRitual {
      private final BukkitRunnable task;
      private final Player player;
      private final Location loc;
      private final ItemStack item;
      private final TextDisplay nameDisplay;
      private final TextDisplay timeDisplay;
      private final ItemDisplay itemDisplay;

      private ActiveRitual(BukkitRunnable task, Player player, Location loc, ItemStack item, TextDisplay nameDisplay, TextDisplay timeDisplay, ItemDisplay itemDisplay) {
         this.task = task;
         this.player = player;
         this.loc = loc;
         this.item = item;
         this.nameDisplay = nameDisplay;
         this.timeDisplay = timeDisplay;
         this.itemDisplay = itemDisplay;
      }

      private void abortAndRefund() {
         try {
            this.task.cancel();
         } catch (IllegalStateException var2) {
         }

         Rituals.this.plugin.bossBars().delete(this.player, "ritual");
         if (this.nameDisplay.isValid()) {
            this.nameDisplay.remove();
         }

         if (this.timeDisplay.isValid()) {
            this.timeDisplay.remove();
         }

         if (this.itemDisplay.isValid()) {
            this.itemDisplay.remove();
         }

         if (this.loc.getWorld() != null) {
            this.loc.getWorld().dropItem(this.loc, this.item);
         }
      }
   }

   private void drawSphere(Location center, double radius, Color color) {
      Particle.DustOptions dust = new Particle.DustOptions(color, 2.0F);
      int rings = 8;
      int perRing = 16;

      for(int i = 1; i < rings; ++i) {
         double phi = Math.PI * (double)i / (double)rings;
         double y = Math.cos(phi) * radius;
         double ringRadius = Math.sin(phi) * radius;

         for(int j = 0; j < perRing; ++j) {
            double theta = (Math.PI * 2D) * (double)j / (double)perRing;
            Vector offset = new Vector(Math.cos(theta) * ringRadius, y, Math.sin(theta) * ringRadius);
            Location point = center.clone().add(offset);
            center.getWorld().spawnParticle(Particle.DUST, point, 1, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, dust);
            center.getWorld().spawnParticle(Particle.ENCHANT, point, 1, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F);
         }
      }

   }

   static {
      COLORS = Map.ofEntries(Map.entry("&9Blue", Color.BLUE), Map.entry("&eYellow", Color.YELLOW), Map.entry("&bAqua", Color.AQUA), Map.entry("&dFuchsia", Color.FUCHSIA), Map.entry("&aLime", Color.LIME), Map.entry("&6Orange", Color.ORANGE), Map.entry("&5Purple", Color.PURPLE), Map.entry("&fWhite", Color.WHITE), Map.entry("&0Black", Color.BLACK), Map.entry("&7Gray", Color.GRAY), Map.entry("&cRed", Color.RED), Map.entry("&2Green", Color.GREEN));
   }
}
