package eu.fakemoon.smputils.features;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.nbt.NBTByte;
import com.github.retrooper.packetevents.protocol.nbt.NBTCompound;
import com.github.retrooper.packetevents.protocol.nbt.NBTList;
import com.github.retrooper.packetevents.protocol.nbt.NBTString;
import com.github.retrooper.packetevents.protocol.nbt.NBTType;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import com.github.retrooper.packetevents.protocol.world.blockentity.BlockEntityTypes;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUpdateSign;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockEntityData;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerCloseWindow;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerOpenSignEditor;
import eu.fakemoon.smputils.SMPUtils;
import eu.fakemoon.smputils.features.modblock.ModDefinition;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;

public final class PacketModDetector implements Listener {
   private final SMPUtils plugin;
   private final ConcurrentHashMap<UUID, Step> current = new ConcurrentHashMap();
   private final ConcurrentHashMap<UUID, LinkedList<Step>> queue = new ConcurrentHashMap();
   private final ConcurrentHashMap<UUID, BukkitTask> timeouts = new ConcurrentHashMap();

   public PacketModDetector(SMPUtils plugin) {
      this.plugin = plugin;
      this.registerPacketListener();
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      if (this.plugin.settings().bool("mod-blocker.enabled") && this.plugin.settings().bool("mod-blocker.translation-check")) {
         Player player = event.getPlayer();
         if (!player.getName().startsWith(".")) {
            if (!player.getUniqueId().toString().startsWith("00000000-0000-0000")) {
               LinkedList<Step> steps = new LinkedList();

               for(ModDefinition def : this.plugin.modCatalog().all()) {
                  for(ModDefinition.Signal s : def.textSignals()) {
                     for(String k : s.keys) {
                        steps.add(new Step(def, s.source, k));
                     }
                  }
               }

               if (!steps.isEmpty()) {
                  this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
                     if (player.isOnline()) {
                        Step first = (Step)steps.pollFirst();
                        this.queue.put(player.getUniqueId(), steps);
                        this.sendCheck(player, first);
                     }
                  }, 40L);
               }
            }
         }
      }
   }

   private void sendCheck(Player player, Step step) {
      String fallback = this.plugin.settings().getString("mod-blocker.translation-default");
      if (fallback == null || fallback.isEmpty()) {
         fallback = "fallb";
      }

      Location loc = player.getLocation().clone();
      loc.setY((double)(loc.getBlockY() - 5));
      WrappedBlockState oakSign = WrappedBlockState.getByGlobalId(5135);
      Vector3i peLoc = new Vector3i(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
      PacketEvents.getAPI().getPlayerManager().sendPacket(player, new WrapperPlayServerBlockChange(peLoc, oakSign.getGlobalId()));
      NBTCompound firstLine = new NBTCompound();
      String tagKey = step.source == ModDefinition.SignalSource.KEYBIND ? "keybind" : "translate";
      firstLine.setTag(tagKey, new NBTString(step.key));
      firstLine.setTag("fallback", new NBTString(fallback));
      NBTCompound empty = new NBTCompound();
      empty.setTag("", new NBTString(""));
      NBTList<NBTCompound> messages = new NBTList(NBTType.COMPOUND, List.of(firstLine, empty, empty, empty));
      NBTCompound signText = new NBTCompound();
      signText.setTag("messages", messages);
      signText.setTag("color", new NBTString("black"));
      signText.setTag("has_glowing_text", new NBTByte((byte)0));
      NBTCompound signNbt = new NBTCompound();
      signNbt.setTag("front_text", signText);
      signNbt.setTag("back_text", signText);
      signNbt.setTag("is_waxed", new NBTByte((byte)0));
      PacketEvents.getAPI().getPlayerManager().sendPacket(player, new WrapperPlayServerBlockEntityData(peLoc, BlockEntityTypes.SIGN, signNbt));
      PacketEvents.getAPI().getPlayerManager().sendPacket(player, new WrapperPlayServerOpenSignEditor(peLoc, true));
      PacketEvents.getAPI().getPlayerManager().sendPacket(player, new WrapperPlayServerCloseWindow(0));
      this.current.put(player.getUniqueId(), step);
      BukkitTask task = this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         UUID uuid = player.getUniqueId();
         Step stale = (Step)this.current.remove(uuid);
         this.timeouts.remove(uuid);
         if (stale != null) {
            LinkedList<Step> pending = (LinkedList)this.queue.get(uuid);
            if (pending != null && !pending.isEmpty()) {
               Step next = (Step)pending.pollFirst();
               this.sendCheck(player, next);
            } else {
               this.queue.remove(uuid);
               this.restoreBlock(player);
            }
         }

      }, 60L);
      BukkitTask old = (BukkitTask)this.timeouts.put(player.getUniqueId(), task);
      if (old != null) {
         old.cancel();
      }

   }

   private void registerPacketListener() {
      PacketEvents.getAPI().getEventManager().registerListener(new PacketListenerAbstract() {
         public void onPacketReceive(PacketReceiveEvent event) {
            if (event.getPacketType() == Client.UPDATE_SIGN) {
               Object var3 = event.getPlayer();
               if (var3 instanceof Player) {
                  Player player = (Player)var3;
                  UUID var14 = player.getUniqueId();
                  Step step = (Step)PacketModDetector.this.current.remove(var14);
                  if (step != null) {
                     BukkitTask task = (BukkitTask)PacketModDetector.this.timeouts.remove(var14);
                     if (task != null) {
                        task.cancel();
                     }

                     WrapperPlayClientUpdateSign wrapper = new WrapperPlayClientUpdateSign(event);
                     String[] lines = wrapper.getTextLines();
                     String fallback = PacketModDetector.this.plugin.settings().getString("mod-blocker.translation-default");
                     if (fallback == null || fallback.isEmpty()) {
                        fallback = "fallb";
                     }

                     boolean translated = false;

                     for(String line : lines) {
                        if (line != null && !line.isEmpty() && !line.equals(fallback)) {
                           translated = true;
                           break;
                        }
                     }

                     if (translated) {
                        LinkedList<Step> pending = (LinkedList)PacketModDetector.this.queue.get(var14);
                        if (pending != null) {
                           pending.removeIf((s) -> s.mod.id.equals(step.mod.id));
                        }

                        PacketModDetector.this.plugin.modEnforcer().flag(player, step.mod);
                        PacketModDetector.this.proceedNext(player);
                     } else {
                        PacketModDetector.this.proceedNext(player);
                     }

                  }
               }
            }
         }
      });
   }

   private void proceedNext(Player player) {
      UUID uuid = player.getUniqueId();
      LinkedList<Step> pending = (LinkedList)this.queue.get(uuid);
      if (pending != null && !pending.isEmpty()) {
         Step next = (Step)pending.pollFirst();
         this.plugin.getServer().getScheduler().runTask(this.plugin, () -> this.sendCheck(player, next));
      } else {
         this.queue.remove(uuid);
         this.plugin.getServer().getScheduler().runTask(this.plugin, () -> this.restoreBlock(player));
      }

   }

   private void restoreBlock(Player player) {
      if (player.isOnline()) {
         Location loc = player.getLocation().clone();
         loc.setY((double)(loc.getBlockY() - 5));

         try {
            int globalId = WrappedBlockState.getByString(player.getWorld().getBlockAt(loc).getBlockData().getAsString()).getGlobalId();
            Vector3i peLoc = new Vector3i(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
            PacketEvents.getAPI().getPlayerManager().sendPacket(player, new WrapperPlayServerBlockChange(peLoc, globalId));
         } catch (Throwable var5) {
         }

      }
   }

   private static record Step(ModDefinition mod, ModDefinition.SignalSource source, String key) {
   }
}
