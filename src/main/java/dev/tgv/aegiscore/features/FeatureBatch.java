package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.config.Settings;
import dev.tgv.aegiscore.util.Text;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

public final class FeatureBatch implements Listener {
   private final AegisCore plugin;
   private final Map<UUID, Queue<Long>> chatTimestamps = new ConcurrentHashMap<>();
   private final Set<UUID> pvpOff = ConcurrentHashMap.newKeySet();
   private final Set<UUID> muted = ConcurrentHashMap.newKeySet();
   private final Map<UUID, Long> deathBans = new ConcurrentHashMap<>();
   private final Map<UUID, Long> lastMove = new ConcurrentHashMap<>();
   private Location recentPlayerDeathLoc;
   private long recentPlayerDeathTick = -1L;

   public FeatureBatch(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onAfkDamage(EntityDamageEvent event) {
      if (this.plugin.settings().bool("afk-protection.enabled")) {
         Entity var3 = event.getEntity();
         if (var3 instanceof Player) {
            Player p = (Player)var3;
            if (p.hasMetadata("aegiscore_afk")) {
               event.setCancelled(true);
            }

         }
      }
   }

   @EventHandler
   public void onDeathBan(PlayerDeathEvent event) {
      if (this.plugin.settings().bool("immortal-death-drops.enabled") && this.plugin.settings().bool("immortal-death-drops.only-player-deaths")) {
         this.recentPlayerDeathLoc = event.getEntity().getLocation().clone();
         this.recentPlayerDeathTick = Bukkit.getCurrentTick();
      }

      if (this.plugin.settings().bool("death-ban.enabled")) {
         Player p = event.getEntity();
         int minutes = Math.max(1, this.plugin.settings().getInt("death-ban.duration-minutes"));
         long ms = (long)minutes * 60000L;
         this.deathBans.put(p.getUniqueId(), System.currentTimeMillis() + ms);
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (p.isOnline()) {
               p.kick(Text.c("&cYou died. &7Try again in &6" + minutes + " minutes&7."));
            }

         }, 20L);
      }
   }

   @EventHandler
   public void onJoinInitAfk(PlayerJoinEvent event) {
      this.lastMove.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onLoginCheckDeathBan(PlayerLoginEvent event) {
      Long until = this.deathBans.get(event.getPlayer().getUniqueId());
      if (until != null) {
         long left = until - System.currentTimeMillis();
         if (left > 0L) {
            long mins = (left + 59999L) / 60000L;
            event.disallow(PlayerLoginEvent.Result.KICK_BANNED, Text.c("&cDeath ban: &6" + mins + "m &cleft."));
         } else {
            this.deathBans.remove(event.getPlayer().getUniqueId());
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onVoid(EntityDamageEvent event) {
      if (this.plugin.settings().bool("void-protection.enabled")) {
         if (event.getCause() == DamageCause.VOID) {
            Entity var3 = event.getEntity();
            if (var3 instanceof Player p) {
               event.setCancelled(true);
               int targetY = this.plugin.settings().getInt("void-protection.teleport-up-to-y");
               Location loc = p.getLocation().clone();
               World world = loc.getWorld();
               if (world == null) {
                  return;
               }

               int clampedY = Math.max(world.getMinHeight() + 1, Math.min(world.getMaxHeight() - 2, targetY));
               if (world.getEnvironment() == Environment.NETHER) {
                  clampedY = Math.min(clampedY, 120);
                  loc.setY((double)clampedY);
               } else {
                  int highest = world.getHighestBlockYAt(loc.getBlockX(), loc.getBlockZ());
                  loc.setY((double)(highest > world.getMinHeight() ? Math.max(clampedY, highest + 1) : clampedY));
               }

               p.setFallDistance(0.0F);
               p.teleport(loc);
               p.sendMessage(Text.c("&7Void protection pulled you back up."));
            }
         }
      }
   }

   @EventHandler
   public void onTotem(EntityResurrectEvent event) {
      if (this.plugin.settings().bool("totem-effects.enabled")) {
         LivingEntity living = event.getEntity();
         if (!event.isCancelled()) {
            List<PotionEffect> active = new ArrayList<>(living.getActivePotionEffects());
            if (!active.isEmpty()) {
               Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                  if (living.isValid()) {
                     for(PotionEffect e : active) {
                        living.addPotionEffect(e);
                     }

                  }
               }, 2L);
            }
         }
      }
   }

   @EventHandler
   public void onAnvil(PrepareAnvilEvent event) {
      if (this.plugin.settings().bool("anvil-fix.too-expensive")) {
         if (event.getResult() != null) {
            AnvilView view = event.getView();
            view.setMaximumRepairCost(Integer.MAX_VALUE);
            if (view.getRepairCost() > 39) {
               view.setRepairCost(39);
            }

         }
      }
   }

   @EventHandler
   public void onFallingSpawn(EntitySpawnEvent event) {
      if (this.plugin.settings().bool("no-falling-blocks.enabled")) {
         Entity var3 = event.getEntity();
         if (var3 instanceof FallingBlock fb) {
            Location loc = fb.getLocation().clone();
            Material mat = fb.getBlockData().getMaterial();
            event.setCancelled(true);
            if (!mat.isAir()) {
               Bukkit.getScheduler().runTask(this.plugin, () -> {
                  if (loc.getBlock().getType().isAir()) {
                     loc.getBlock().setType(mat);
                  }

               });
            }
         }

      }
   }

   @EventHandler
   public void onFallingLand(EntityChangeBlockEvent event) {
      if (this.plugin.settings().bool("no-falling-blocks.enabled")) {
         if (event.getEntity() instanceof FallingBlock) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler
   public void onItemSpawn(ItemSpawnEvent event) {
      if (this.plugin.settings().bool("immortal-death-drops.enabled")) {
         if (this.plugin.settings().bool("immortal-death-drops.only-player-deaths")) {
            if (this.recentPlayerDeathLoc == null || this.recentPlayerDeathTick != (long)Bukkit.getCurrentTick()) {
               return;
            }

            Location itemLoc = event.getLocation();
            if (itemLoc.getWorld() == null || !itemLoc.getWorld().equals(this.recentPlayerDeathLoc.getWorld()) || itemLoc.distanceSquared(this.recentPlayerDeathLoc) > 9.0) {
               return;
            }
         }

         Item item = event.getEntity();

         try {
            item.setUnlimitedLifetime(true);
         } catch (NoSuchMethodError var4) {
            item.setTicksLived(1);
         }

      }
   }

   @EventHandler
   public void onLeaves(LeavesDecayEvent event) {
      if (this.plugin.settings().bool("apple-drops.enabled")) {
         Material mat = event.getBlock().getType();
         if (mat == Material.OAK_LEAVES || mat == Material.DARK_OAK_LEAVES) {
            double chance = this.plugin.getConfig().getDouble("apple-drops.chance");
            if (ThreadLocalRandom.current().nextDouble() < chance) {
               event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), new ItemStack(Material.APPLE));
            }

         }
      }
   }

   @EventHandler
   public void onRavagerDeath(EntityDeathEvent event) {
      if (this.plugin.settings().bool("heavy-core-drop.enabled")) {
         if (event.getEntity().getType() == EntityType.RAVAGER) {
            if (ThreadLocalRandom.current().nextDouble() < this.plugin.getConfig().getDouble("heavy-core-drop.chance")) {
               event.getDrops().add(new ItemStack(Material.HEAVY_CORE));
            }

         }
      }
   }

   @EventHandler
   public void onArmorStandSpawn(EntitySpawnEvent event) {
      if (this.plugin.settings().bool("armor-stand-arms.enabled")) {
         Entity var3 = event.getEntity();
         if (var3 instanceof ArmorStand) {
            ArmorStand stand = (ArmorStand)var3;
            stand.setArms(true);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onVaultClick(PlayerInteractEvent event) {
      if (this.plugin.settings().bool("disable-vaults.enabled")) {
         if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (event.getClickedBlock() != null) {
               if (event.getClickedBlock().getType() == Material.VAULT) {
                  event.setCancelled(true);
                  event.getPlayer().sendMessage(Text.c("&cVaults are disabled on this server."));
               }

            }
         }
      }
   }

   public void mergeXpOrbs() {
      if (this.plugin.settings().bool("xp-clumps.enabled")) {
         double radius = this.plugin.getConfig().getDouble("xp-clumps.radius");
         double rSq = radius * radius;

         for(World w : Bukkit.getWorlds()) {
            Collection<ExperienceOrb> orbs = w.getEntitiesByClass(ExperienceOrb.class);
            Set<ExperienceOrb> merged = new HashSet();

            for(ExperienceOrb a : orbs) {
               if (!a.isDead() && !merged.contains(a)) {
                  int combined = a.getExperience();
                  Location loc = a.getLocation();

                  for(ExperienceOrb b : orbs) {
                     if (a != b && !b.isDead() && !merged.contains(b) && b.getLocation().distanceSquared(loc) <= rSq) {
                        combined += b.getExperience();
                        merged.add(b);
                        b.remove();
                     }
                  }

                  if (combined != a.getExperience()) {
                     a.setExperience(combined);
                  }
               }
            }
         }

      }
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent event) {
      if (this.plugin.settings().bool("invis-qol.hide-name-when-dying") && event.getEntity().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
         event.deathMessage((Component)null);
      }

      Player killer = event.getEntity().getKiller();
      if (killer != null && this.plugin.settings().bool("invis-qol.hide-name-when-killing") && killer.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
         event.deathMessage((Component)null);
      }

   }

   public boolean togglePvp(Player p) {
      if (this.pvpOff.remove(p.getUniqueId())) {
         return true;
      } else {
         this.pvpOff.add(p.getUniqueId());
         return false;
      }
   }

   @EventHandler(
      ignoreCancelled = true,
      priority = EventPriority.HIGH
   )
   public void onPvp(EntityDamageByEntityEvent event) {
      if (this.plugin.settings().bool("pvp-toggle.enabled")) {
         Entity var6 = event.getDamager();
         Player var10000;
         if (var6 instanceof Player) {
            Player p = (Player)var6;
            var10000 = p;
         } else {
            label34: {
               var6 = event.getDamager();
               if (var6 instanceof Projectile) {
                  Projectile proj = (Projectile)var6;
                  ProjectileSource var10 = proj.getShooter();
                  if (var10 instanceof Player) {
                     Player ps = (Player)var10;
                     var10000 = ps;
                     break label34;
                  }
               }

               var10000 = null;
            }
         }

         Player attacker = var10000;
         if (attacker != null) {
            Entity var8 = event.getEntity();
            if (var8 instanceof Player victim) {
               if (!attacker.equals(victim) && (this.pvpOff.contains(attacker.getUniqueId()) || this.pvpOff.contains(victim.getUniqueId()))) {
                  event.setCancelled(true);
                  attacker.sendMessage(Text.c("&cOne of you has PvP disabled."));
               }

            }
         }
      }
   }

   @EventHandler
   public void onKillSound(PlayerDeathEvent event) {
      if (this.plugin.settings().bool("kill-sound.enabled")) {
         Player killer = event.getEntity().getKiller();
         if (killer != null) {
            String sound = this.plugin.settings().getString("kill-sound.sound");
            float pitch = (float)this.plugin.getConfig().getDouble("kill-sound.pitch", (double)1.0F);

            try {
               killer.playSound(killer.getLocation(), sound.toLowerCase(Locale.ROOT), 1.0F, pitch);
            } catch (Exception var6) {
            }

         }
      }
   }

   @EventHandler
   public void onChat(AsyncChatEvent event) {
      if (this.muted.contains(event.getPlayer().getUniqueId()) && this.plugin.settings().bool("mute.enabled")) {
         event.setCancelled(true);
         event.getPlayer().sendMessage(Text.c("&cYou are muted."));
      } else if (this.plugin.settings().bool("spam-limit.enabled")) {
         int max = this.plugin.settings().getInt("spam-limit.max-per-window");
         int window = this.plugin.settings().getInt("spam-limit.window-seconds") * 1000;
         UUID id = event.getPlayer().getUniqueId();
         Queue<Long> q = (Queue)this.chatTimestamps.computeIfAbsent(id, (u) -> new ConcurrentLinkedQueue());
         long now = System.currentTimeMillis();

         while(!q.isEmpty() && (Long)q.peek() < now - (long)window) {
            q.poll();
         }

         if (q.size() >= max) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.c("&cSlow down — spam limit reached."));
         } else {
            q.offer(now);
         }
      }
   }

   public Set<UUID> mutedSet() {
      return this.muted;
   }

   @EventHandler
   public void onExplosion(EntityExplodeEvent event) {
      if (this.plugin.settings().bool("ban-rules.explosives")) {
         EntityType t = event.getEntityType();
         if (t == EntityType.TNT || t == EntityType.TNT_MINECART || t == EntityType.CREEPER || t == EntityType.END_CRYSTAL || t == EntityType.WIND_CHARGE) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBucket(PlayerBucketEmptyEvent event) {
      if (this.plugin.settings().bool("ban-rules.draining")) {
         if (event.getBlock().getWorld().getEnvironment() == Environment.NETHER) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.c("&cDraining is disabled in the Nether."));
         }

      }
   }

   @EventHandler
   public void onFluid(BlockFromToEvent event) {
      if (this.plugin.settings().bool("ban-rules.draining")) {
         if (event.getBlock().getWorld().getEnvironment() == Environment.NETHER) {
            Material t = event.getBlock().getType();
            if (t == Material.WATER || t == Material.LAVA) {
               event.setCancelled(true);
            }

         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onTippedArrows(EntityPickupItemEvent event) {
      if (this.plugin.settings().bool("ban-rules.tipped-arrows")) {
         if (event.getItem().getItemStack().getType() == Material.TIPPED_ARROW) {
            event.setCancelled(true);
            event.getItem().remove();
         }

      }
   }

   @EventHandler
   public void onSpawnerMine(BlockBreakEvent event) {
      if (this.plugin.settings().bool("ban-rules.mob-spawner-mining")) {
         if (event.getBlock().getType() == Material.SPAWNER && !event.getPlayer().hasPermission("aegiscore.admin")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.c("&cBreaking spawners is forbidden."));
         }

      }
   }

   @EventHandler
   public void onCraftEnchant(CraftItemEvent event) {
      if (this.plugin.settings().bool("enchant-ban.enabled")) {
         ItemStack result = event.getRecipe().getResult();
         if (result != null && !result.getEnchantments().isEmpty()) {
            List<String> banned = this.plugin.getConfig().getStringList("enchant-ban.banned");

            for(Enchantment ench : result.getEnchantments().keySet()) {
               if (banned.contains(ench.getKey().getKey().toUpperCase(Locale.ROOT))) {
                  event.setCancelled(true);
                  return;
               }
            }

         }
      }
   }

   private boolean itemBanned(Material m) {
      if (!this.plugin.settings().bool("item-ban.enabled")) {
         return false;
      } else {
         for(String s : this.plugin.getConfig().getStringList("item-ban.banned")) {
            if (s.equalsIgnoreCase(m.name())) {
               return true;
            }
         }

         return false;
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBannedPickup(EntityPickupItemEvent event) {
      if (this.itemBanned(event.getItem().getItemStack().getType())) {
         event.setCancelled(true);
         event.getItem().remove();
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBannedUse(PlayerInteractEvent event) {
      if (event.getItem() != null) {
         if (this.itemBanned(event.getItem().getType())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.c("&cThat item is banned on this server."));
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onMobSpawn(CreatureSpawnEvent event) {
      if (this.plugin.settings().bool("mob-disabler.enabled")) {
         List<String> disabled = this.plugin.getConfig().getStringList("mob-disabler.disabled");
         if (disabled.contains(event.getEntityType().name().toUpperCase(Locale.ROOT))) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler
   public void onMove(PlayerMoveEvent event) {
      if (event.getTo() != null && (event.getFrom().getBlockX() != event.getTo().getBlockX() || event.getFrom().getBlockZ() != event.getTo().getBlockZ())) {
         this.lastMove.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
         if (event.getPlayer().hasMetadata("aegiscore_afk")) {
            event.getPlayer().removeMetadata("aegiscore_afk", this.plugin);
            Bukkit.getServer().broadcast(Text.c("&7" + event.getPlayer().getName() + " is no longer AFK."));
         }

      }
   }

   public void autoAfkTick() {
      int mins = this.plugin.settings().getInt("afk-protection.auto-afk-minutes");
      if (mins > 0) {
         long cutoff = System.currentTimeMillis() - (long)mins * 60000L;

         for(Player p : Bukkit.getOnlinePlayers()) {
            Long last = (Long)this.lastMove.get(p.getUniqueId());
            if (last != null && last < cutoff && !p.hasMetadata("aegiscore_afk")) {
               p.setMetadata("aegiscore_afk", new FixedMetadataValue(this.plugin, true));
               Bukkit.getServer().broadcast(Text.c("&7" + p.getName() + " is now AFK."));
            }
         }

      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      this.lastMove.remove(event.getPlayer().getUniqueId());
      this.chatTimestamps.remove(event.getPlayer().getUniqueId());
   }
}
