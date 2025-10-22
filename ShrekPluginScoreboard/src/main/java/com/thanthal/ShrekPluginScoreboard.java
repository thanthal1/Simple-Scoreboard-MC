package com.thanthal;


import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public class ShrekPluginScoreboard extends JavaPlugin {

    private Economy econ;

    @Override
    public void onEnable() {
        // Vault economy hookup
        if (getServer().getServicesManager().getRegistration(Economy.class) == null) {
            getLogger().warning("Vault or economy plugin not found! Disabling BalanceSidebar.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        econ = getServer().getServicesManager().getRegistration(Economy.class).getProvider();

        // Schedule repeating task to update scoreboard every second
        Bukkit.getScheduler().runTaskTimer(this, this::updateScoreboards, 0L, 20L);

        getLogger().info("BalanceSidebar enabled!");
    }

    private void updateScoreboards() {
        int onlineCount = Bukkit.getOnlinePlayers().size();
        for (Player player : Bukkit.getOnlinePlayers()) {

            // Create scoreboard for each player
            ScoreboardManager manager = Bukkit.getScoreboardManager();
            Scoreboard board = manager.getNewScoreboard();
            Objective obj = board.registerNewObjective("stats", "dummy", ChatColor.GOLD + "◆ Server Stats ◆");
            obj.setDisplaySlot(DisplaySlot.SIDEBAR);

            // Lines (scores determine order from top to bottom)
            obj.getScore(ChatColor.GRAY + "Players: " + ChatColor.GREEN + onlineCount + "/20").setScore(3);
            obj.getScore(ChatColor.GRAY + "Balance: " + ChatColor.GREEN + (int)econ.getBalance(player)).setScore(2);
            obj.getScore(ChatColor.GRAY + "You: " + ChatColor.YELLOW + player.getName()).setScore(1);
            obj.getScore(ChatColor.DARK_GRAY + "◆◆◆◆◆◆◆◆◆◆").setScore(0); // bottom border

            // Assign scoreboard to player
            player.setScoreboard(board);
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("BalanceSidebar disabled!");
    }
}
