package com.peakglow;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PeakGlow extends JavaPlugin {

    private Scoreboard scoreboard;
    private final Map<UUID, GlowTask> activeGlows = new HashMap<>();

    @Override
    public void onEnable() {
        scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        getCommand("glow").setExecutor(new GlowCommand(this));
        getLogger().info("PeakGlow enabled!");
    }

    @Override
    public void onDisable() {
        for (GlowTask task : activeGlows.values()) {
            task.cancel();
        }
        activeGlows.clear();
        getLogger().info("PeakGlow disabled!");
    }

    public void setPlayerGlow(Player player, ChatColor color) {
        removePlayerGlow(player);
        
        String teamName = "PG_" + color.name();
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
            team.setColor(color);
        }
        
        team.addEntry(player.getName());
        player.setGlowing(true);
    }

    public void removePlayerGlow(Player player) {
        player.setGlowing(false);
        Team team = scoreboard.getEntryTeam(player.getName());
        if (team != null && team.getName().startsWith("PG_")) {
            team.removeEntry(player.getName());
        }
        
        GlowTask task = activeGlows.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }

    public void startAnimation(Player player, ChatColor[] colors) {
        removePlayerGlow(player);
        GlowTask task = new GlowTask(this, player, colors);
        task.runTaskTimer(this, 0L, 10L); // 10 ticks = 0.5 seconds
        activeGlows.put(player.getUniqueId(), task);
    }
}
