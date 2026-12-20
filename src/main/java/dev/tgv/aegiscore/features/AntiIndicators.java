package dev.tgv.aegiscore.features;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Server;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import dev.tgv.aegiscore.AegisCore;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public final class AntiIndicators {
   private static final int LIVING_ENTITY_HEALTH_INDEX = 9;
   private final AegisCore plugin;
   private PacketListenerCommon packetListener;

   public AntiIndicators(AegisCore plugin) {
      this.plugin = plugin;
      this.register();
   }

   private void register() {
      this.packetListener = PacketEvents.getAPI().getEventManager().registerListener(new PacketListenerAbstract() {
         public void onPacketSend(PacketSendEvent event) {
            try {
               if (event.getPacketType() == Server.ENTITY_METADATA) {
                  AntiIndicators.this.maybeFilterHealth(event);
               } else if (event.getPacketType() == Server.ENTITY_EQUIPMENT) {
                  AntiIndicators.this.maybeFilterEquipment(event);
               }
            } catch (Throwable t) {
               AntiIndicators.this.plugin.getLogger().fine("AntiIndicators filter error: " + t.getMessage());
            }

         }
      });
   }

   public void unregister() {
      if (this.packetListener != null) {
         PacketEvents.getAPI().getEventManager().unregisterListener(this.packetListener);
         this.packetListener = null;
      }
   }

   private void maybeFilterHealth(PacketSendEvent event) {
      if (this.plugin.settings().bool("anti-indicators.health")) {
         Object var3 = event.getPlayer();
         if (var3 instanceof Player) {
            Player viewer = (Player)var3;
            WrapperPlayServerEntityMetadata wrapper = new WrapperPlayServerEntityMetadata(event);
            int entityId = wrapper.getEntityId();
            Entity target = this.resolveEntity(entityId);
            if (target instanceof Player) {
               Player other = (Player)target;
               if (!viewer.getUniqueId().equals(other.getUniqueId())) {
                  double bucket = Math.max((double)0.5F, this.plugin.settings().getDouble("anti-indicators.health-bucket"));
                  List<EntityData> data = wrapper.getEntityMetadata();
                  boolean modified = false;

                  for(EntityData entry : data) {
                     if (entry.getIndex() == 9 && entry.getType() == EntityDataTypes.FLOAT) {
                        Object raw = entry.getValue();
                        if (raw instanceof Float) {
                           Float f = (Float)raw;
                           float rounded = (float)((double)Math.round((double)f / bucket) * bucket);
                           if (rounded != f) {
                              entry.setValue(rounded);
                              modified = true;
                           }
                        }
                     }
                  }

                  if (modified) {
                     event.markForReEncode(true);
                  }

               }
            }
         }
      }
   }

   private void maybeFilterEquipment(PacketSendEvent event) {
      if (this.plugin.settings().bool("anti-indicators.durability")) {
         Object var3 = event.getPlayer();
         if (var3 instanceof Player) {
            Player viewer = (Player)var3;
            WrapperPlayServerEntityEquipment wrapper = new WrapperPlayServerEntityEquipment(event);
            int entityId = wrapper.getEntityId();
            Entity target = this.resolveEntity(entityId);
            if (target instanceof Player) {
               Player other = (Player)target;
               if (!viewer.getUniqueId().equals(other.getUniqueId())) {
                  int bucket = Math.max(1, this.plugin.settings().getInt("anti-indicators.durability-bucket"));
                  boolean modified = false;

                  for(Equipment slot : wrapper.getEquipment()) {
                     ItemStack item = slot.getItem();
                     if (item != null && !item.isEmpty() && item.isDamageableItem() && item.isDamaged()) {
                        int dmg = item.getDamageValue();
                        if (dmg > 0) {
                           int rounded = dmg / bucket * bucket;
                           if (rounded != dmg) {
                              item.setDamageValue(rounded);
                              modified = true;
                           }
                        }
                     }
                  }

                  if (modified) {
                     event.markForReEncode(true);
                  }

               }
            }
         }
      }
   }

   private Entity resolveEntity(int entityId) {
      for(Player p : Bukkit.getOnlinePlayers()) {
         if (p.getEntityId() == entityId) {
            return p;
         }
      }

      return null;
   }
}
