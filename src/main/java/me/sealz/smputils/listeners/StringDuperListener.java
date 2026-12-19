package me.sealz.smputils.listeners;

import java.util.concurrent.ThreadLocalRandom;
import me.sealz.smputils.SMPUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.inventory.ItemStack;

public class StringDuperListener implements Listener {
   @EventHandler
   public void onWaterFlow(BlockFromToEvent e) {
      if (SMPUtils.get().getConfig().getBoolean("string-duper-revival")) {
         Block to = e.getToBlock();
         if (to.getType() == Material.TRIPWIRE) {
            int amount = ThreadLocalRandom.current().nextInt(2, 4);
            to.getWorld().dropItemNaturally(to.getLocation(), new ItemStack(Material.STRING, amount));
            e.setCancelled(true);
         }

      }
   }
}
