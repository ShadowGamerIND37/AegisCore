package dev.tgv.aegiscore.features;

import dev.tgv.aegiscore.AegisCore;
import java.io.File;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.World;

public final class PaperAntiXray {
   private final AegisCore plugin;

   public PaperAntiXray(AegisCore plugin) {
      this.plugin = plugin;
   }

   public Status statusFor(World world) {
      File worldCfg = new File(world.getWorldFolder(), "paper-world.yml");
      if (worldCfg.isFile()) {
         Status s = this.read(worldCfg, "world override");
         if (s != null) {
            return s;
         }
      }

      File parent = this.plugin.getServer().getWorldContainer().getParentFile();
      File defaults = parent != null ? new File(parent, "config/paper-world-defaults.yml") : new File("config/paper-world-defaults.yml");
      if (!defaults.isFile()) {
         defaults = new File("config/paper-world-defaults.yml");
      }

      if (defaults.isFile()) {
         Status s = this.read(defaults, "server default");
         if (s != null) {
            return s;
         }
      }

      return new Status(false, 0, "unknown");
   }

   public Map<String, Status> statusAll() {
      Map<String, Status> out = new LinkedHashMap();

      for(World w : this.plugin.getServer().getWorlds()) {
         out.put(w.getName(), this.statusFor(w));
      }

      return out;
   }

   private Status read(File file, String source) {
      try {
         List<String> lines = Files.readAllLines(file.toPath());
         boolean inBlock = false;
         int blockIndent = -1;
         boolean enabled = false;
         int engineMode = 0;

         for(String raw : lines) {
            String noComment = raw;
            int c = raw.indexOf(35);
            if (c >= 0) {
               noComment = raw.substring(0, c);
            }

            if (!noComment.isBlank()) {
               int indent = this.countLeading(noComment);
               String trimmed = noComment.trim();
               if (!inBlock && trimmed.startsWith("anti-xray:")) {
                  inBlock = true;
                  blockIndent = indent;
               } else if (inBlock) {
                  if (indent <= blockIndent) {
                     break;
                  }

                  if (trimmed.startsWith("enabled:")) {
                     enabled = trimmed.contains("true");
                  } else if (trimmed.startsWith("engine-mode:")) {
                     String tail = trimmed.substring("engine-mode:".length()).trim();

                     try {
                        engineMode = Integer.parseInt(tail);
                     } catch (NumberFormatException var16) {
                     }
                  }
               }
            }
         }

         return new Status(enabled, engineMode, source);
      } catch (Exception var17) {
         return null;
      }
   }

   private int countLeading(String s) {
      int n;
      for(n = 0; n < s.length() && s.charAt(n) == ' '; ++n) {
      }

      return n;
   }

   public static record Status(boolean enabled, int engineMode, String source) {
   }
}
