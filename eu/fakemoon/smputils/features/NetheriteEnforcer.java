package eu.fakemoon.smputils.features;

import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.util.Text;
import java.util.EnumSet;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class NetheriteEnforcer implements Listener {
   private static final Set<Material> GEAR;
   private final SMPUtils plugin;

   public NetheriteEnforcer(SMPUtils plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      if (this.plugin.settings().bool("options.neth-ban")) {
         PlayerInventory inv = event.getPlayer().getInventory();
         boolean stripped = false;
         if (this.plugin.settings().bool("netherite-ban.strip-worn")) {
            for(int i = 0; i < 4; ++i) {
               ItemStack armor = inv.getArmorContents()[i];
               if (armor != null && GEAR.contains(armor.getType())) {
                  ItemStack[] all = inv.getArmorContents();
                  all[i] = null;
                  inv.setArmorContents(all);
                  stripped = true;
               }
            }
         }

         if (this.plugin.settings().bool("netherite-ban.strip-inventory")) {
            for(Material m : GEAR) {
               if (inv.contains(m)) {
                  inv.remove(m);
                  stripped = true;
               }
            }
         }

         if (stripped) {
            event.getPlayer().sendMessage(Text.c("&cNetherite gear was removed from you (banned)."));
         }

      }
   }

   static {
      GEAR = EnumSet.of(Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.NETHERITE_SWORD, Material.NETHERITE_AXE, Material.NETHERITE_PICKAXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_HOE);
   }
}
