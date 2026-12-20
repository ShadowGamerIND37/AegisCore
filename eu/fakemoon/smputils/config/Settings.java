package eu.fakemoon.smputils.config;

import eu.fakemoon.smputils.SMPUtils;
import org.bukkit.configuration.file.FileConfiguration;

public final class Settings {
   private final SMPUtils plugin;

   public Settings(SMPUtils plugin) {
      this.plugin = plugin;
      plugin.saveDefaultConfig();
      plugin.getConfig().options().copyDefaults(true);
      plugin.saveConfig();
   }

   private FileConfiguration cfg() {
      return this.plugin.getConfig();
   }

   public void reload() {
      this.plugin.reloadConfig();
      this.cfg().options().copyDefaults(true);
      this.save();
   }

   public void save() {
      this.plugin.saveConfig();
   }

   public boolean bool(String path) {
      return this.cfg().getBoolean(path);
   }

   public void setBool(String path, boolean value) {
      this.cfg().set(path, value);
      this.save();
   }

   public boolean toggle(String path) {
      boolean now = !this.bool(path);
      this.setBool(path, now);
      return now;
   }

   public int getInt(String path) {
      return this.cfg().getInt(path);
   }

   public void setInt(String path, int value) {
      this.cfg().set(path, value);
      this.save();
   }

   public double getDouble(String path) {
      return this.cfg().getDouble(path);
   }

   public void setDouble(String path, double value) {
      this.cfg().set(path, value);
      this.save();
   }

   public String getString(String path) {
      return this.cfg().getString(path, "");
   }

   public void setString(String path, String value) {
      this.cfg().set(path, value);
      this.save();
   }

   public String enabledText(String path) {
      return this.bool(path) ? "&aEnabled" : "&cDisabled";
   }

   public static String num(double d) {
      return d == Math.floor(d) && !Double.isInfinite(d) ? String.valueOf((long)d) : String.valueOf(d);
   }
}
