package com.peakglow;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class GlowTask extends BukkitRunnable {

    private final PeakGlow plugin;
    private final Player player;
    private final ChatColor[] colors;
    private int index = 0;

    public GlowTask(PeakGlow plugin, Player player, ChatColor[] colors) {
        this.plugin = plugin;
        this.player = player;
        this.colors = colors;
    }

    @Override
    public void run() {
        if (!player.isOnline()) {
            this.cancel();
            plugin.removePlayerGlow(player);
            return;
        }

        ChatColor color = colors[index];
        plugin.setPlayerGlow(player, color);

        index++;
        if (index >= colors.length) {
            index = 0;
        }
    }
}
