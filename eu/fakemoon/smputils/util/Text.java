package eu.fakemoon.smputils.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class Text {
   private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

   private Text() {
   }

   public static Component c(String legacy) {
      return LEGACY.deserialize(legacy).decoration(TextDecoration.ITALIC, false);
   }

   public static Component title(String legacy) {
      return LEGACY.deserialize(legacy);
   }

   public static String plain(Component component) {
      return LEGACY.serialize(component);
   }
}
