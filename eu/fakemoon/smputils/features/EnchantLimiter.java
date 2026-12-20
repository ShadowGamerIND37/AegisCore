package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class EnchantLimiter {
   private static final int VANILLA_SHARPNESS = 5;
   private static final int VANILLA_PROTECTION = 4;
   private static final int VANILLA_FIRE_ASPECT = 2;
   private static final int VANILLA_BREACH = 4;
   private static final int VANILLA_DENSITY = 5;
   private static final int VANILLA_POWER = 5;
   private static final int VANILLA_PUNCH = 2;
   private final SMPUtils plugin;
   private int capSharpness;
   private int capProtection;
   private int capFireAspect;
   private int capBreach;
   private int capDensity;
   private int capPower;
   private int capPunch;
   private boolean skipSharpness;
   private boolean skipProtection;
   private boolean skipFireAspect;
   private boolean skipBreach;
   private boolean skipDensity;
   private boolean skipPower;
   private boolean skipPunch;
   private boolean skipEverything;

   public EnchantLimiter(SMPUtils plugin) {
      this.plugin = plugin;
   }

   public void run() {
      if (this.plugin.settings().bool("systems.enchant-limiter")) {
         this.prefetchCaps();
         if (!this.skipEverything) {
            for(Player player : this.plugin.getServer().getOnlinePlayers()) {
               for(ItemStack item : player.getInventory().getContents()) {
                  if (item != null && !item.getType().isAir()) {
                     this.clampItem(item);
                  }
               }
            }

         }
      }
   }

   private void prefetchCaps() {
      this.capSharpness = this.plugin.settings().getInt("numbers.sharpness-level");
      this.capProtection = this.plugin.settings().getInt("numbers.protection-level");
      this.capFireAspect = this.plugin.settings().getInt("numbers.fire-aspect-level");
      this.capBreach = this.plugin.settings().getInt("numbers.breach-level");
      this.capDensity = this.plugin.settings().getInt("numbers.density-level");
      this.capPower = this.plugin.settings().getInt("numbers.power-level");
      this.capPunch = this.plugin.settings().getInt("numbers.punch-level");
      this.skipSharpness = this.capSharpness >= 5;
      this.skipProtection = this.capProtection >= 4;
      this.skipFireAspect = this.capFireAspect >= 2;
      this.skipBreach = this.capBreach >= 4;
      this.skipDensity = this.capDensity >= 5;
      this.skipPower = this.capPower >= 5;
      this.skipPunch = this.capPunch >= 2;
      this.skipEverything = this.skipSharpness && this.skipProtection && this.skipFireAspect && this.skipBreach && this.skipDensity && this.skipPower && this.skipPunch;
   }

   private void clampItem(ItemStack item) {
      if (!this.skipSharpness) {
         this.clamp(item, Enchantment.SHARPNESS, this.capSharpness);
      }

      if (!this.skipProtection) {
         this.clamp(item, Enchantment.PROTECTION, this.capProtection);
      }

      if (!this.skipFireAspect) {
         this.clamp(item, Enchantment.FIRE_ASPECT, this.capFireAspect);
      }

      if (!this.skipBreach) {
         this.clamp(item, Enchantment.BREACH, this.capBreach);
      }

      if (!this.skipDensity) {
         this.clamp(item, Enchantment.DENSITY, this.capDensity);
      }

      if (!this.skipPower) {
         this.clamp(item, Enchantment.POWER, this.capPower);
      }

      if (!this.skipPunch) {
         this.clamp(item, Enchantment.PUNCH, this.capPunch);
      }

   }

   private void clamp(ItemStack item, Enchantment enchant, int cap) {
      int level = item.getEnchantmentLevel(enchant);
      if (level > cap) {
         if (cap <= 0) {
            item.removeEnchantment(enchant);
         } else {
            item.addUnsafeEnchantment(enchant, cap);
         }

      }
   }
}
