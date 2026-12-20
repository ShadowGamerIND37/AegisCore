package eu.fakemoon.smputils.util;

public final class SmallCaps {
   private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
   private static final String[] SMALL = new String[]{"ᴀ", "ʙ", "ᴄ", "ᴅ", "ᴇ", "ғ", "ɢ", "ʜ", "ɪ", "ᴊ", "ᴋ", "ʟ", "ᴍ", "ɴ", "ᴏ", "ᴘ", "ǫ", "ʀ", "s", "ᴛ", "ᴜ", "ᴠ", "ᴡ", "x", "ʏ", "ᴢ"};

   private SmallCaps() {
   }

   public static String of(String input) {
      String lower = input.toLowerCase();
      StringBuilder sb = new StringBuilder(lower.length());

      for(int i = 0; i < lower.length(); ++i) {
         char ch = lower.charAt(i);
         int idx = "abcdefghijklmnopqrstuvwxyz".indexOf(ch);
         sb.append(idx >= 0 ? SMALL[idx] : ch);
      }

      return sb.toString();
   }
}
