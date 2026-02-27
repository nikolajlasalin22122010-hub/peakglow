package com.peakglow;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class GlowCommand implements CommandExecutor {

    private final PeakGlow plugin;
    private final Map<String, ChatColor> staticColors = new HashMap<>();
    private final Map<String, ChatColor[]> animations = new HashMap<>();

    public GlowCommand(PeakGlow plugin) {
        this.plugin = plugin;
        
        // Static colors
        staticColors.put("синий", ChatColor.BLUE);
        staticColors.put("красный", ChatColor.RED);
        staticColors.put("белый", ChatColor.WHITE);
        staticColors.put("черный", ChatColor.BLACK);
        staticColors.put("зеленый", ChatColor.GREEN);
        staticColors.put("оранжевый", ChatColor.GOLD);
        staticColors.put("желтый", ChatColor.YELLOW);
        staticColors.put("фиолетовый", ChatColor.DARK_PURPLE);
        staticColors.put("розовый", ChatColor.LIGHT_PURPLE);
        
        // Animations
        animations.put("радуга", new ChatColor[]{ChatColor.RED, ChatColor.GOLD, ChatColor.YELLOW, ChatColor.GREEN, ChatColor.AQUA, ChatColor.BLUE, ChatColor.LIGHT_PURPLE});
        animations.put("рождество", new ChatColor[]{ChatColor.WHITE, ChatColor.RED});
        animations.put("пасха", new ChatColor[]{ChatColor.LIGHT_PURPLE, ChatColor.DARK_PURPLE});
        animations.put("весна", new ChatColor[]{ChatColor.WHITE, ChatColor.GREEN});
        animations.put("осень", new ChatColor[]{ChatColor.GOLD, ChatColor.YELLOW});
        animations.put("лето", new ChatColor[]{ChatColor.BLUE, ChatColor.GREEN});
        
        // Brown is not available in standard ChatColor, using GOLD (orange-ish) as fallback.
        animations.put("зима", new ChatColor[]{ChatColor.WHITE, ChatColor.GOLD}); 
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только игроки могут использовать эту команду.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("peakglow.use")) {
            player.sendMessage(ChatColor.RED + "У вас нет прав на использование этой команды.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /glow <цвет/анимация/off>");
            return true;
        }

        String arg = args[0].toLowerCase();

        if (arg.equals("off") || arg.equals("выкл")) {
            plugin.removePlayerGlow(player);
            player.sendMessage(ChatColor.GREEN + "Подсветка выключена.");
            return true;
        }

        if (staticColors.containsKey(arg)) {
            if (!player.hasPermission("peakglow.color." + arg) && !player.hasPermission("peakglow.color.*")) {
                player.sendMessage(ChatColor.RED + "У вас нет прав на этот цвет.");
                return true;
            }
            plugin.removePlayerGlow(player);
            plugin.setPlayerGlow(player, staticColors.get(arg));
            player.sendMessage(ChatColor.GREEN + "Включена подсветка: " + arg);
            return true;
        }

        if (animations.containsKey(arg)) {
            if (!player.hasPermission("peakglow.anim." + arg) && !player.hasPermission("peakglow.anim.*")) {
                player.sendMessage(ChatColor.RED + "У вас нет прав на эту анимацию.");
                return true;
            }
            plugin.startAnimation(player, animations.get(arg));
            player.sendMessage(ChatColor.GREEN + "Включена анимация: " + arg);
            return true;
        }

        player.sendMessage(ChatColor.RED + "Неизвестный цвет или анимация.");
        return true;
    }
}
