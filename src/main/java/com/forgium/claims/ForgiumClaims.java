package com.forgium.claims;

import com.forgium.claims.command.ClaimCommand;
import com.forgium.claims.command.TeamCommand;
import com.forgium.claims.listener.BlockListener;
import com.forgium.claims.listener.PlayerListener;
import com.forgium.claims.manager.*;
import org.bukkit.plugin.java.JavaPlugin;

public class ForgiumClaims extends JavaPlugin {
    private DatabaseManager databaseManager;
    private ClaimManager claimManager;
    private DialogManager dialogManager;
    private TeamManager teamManager;
    private WarManager warManager;
    private boolean ready = false;

    @Override
    public void onEnable() {
        // Initialize Managers
        databaseManager = new DatabaseManager(this);
        claimManager = new ClaimManager(this);
        teamManager = new TeamManager(this);
        dialogManager = new DialogManager(this);
        warManager = new WarManager(this);

        // Register Commands (always, to avoid Unknown Command)
        getCommand("claim").setExecutor(new ClaimCommand(this));
        getCommand("team").setExecutor(new TeamCommand(this));

        // Initialize Database
        if (!databaseManager.init()) {
            getLogger().severe("Erreur fatale : Impossible de se connecter à la base de données MySQL.");
            getLogger().severe("Veuillez configurer config.yml et redémarrer.");
            return;
        }

        // Load Data
        teamManager.loadData();
        claimManager.loadClaims();
        warManager.startCheckTask();

        // Register Listeners
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        ready = true;
        getLogger().info("ForgiumNations v26.1.2 has been enabled!");

        // Power Regeneration Task
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            if (!ready) return;
            for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
                com.forgium.claims.model.TeamPlayer tp = teamManager.getPlayer(player.getUniqueId());
                if (tp != null && tp.getPower() < tp.getMaxPower()) {
                    tp.setPower(Math.min(tp.getMaxPower(), tp.getPower() + 0.2));
                    databaseManager.savePlayer(tp);
                }
            }
        }, 1200L, 1200L);
    }

    public boolean isReady() { return ready; }
    public TeamManager getTeamManager() { return teamManager; }
    public WarManager getWarManager() { return warManager; }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("ForgiumClaims has been disabled.");
    }

    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public ClaimManager getClaimManager() { return claimManager; }
    public DialogManager getDialogManager() { return dialogManager; }
}
