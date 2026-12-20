package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;

public final class LootBoxes implements Listener {
   private final SMPUtils plugin;
   private final NamespacedKey boxTag;

   public LootBoxes(SMPUtils plugin) {
      this.plugin = plugin;
      this.boxTag = new NamespacedKey(plugin, "lootbox_type");
   }

   public ItemStack make(BoxType type) {
      ItemStack stack = new ItemStack(type.material);
      ItemMeta meta = stack.getItemMeta();
      if (meta != null) {
         meta.displayName(Text.c(type.display));
         meta.lore(List.of(Text.c("&7Right-click to open.")));
         meta.getPersistentDataContainer().set(this.boxTag, PersistentDataType.STRING, type.name());
         stack.setItemMeta(meta);
      }

      return stack;
   }

   private BoxType typeOf(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         String value = (String)item.getItemMeta().getPersistentDataContainer().get(this.boxTag, PersistentDataType.STRING);
         if (value == null) {
            return null;
         } else {
            try {
               return LootBoxes.BoxType.valueOf(value);
            } catch (IllegalArgumentException var4) {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   @EventHandler
   public void onOpen(PlayerInteractEvent event) {
      if (this.plugin.settings().bool("loot-boxes.enabled")) {
         if (event.getHand() == EquipmentSlot.HAND) {
            if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
               BoxType type = this.typeOf(event.getItem());
               if (type != null) {
                  event.setCancelled(true);
                  Player player = event.getPlayer();
                  List<String> pool = this.plugin.getConfig().getStringList(type.configPath);
                  if (pool.isEmpty()) {
                     player.sendMessage(Text.c("&cThis box has no configured contents."));
                  } else {
                     String picked = (String)pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
                     ItemStack drop = this.fromToken(picked);
                     if (drop == null) {
                        player.sendMessage(Text.c("&cInvalid loot entry: " + picked));
                     } else {
                        ItemStack held = event.getItem();
                        held.setAmount(held.getAmount() - 1);
                        player.getInventory().addItem(new ItemStack[]{drop}).values().forEach((o) -> player.getWorld().dropItem(player.getLocation(), o));
                        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.4F);
                        String var10001 = type.display;
                        player.sendMessage(Text.c("&aYou opened a &6" + var10001 + " &aand got &f" + drop.getType().name().toLowerCase() + " x" + drop.getAmount()));
                     }
                  }
               }
            }
         }
      }
   }

   private ItemStack fromToken(String token) {
      String[] parts = token.split(":");
      Material mat = Material.matchMaterial(parts[0]);
      if (mat == null) {
         return null;
      } else if (mat == Material.TIPPED_ARROW && parts.length >= 2) {
         ItemStack arrow = new ItemStack(Material.TIPPED_ARROW, parts.length >= 3 ? this.safeInt(parts[2], 1) : 1);
         ItemMeta var6 = arrow.getItemMeta();
         if (var6 instanceof PotionMeta) {
            PotionMeta pm = (PotionMeta)var6;
            PotionType pt = this.matchPotionType(parts[1]);
            if (pt != null) {
               pm.setBasePotionType(pt);
               arrow.setItemMeta(pm);
            }
         }

         return arrow;
      } else {
         int amount = parts.length >= 2 ? this.safeInt(parts[1], 1) : 1;
         return new ItemStack(mat, amount);
      }
   }

   private PotionType matchPotionType(String name) {
      try {
         return PotionType.valueOf(name.toUpperCase());
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   private int safeInt(String s, int fallback) {
      try {
         return Integer.parseInt(s);
      } catch (NumberFormatException var4) {
         return fallback;
      }
   }

   public static enum BoxType {
      ANCIENT("&6Ancient Box", Material.BUNDLE, "loot-boxes.ancient-box.contents"),
      TIPPED("&dTipped Arrow Box", Material.WHITE_BUNDLE, "loot-boxes.tipped-arrow-box.contents"),
      ITEM("&bItem Box", Material.RED_BUNDLE, "loot-boxes.item-box.contents");

      public final String display;
      public final Material material;
      public final String configPath;

      private BoxType(String display, Material material, String configPath) {
         this.display = display;
         this.material = material;
         this.configPath = configPath;
      }

      // $FF: synthetic method
      private static BoxType[] $values() {
         return new BoxType[]{ANCIENT, TIPPED, ITEM};
      }
   }
}
