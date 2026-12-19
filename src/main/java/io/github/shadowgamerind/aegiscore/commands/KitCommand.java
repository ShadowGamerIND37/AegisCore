package io.github.shadowgamerind.aegiscore.commands;

import java.util.ArrayList;
import java.util.List;
import io.github.shadowgamerind.aegiscore.kits.Kit;
import io.github.shadowgamerind.aegiscore.kits.KitCommandGUI;
import io.github.shadowgamerind.aegiscore.kits.KitEditorGUI;
import io.github.shadowgamerind.aegiscore.kits.KitManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class KitCommand implements CommandExecutor, TabCompleter {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (args.length == 0) {
         sender.sendMessage("§6§lKit Commands:");
         sender.sendMessage("§e/smpkits create <name> §7- Create a new kit (OP)");
         sender.sendMessage("§e/smpkits claim <name> §7- Claim a kit");
         sender.sendMessage("§e/smpkits view §7- View available kits");
         sender.sendMessage("§e/smpkits edit <name> §7- Edit a kit (OP)");
         sender.sendMessage("§e/smpkits list §7- List all kits (OP)");
         sender.sendMessage("§e/smpkits delete <name> §7- Delete a kit (OP)");
         return true;
      } else {
         switch (args[0].toLowerCase()) {
            case "create":
               if (!sender.hasPermission("aegiscore.kit.create") && !sender.isOp()) {
                  sender.sendMessage("§cYou don't have permission to create kits!");
                  return true;
               }

               if (args.length < 2) {
                  sender.sendMessage("§cUsage: /smpkits create <name>");
                  return true;
               }

               String kitName = args[1];
               if (KitManager.get().kitExists(kitName)) {
                  sender.sendMessage("§cA kit with that name already exists!");
                  return true;
               }

               if (!(sender instanceof Player)) {
                  sender.sendMessage("§cOnly players can create kits!");
                  return true;
               }

               Player creator = (Player)sender;
               KitEditorGUI.openKitCreation(creator, kitName);
               break;
            case "claim":
               if (!(sender instanceof Player)) {
                  sender.sendMessage("§cOnly players can claim kits!");
                  return true;
               }

               if (args.length < 2) {
                  sender.sendMessage("§cUsage: /smpkits claim <name>");
                  return true;
               }

               Player player = (Player)sender;
               String claimName = args[1];
               if (!KitManager.get().kitExists(claimName)) {
                  player.sendMessage("§cKit not found! Use §e/smpkits view §cto see available kits.");
                  return true;
               }

               KitCommandGUI.claimKit(player, claimName);
               break;
            case "view":
               if (!(sender instanceof Player)) {
                  sender.sendMessage("§cOnly players can view kits!");
                  return true;
               }

               Player viewer = (Player)sender;
               KitCommandGUI.openKitsViewer(viewer);
               break;
            case "edit":
               if (!sender.hasPermission("aegiscore.kit.edit") && !sender.isOp()) {
                  sender.sendMessage("§cYou don't have permission to edit kits!");
                  return true;
               }

               if (!(sender instanceof Player)) {
                  sender.sendMessage("§cOnly players can edit kits!");
                  return true;
               }

               if (args.length < 2) {
                  sender.sendMessage("§cUsage: /smpkits edit <name>");
                  return true;
               }

               Player editor = (Player)sender;
               String editName = args[1];
               if (!KitManager.get().kitExists(editName)) {
                  editor.sendMessage("§cKit not found! Use §e/smpkits list §cto see available kits.");
                  return true;
               }

               KitEditorGUI.openKitEditor(editor, editName);
               break;
            case "list":
               if (!sender.hasPermission("aegiscore.kit.list") && !sender.isOp()) {
                  sender.sendMessage("§cYou don't have permission to list kits!");
                  return true;
               }

               List<Kit> kits = KitManager.get().getKits();
               if (kits.isEmpty()) {
                  sender.sendMessage("§7No kits have been created yet.");
               } else {
                  sender.sendMessage("§6=== Available Kits (" + kits.size() + ") ===");

                  for(Kit kit : kits) {
                     String status = "§e" + kit.getName();
                     if (kit.isFirstJoin()) {
                        status = status + " §a[First Join]";
                     }

                     if (kit.isOneTimeUse()) {
                        status = status + " §c[One Time]";
                     }

                     if (kit.getCooldown() > 0) {
                        status = status + " §7[Cooldown: " + this.formatTime(kit.getCooldown()) + "]";
                     }

                     sender.sendMessage(status);
                  }
               }
               break;
            case "delete":
            case "remove":
               if (!sender.hasPermission("aegiscore.kit.edit") && !sender.isOp()) {
                  sender.sendMessage("§cYou don't have permission to delete kits!");
                  return true;
               }

               if (args.length < 2) {
                  sender.sendMessage("§cUsage: /smpkits delete <name>");
                  return true;
               }

               String deleteName = args[1];
               if (!KitManager.get().kitExists(deleteName)) {
                  sender.sendMessage("§cKit not found!");
                  return true;
               }

               KitManager.get().deleteKit(deleteName);
               sender.sendMessage("§cKit '" + deleteName + "' has been deleted!");
               break;
            case "reload":
               if (!sender.hasPermission("aegiscore.kit.edit") && !sender.isOp()) {
                  sender.sendMessage("§cYou don't have permission to reload kits!");
                  return true;
               }

               KitManager.get().saveKits();
               sender.sendMessage("§aKits have been saved!");
               break;
            default:
               sender.sendMessage("§cUnknown subcommand. Use: create, claim, view, edit, list, delete");
               sender.sendMessage("§cType §e/smpkits §cfor help");
         }

         return true;
      }
   }

   private String formatTime(int seconds) {
      if (seconds < 60) {
         return seconds + "s";
      } else if (seconds < 3600) {
         return seconds / 60 + "m";
      } else {
         return seconds < 86400 ? seconds / 3600 + "h" : seconds / 86400 + "d";
      }
   }

   public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
      List<String> completions = new ArrayList();
      if (args.length == 1) {
         List<String> subCommands = new ArrayList();
         subCommands.add("create");
         subCommands.add("claim");
         subCommands.add("view");
         subCommands.add("edit");
         subCommands.add("list");
         subCommands.add("delete");
         subCommands.add("reload");

         for(String sub : subCommands) {
            if (sub.startsWith(args[0].toLowerCase())) {
               completions.add(sub);
            }
         }
      } else if (args.length == 2 && (args[0].equalsIgnoreCase("claim") || args[0].equalsIgnoreCase("edit") || args[0].equalsIgnoreCase("delete"))) {
         for(Kit kit : KitManager.get().getKits()) {
            if (kit.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
               completions.add(kit.getName());
            }
         }
      }

      return completions;
   }
}
