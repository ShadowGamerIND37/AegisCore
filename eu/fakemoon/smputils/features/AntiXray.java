package eu.fakemoon.smputils.features;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Server;
import com.github.retrooper.packetevents.protocol.world.chunk.BaseChunk;
import com.github.retrooper.packetevents.protocol.world.chunk.Column;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.protocol.world.states.type.StateType;
import com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChunkData;
import eu.fakemoon.smputils.SMPUtils;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public final class AntiXray implements Listener {
   private final SMPUtils plugin;
   private final Set<Material> ores = EnumSet.noneOf(Material.class);
   private volatile long oresVersion = -1L;
   private static final int[][] OFFSETS_6 = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

   public AntiXray(SMPUtils plugin) {
      this.plugin = plugin;
      this.register();
   }

   private void register() {
      PacketEvents.getAPI().getEventManager().registerListener(new PacketListenerAbstract() {
         public void onPacketSend(PacketSendEvent event) {
            if (AntiXray.this.plugin.settings().bool("anti-xray.enabled")) {
               if (event.getPacketType() == Server.CHUNK_DATA) {
                  try {
                     AntiXray.this.rewrite(event);
                  } catch (Throwable t) {
                     AntiXray.this.plugin.getLogger().fine("AntiXray chunk rewrite failed: " + t.getMessage());
                  }

               }
            }
         }
      });
   }

   private void rewrite(PacketSendEvent event) {
      Object var3 = event.getPlayer();
      if (var3 instanceof Player viewer) {
         this.refreshOreCache();
         if (!this.ores.isEmpty()) {
            WrapperPlayServerChunkData wrapper = new WrapperPlayServerChunkData(event);
            Column column = wrapper.getColumn();
            BaseChunk[] chunks = column.getChunks();
            if (chunks != null) {
               World.Environment env = viewer.getWorld().getEnvironment();
               int minY = viewer.getWorld().getMinHeight();
               boolean anyChange = false;

               for(int sec = 0; sec < chunks.length; ++sec) {
                  BaseChunk chunk = chunks[sec];
                  if (chunk != null) {
                     int sectionBaseY = minY + sec * 16;

                     for(int x = 0; x < 16; ++x) {
                        for(int y = 0; y < 16; ++y) {
                           for(int z = 0; z < 16; ++z) {
                              WrappedBlockState state = chunk.get(x, y, z);
                              StateType type = state.getType();
                              Material mat = this.materialOf(type);
                              if (mat != null && this.ores.contains(mat)) {
                                 int worldY = sectionBaseY + y;
                                 WrappedBlockState replacement = this.replacementFor(env, worldY);
                                 if (replacement != null) {
                                    chunk.set(x, y, z, replacement.getGlobalId());
                                    anyChange = true;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (anyChange) {
                  event.markForReEncode(true);
               }

            }
         }
      }
   }

   private boolean fullyEnclosed(BaseChunk[] chunks, int sec, int x, int y, int z) {
      return this.isSolid(chunks, sec, x - 1, y, z) && this.isSolid(chunks, sec, x + 1, y, z) && this.isSolid(chunks, sec, x, y, z - 1) && this.isSolid(chunks, sec, x, y, z + 1) && this.isSolid(chunks, sec, x, y - 1, z) && this.isSolid(chunks, sec, x, y + 1, z);
   }

   private boolean isSolid(BaseChunk[] chunks, int sec, int x, int y, int z) {
      int ns = sec;
      if (y < 0) {
         ns = sec - 1;
         y = 15;
      } else if (y > 15) {
         ns = sec + 1;
         y = 0;
      }

      if (ns >= 0 && ns < chunks.length) {
         if (x >= 0 && x <= 15 && z >= 0 && z <= 15) {
            BaseChunk neighbour = chunks[ns];
            if (neighbour == null) {
               return true;
            } else {
               WrappedBlockState s = neighbour.get(x, y, z);
               StateType t = s.getType();
               if (t != StateTypes.AIR && t != StateTypes.CAVE_AIR && t != StateTypes.VOID_AIR) {
                  return t != StateTypes.WATER && t != StateTypes.LAVA && t != StateTypes.BUBBLE_COLUMN;
               } else {
                  return false;
               }
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private WrappedBlockState replacementFor(World.Environment env, int worldY) {
      if (env == Environment.NETHER) {
         String name = this.plugin.settings().getString("anti-xray.nether-replacement");
         StateType t = StateTypes.getByName("minecraft:" + name.toLowerCase(Locale.ROOT));
         if (t == null) {
            t = StateTypes.NETHERRACK;
         }

         return WrappedBlockState.getDefaultState(t);
      } else {
         StateType t = worldY < 0 ? StateTypes.DEEPSLATE : StateTypes.STONE;
         return WrappedBlockState.getDefaultState(t);
      }
   }

   private void refreshOreCache() {
      List<String> raw = this.plugin.getConfig().getStringList("anti-xray.hidden-blocks");
      long v = (long)raw.hashCode();
      if (v != this.oresVersion) {
         this.oresVersion = v;
         this.ores.clear();

         for(String name : raw) {
            Material m = Material.matchMaterial(name);
            if (m != null) {
               this.ores.add(m);
            }
         }

      }
   }

   private Material materialOf(StateType type) {
      if (type == null) {
         return null;
      } else {
         String key = type.getName().replace("minecraft:", "").toUpperCase(Locale.ROOT);

         try {
            return Material.valueOf(key);
         } catch (IllegalArgumentException var4) {
            return null;
         }
      }
   }

   @EventHandler
   public void onBreak(BlockBreakEvent event) {
      if (this.plugin.settings().bool("anti-xray.enabled")) {
         this.revealNeighbours(event.getPlayer(), event.getBlock());
      }
   }

   @EventHandler
   public void onPlace(BlockPlaceEvent event) {
      if (this.plugin.settings().bool("anti-xray.enabled")) {
         this.revealNeighbours(event.getPlayer(), event.getBlock());
      }
   }

   private void revealNeighbours(Player player, Block origin) {
      this.refreshOreCache();
      if (!this.ores.isEmpty()) {
         for(int[] off : OFFSETS_6) {
            Block n = origin.getRelative(off[0], off[1], off[2]);
            Material mat = n.getType();
            if (this.ores.contains(mat)) {
               String var10000 = mat.name();
               StateType type = StateTypes.getByName("minecraft:" + var10000.toLowerCase(Locale.ROOT));
               if (type != null) {
                  WrappedBlockState real = WrappedBlockState.getDefaultState(type);
                  Vector3i loc = new Vector3i(n.getX(), n.getY(), n.getZ());
                  PacketEvents.getAPI().getPlayerManager().sendPacket(player, new WrapperPlayServerBlockChange(loc, real.getGlobalId()));
               }
            }
         }

      }
   }
}
