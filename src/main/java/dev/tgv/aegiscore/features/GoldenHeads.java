package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import dev.tgv.aegiscore.util.Text;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class GoldenHeads implements Listener {
   private final AegisCore plugin;
   private final NamespacedKey goldenTag;
   private final NamespacedKey recipeKey;

   public GoldenHeads(AegisCore plugin) {
      this.plugin = plugin;
      this.goldenTag = new NamespacedKey(plugin, "golden_head");
      this.recipeKey = new NamespacedKey(plugin, "golden_head_recipe");
   }

   public void registerRecipe() {
      Bukkit.removeRecipe(this.recipeKey);
      ShapedRecipe recipe = new ShapedRecipe(this.recipeKey, this.goldenHead(1));
      recipe.shape(new String[]{"GGG", "GHG", "GGG"});
      recipe.setIngredient('G', new RecipeChoice.MaterialChoice(Material.GOLD_INGOT));
      recipe.setIngredient('H', new RecipeChoice.MaterialChoice(Material.PLAYER_HEAD));
      Bukkit.addRecipe(recipe);
   }

   public ItemStack goldenHead(int amount) {
      ItemStack head = new ItemStack(Material.PLAYER_HEAD, amount);
      SkullMeta meta = (SkullMeta)head.getItemMeta();
      if (meta != null) {
         meta.displayName(Text.c("&6Golden Head"));
         meta.lore(List.of(Text.c("&7Eat to restore health.")));
         meta.addEnchant(Enchantment.UNBREAKING, 1, true);
         meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
         meta.getPersistentDataContainer().set(this.goldenTag, PersistentDataType.BYTE, (byte)1);
         head.setItemMeta(meta);
      }

      return head;
   }

   private boolean isGoldenHead(ItemStack item) {
      return item != null && item.getType() == Material.PLAYER_HEAD && item.hasItemMeta() ? item.getItemMeta().getPersistentDataContainer().has(this.goldenTag, PersistentDataType.BYTE) : false;
   }

   private boolean systemOn() {
      return this.plugin.settings().bool("systems.golden-heads") && this.plugin.settings().bool("golden-heads.enabled");
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent event) {
      if (this.systemOn() && this.plugin.settings().bool("golden-heads.drop-on-player-death")) {
         Player victim = event.getEntity();
         ItemStack head = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta meta = (SkullMeta)head.getItemMeta();
         if (meta != null) {
            meta.setOwningPlayer(victim);
            meta.displayName(Text.c("&e" + victim.getName() + "'s Head"));
            head.setItemMeta(meta);
         }

         victim.getWorld().dropItemNaturally(victim.getLocation(), head);
      }
   }

   @EventHandler
   public void onEat(PlayerInteractEvent event) {
      if (this.systemOn()) {
         if (event.getHand() == EquipmentSlot.HAND) {
            if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
               ItemStack item = event.getItem();
               if (this.isGoldenHead(item)) {
                  event.setCancelled(true);
                  Player player = event.getPlayer();
                  double hearts = (double)this.plugin.settings().getInt("golden-heads.heal-hearts");
                  AttributeInstance attr = player.getAttribute(Attribute.MAX_HEALTH);
                  double maxHealth = attr != null ? attr.getValue() : 20.0;
                  player.setHealth(Math.min(maxHealth, player.getHealth() + hearts * (double)2.0F));
                  player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 2400, 0));
                  player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 1));
                  player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 1.0F, 1.0F);
                  item.setAmount(item.getAmount() - 1);
               }
            }
         }
      }
   }
}
