package dev.tgv.aegiscore.listeners;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class PotionListener implements Listener {
   private final AegisCore plugin;
   private final Map<PotionEffectType, String> keys = new HashMap();

   public PotionListener(AegisCore plugin) {
      this.plugin = plugin;
      this.keys.put(PotionEffectType.STRENGTH, "strength");
      this.keys.put(PotionEffectType.SPEED, "swiftness");
      this.keys.put(PotionEffectType.REGENERATION, "regeneration");
      this.keys.put(PotionEffectType.LUCK, "luck");
      this.keys.put(PotionEffectType.FIRE_RESISTANCE, "fireresistance");
      this.keys.put(PotionEffectType.INSTANT_HEALTH, "healing");
      this.keys.put(PotionEffectType.INSTANT_DAMAGE, "harming");
      this.keys.put(PotionEffectType.JUMP_BOOST, "jump");
      this.keys.put(PotionEffectType.NIGHT_VISION, "nightvision");
      this.keys.put(PotionEffectType.INVISIBILITY, "invisibility");
      this.keys.put(PotionEffectType.WATER_BREATHING, "waterbreathing");
      this.keys.put(PotionEffectType.SLOW_FALLING, "slowfalling");
      this.keys.put(PotionEffectType.RESISTANCE, "turtlemaster");
      this.keys.put(PotionEffectType.POISON, "poison");
      this.keys.put(PotionEffectType.WEAKNESS, "weakness");
      this.keys.put(PotionEffectType.SLOWNESS, "slowness");
   }

   @EventHandler
   public void onEffect(EntityPotionEffectEvent event) {
      PotionEffect newEffect = event.getNewEffect();
      if (newEffect != null) {
         boolean isPlayer = event.getEntity() instanceof Player;
         Player player = isPlayer ? (Player)event.getEntity() : null;
         if (this.plugin.settings().bool("potion-bans.all")) {
            event.setCancelled(true);
            this.msg(player, "&cAll potions are banned on this server!");
         } else {
            String key = (String)this.keys.get(newEffect.getType());
            boolean tier2 = newEffect.getAmplifier() >= 1;
            if (key != null) {
               if (this.plugin.settings().bool("potion-bans." + key)) {
                  event.setCancelled(true);
                  String var10002 = this.pretty(key);
                  this.msg(player, "&cYou can't use the " + var10002 + " potion");
                  return;
               }

               if (tier2 && this.plugin.settings().bool("potion-bans-tier2." + key)) {
                  event.setCancelled(true);
                  this.msg(player, "&cYou can't use Tier 2 potions on this server!");
                  return;
               }
            }

            if (tier2 && this.plugin.settings().bool("options.ban-tier2-potions")) {
               event.setCancelled(true);
               this.msg(player, "&cYou can't use Tier 2 potions on this server!");
            } else {
               if (newEffect.getType() == PotionEffectType.STRENGTH && this.plugin.settings().bool("options.ban-strength-potions")) {
                  event.setCancelled(true);
                  this.msg(player, "&cYou can't use the Strength potion");
               }

            }
         }
      }
   }

   @EventHandler
   public void onBrew(InventoryClickEvent event) {
      if (event.getInventory().getType() == InventoryType.BREWING) {
         if (this.plugin.settings().bool("options.ban-tier2-potions")) {
            ItemStack cursor = event.getCursor();
            ItemStack current = event.getCurrentItem();
            boolean inTop = event.getRawSlot() >= 0 && event.getRawSlot() < event.getInventory().getSize();
            boolean hotbarSwap = false;
            if (inTop && event.getClick() == ClickType.NUMBER_KEY) {
               ItemStack hotbar = event.getWhoClicked().getInventory().getItem(event.getHotbarButton());
               hotbarSwap = hotbar != null && hotbar.getType() == Material.GLOWSTONE_DUST;
            } else if (inTop && event.getClick() == ClickType.SWAP_OFFHAND) {
               ItemStack off = event.getWhoClicked().getInventory().getItemInOffHand();
               hotbarSwap = off != null && off.getType() == Material.GLOWSTONE_DUST;
            }

            boolean movingGlowstone = inTop && cursor != null && cursor.getType() == Material.GLOWSTONE_DUST || !inTop && event.isShiftClick() && current != null && current.getType() == Material.GLOWSTONE_DUST || hotbarSwap;
            if (movingGlowstone) {
               event.setCancelled(true);
               HumanEntity var6 = event.getWhoClicked();
               if (var6 instanceof Player) {
                  Player p = (Player)var6;
                  this.msg(p, "&cYou can't use Tier 2 potions on this server!");
               }
            }

         }
      }
   }

   @EventHandler
   public void onBrewDrag(InventoryDragEvent event) {
      if (event.getInventory().getType() == InventoryType.BREWING && this.plugin.settings().bool("options.ban-tier2-potions")) {
         if (event.getOldCursor().getType() == Material.GLOWSTONE_DUST) {
            int top = event.getInventory().getSize();
            for(int raw : event.getRawSlots()) {
               if (raw >= 0 && raw < top) {
                  event.setCancelled(true);
                  if (event.getWhoClicked() instanceof Player p) {
                     this.msg(p, "&cYou can't use Tier 2 potions on this server!");
                  }
                  return;
               }
            }
         }
      }
   }

   private void msg(Player player, String message) {
      if (player != null) {
         player.sendMessage(Text.c(message));
      }

   }

   private String pretty(String key) {
      String var10000;
      switch (key) {
         case "fireresistance" -> var10000 = "Fire Resistance";
         case "nightvision" -> var10000 = "Night Vision";
         case "waterbreathing" -> var10000 = "Water Breathing";
         case "slowfalling" -> var10000 = "Slow Falling";
         case "turtlemaster" -> var10000 = "Turtle Master";
         case "jump" -> var10000 = "Jump Boost";
         case "healing" -> var10000 = "Healing";
         case "harming" -> var10000 = "Harming";
         default -> var10000 = Character.toUpperCase(key.charAt(0)) + key.substring(1);
      }

      return var10000;
   }
}
