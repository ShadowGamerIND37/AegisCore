package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class TreeVeinMiner implements Listener {
   private final AegisCore plugin;
   private final ThreadLocal<Boolean> chaining = ThreadLocal.withInitial(() -> false);
   private static final int[][] NEIGHBOURS_6 = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
   private static final int[][] NEIGHBOURS_26 = new int[26][3];

   public TreeVeinMiner(AegisCore plugin) {
      this.plugin = plugin;
   }

   @EventHandler(
      ignoreCancelled = true,
      priority = EventPriority.MONITOR
   )
   public void onBreak(BlockBreakEvent event) {
      if (!(Boolean)this.chaining.get()) {
         Player player = event.getPlayer();
         Block origin = event.getBlock();
         Material type = origin.getType();
         if (this.plugin.settings().bool("vein-miner.enabled") && this.isOre(type)) {
            this.tryVein(player, origin, type);
         } else if (this.plugin.settings().bool("tree-miner.enabled") && this.isLog(type)) {
            this.tryTree(player, origin, type);
         }

      }
   }

   private void tryVein(Player player, Block origin, Material type) {
      if (!this.plugin.settings().bool("vein-miner.sneak-only") || player.isSneaking()) {
         if (!this.plugin.settings().bool("vein-miner.require-pickaxe") || this.isPickaxe(player.getInventory().getItemInMainHand())) {
            int max = Math.max(1, this.plugin.settings().getInt("vein-miner.max-blocks"));
            boolean damage = this.plugin.settings().bool("vein-miner.damage-tool");
            this.floodBreak(player, origin, type, max, damage, false, false);
         }
      }
   }

   private void tryTree(Player player, Block origin, Material type) {
      if (!this.plugin.settings().bool("tree-miner.sneak-only") || player.isSneaking()) {
         if (!this.plugin.settings().bool("tree-miner.require-axe") || this.isAxe(player.getInventory().getItemInMainHand())) {
            int max = Math.max(1, this.plugin.settings().getInt("tree-miner.max-blocks"));
            boolean damage = this.plugin.settings().bool("tree-miner.damage-tool");
            boolean leaves = this.plugin.settings().bool("tree-miner.also-leaves");
            this.floodBreak(player, origin, type, max, damage, true, leaves);
         }
      }
   }

   private void floodBreak(Player player, Block origin, Material match, int cap, boolean damageTool, boolean diagonals, boolean breakLeavesToo) {
      Deque<Block> frontier = new ArrayDeque();
      Set<Block> visited = new HashSet();
      frontier.push(origin);
      visited.add(origin);
      int broken = 0;
      this.chaining.set(true);

      try {
         while(!frontier.isEmpty() && broken < cap) {
            Block b = (Block)frontier.pop();
            if (b != origin) {
               if (!this.breakAsPlayer(player, b)) {
                  continue;
               }

               ++broken;
               if (damageTool) {
                  this.damageHand(player);
               }
            }

            int[][] offsets = diagonals ? NEIGHBOURS_26 : NEIGHBOURS_6;

            for(int[] o : offsets) {
               Block n = b.getRelative(o[0], o[1], o[2]);
               if (!visited.contains(n) && n.getType() == match) {
                  visited.add(n);
                  frontier.push(n);
               }
            }
         }

         if (breakLeavesToo) {
            int leavesLeft = Math.max(0, cap - broken);

            for(Block log : visited) {
               if (leavesLeft <= 0) {
                  break;
               }

               for(int dx = -2; dx <= 2 && leavesLeft > 0; ++dx) {
                  for(int dy = -2; dy <= 2 && leavesLeft > 0; ++dy) {
                     for(int dz = -2; dz <= 2 && leavesLeft > 0; ++dz) {
                        Block n = log.getRelative(dx, dy, dz);
                        if (Tag.LEAVES.isTagged(n.getType()) && this.breakAsPlayer(player, n)) {
                           --leavesLeft;
                        }
                     }
                  }
               }
            }
         }
      } finally {
         this.chaining.set(false);
      }

   }

   private boolean breakAsPlayer(Player player, Block block) {
      BlockBreakEvent child = new BlockBreakEvent(block, player);
      this.plugin.getServer().getPluginManager().callEvent(child);
      if (child.isCancelled()) {
         return false;
      } else {
         block.breakNaturally(player.getInventory().getItemInMainHand(), true);
         return true;
      }
   }

   private void damageHand(Player player) {
      if (player.getGameMode() == GameMode.CREATIVE) {
         return;
      }

      ItemStack tool = player.getInventory().getItemInMainHand();
      if (tool != null && !tool.getType().isAir()) {
         ItemMeta var4 = tool.getItemMeta();
         if (var4 instanceof Damageable) {
            Damageable dmg = (Damageable)var4;
            if (!dmg.isUnbreakable()) {
               int unbreaking = tool.getEnchantmentLevel(Enchantment.UNBREAKING);
               if (unbreaking <= 0 || !(Math.random() < (double)unbreaking / (double)(unbreaking + 1))) {
                  int newDamage = dmg.getDamage() + 1;
                  int maxDamage = tool.getType().getMaxDurability();
                  if (maxDamage > 0 && newDamage >= maxDamage) {
                     player.getInventory().setItemInMainHand((ItemStack)null);
                     player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
                  } else {
                     dmg.setDamage(newDamage);
                     tool.setItemMeta(dmg);
                  }

               }
            }
         }
      }
   }

   private boolean isOre(Material m) {
      List<String> ores = this.plugin.getConfig().getStringList("vein-miner.ores");
      return ores.contains(m.name().toUpperCase(Locale.ROOT));
   }

   private boolean isLog(Material m) {
      return Tag.LOGS.isTagged(m);
   }

   private boolean isPickaxe(ItemStack item) {
      return item == null ? false : item.getType().name().endsWith("_PICKAXE");
   }

   private boolean isAxe(ItemStack item) {
      if (item == null) {
         return false;
      } else {
         String n = item.getType().name();
         return n.endsWith("_AXE") && !n.endsWith("_PICKAXE");
      }
   }

   static {
      int i = 0;

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dy = -1; dy <= 1; ++dy) {
            for(int dz = -1; dz <= 1; ++dz) {
               if (dx != 0 || dy != 0 || dz != 0) {
                  NEIGHBOURS_26[i++] = new int[]{dx, dy, dz};
               }
            }
         }
      }

   }
}
