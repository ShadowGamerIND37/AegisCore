package dev.tgv.aegiscore.listeners;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.EnumSet;
import java.util.Set;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

public final class EnvironmentListener implements Listener {
   private static final Set<Material> NETHERITE_GEAR;
   private final AegisCore plugin;

   public EnvironmentListener(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onRespawn(PlayerRespawnEvent event) {
      if (this.plugin.settings().bool("options.spec-death")) {
         event.getPlayer().setGameMode(GameMode.SPECTATOR);
      }

   }

   @EventHandler
   public void onSpawn(CreatureSpawnEvent event) {
      if (event.getEntityType() == EntityType.HAPPY_GHAST) {
         this.setFlyingSpeed(event.getEntity(), 0.05);
      }
   }

   @EventHandler
   public void onMount(EntityMountEvent event) {
      if (event.getMount().getType() == EntityType.HAPPY_GHAST) {
         if (event.getEntity() instanceof Player) {
            Entity var3 = event.getMount();
            if (var3 instanceof LivingEntity) {
               LivingEntity ghast = (LivingEntity)var3;
               if (this.plugin.settings().bool("options.faster-happy-ghast")) {
                  this.setFlyingSpeed(ghast, 0.1);
               }
            }

         }
      }
   }

   @EventHandler
   public void onDismount(EntityDismountEvent event) {
      if (event.getDismounted().getType() == EntityType.HAPPY_GHAST) {
         Entity var3 = event.getDismounted();
         if (var3 instanceof LivingEntity) {
            LivingEntity ghast = (LivingEntity)var3;
            this.setFlyingSpeed(ghast, 0.05);
         }

      }
   }

   private void setFlyingSpeed(LivingEntity entity, double value) {
      AttributeInstance attr = entity.getAttribute(Attribute.FLYING_SPEED);
      if (attr != null) {
         attr.setBaseValue(value);
      }

   }

   private boolean blockedDestination(World world) {
      if (world == null) {
         return false;
      } else if (world.getEnvironment() == Environment.NETHER) {
         return !this.plugin.settings().bool("options.allow-nether");
      } else if (world.getEnvironment() == Environment.THE_END) {
         return !this.plugin.settings().bool("options.allow-end");
      } else {
         return false;
      }
   }

   @EventHandler
   public void onTeleport(PlayerTeleportEvent event) {
      if (event.getTo() != null) {
         World to = event.getTo().getWorld();
         if (this.blockedDestination(to)) {
            event.setCancelled(true);
            String dim = to.getEnvironment() == Environment.NETHER ? "Nether" : "End";
            event.getPlayer().sendMessage(Text.c("&cThe " + dim + " is currently disabled on this server."));
         }

      }
   }

   @EventHandler
   public void onPortal(PlayerPortalEvent event) {
      if (event.getTo() != null) {
         if (this.blockedDestination(event.getTo().getWorld())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Text.c("&cThat dimension is currently disabled on this server."));
         }

      }
   }

   @EventHandler
   public void onAnvil(PrepareAnvilEvent event) {
      if (this.plugin.settings().bool("options.neth-ban") && this.plugin.settings().bool("netherite-ban.block-anvil")) {
         ItemStack result = event.getResult();
         if (result != null && NETHERITE_GEAR.contains(result.getType())) {
            event.setResult((ItemStack)null);
         }
      }

   }

   @EventHandler
   public void onSmithing(PrepareSmithingEvent event) {
      if (this.plugin.settings().bool("options.neth-ban") && this.plugin.settings().bool("netherite-ban.block-smithing")) {
         ItemStack result = event.getResult();
         if (result != null && NETHERITE_GEAR.contains(result.getType())) {
            event.setResult((ItemStack)null);
         }
      }

   }

   static {
      NETHERITE_GEAR = EnumSet.of(Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.NETHERITE_SWORD, Material.NETHERITE_AXE, Material.NETHERITE_PICKAXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_HOE);
   }
}
