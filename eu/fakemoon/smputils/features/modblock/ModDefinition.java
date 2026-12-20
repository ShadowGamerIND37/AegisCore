package eu.fakemoon.smputils.features.modblock;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class ModDefinition {
   public final String id;
   public final String displayName;
   public final Category category;
   public final boolean punish;
   public final List<Signal> signals;
   public final List<String> punishments;

   public ModDefinition(String id, String displayName, Category category, boolean punish, List<Signal> signals, List<String> punishments) {
      this.id = id;
      this.displayName = displayName;
      this.category = category;
      this.punish = punish;
      this.signals = signals == null ? List.of() : List.copyOf(signals);
      this.punishments = punishments == null ? List.of() : List.copyOf(punishments);
   }

   public List<Signal> textSignals() {
      List<Signal> out = new ArrayList();

      for(Signal s : this.signals) {
         if (s.source == ModDefinition.SignalSource.TRANSLATE || s.source == ModDefinition.SignalSource.KEYBIND || s.source == ModDefinition.SignalSource.METEOR_VARIANT) {
            out.add(s);
         }
      }

      return out;
   }

   public static enum Category {
      CHEAT,
      GRAY,
      ALLOWED,
      UNKNOWN;

      // $FF: synthetic method
      private static Category[] $values() {
         return new Category[]{CHEAT, GRAY, ALLOWED, UNKNOWN};
      }
   }

   public static enum SignalSource {
      TRANSLATE,
      KEYBIND,
      CHANNEL,
      BRAND,
      METEOR_VARIANT;

      // $FF: synthetic method
      private static SignalSource[] $values() {
         return new SignalSource[]{TRANSLATE, KEYBIND, CHANNEL, BRAND, METEOR_VARIANT};
      }
   }

   public static final class Signal {
      public final SignalSource source;
      public final List<String> keys;
      public final List<Pattern> patterns;

      public Signal(SignalSource source, List<String> keys, List<Pattern> patterns) {
         this.source = source;
         this.keys = keys == null ? List.of() : List.copyOf(keys);
         this.patterns = patterns == null ? List.of() : List.copyOf(patterns);
      }
   }
}
