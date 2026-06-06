package com.forgium.claims.listener;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.manager.TeamManager;
import com.forgium.claims.model.TeamPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.UUID;

public class PlayerListener implements Listener {
    private final ForgiumClaims plugin;

    public PlayerListener(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (plugin.getTeamManager().getPlayer(uuid) == null) {
            // Create a new player entry with no team
            TeamPlayer tp = new TeamPlayer(uuid, -1, TeamPlayer.Role.NONE, 10.0, 10.0);
            plugin.getTeamManager().addPlayer(tp);
            plugin.getDatabaseManager().savePlayer(tp);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        UUID uuid = event.getEntity().getUniqueId();
        TeamPlayer tp = plugin.getTeamManager().getPlayer(uuid);
        if (tp != null) {
            double currentPower = tp.getPower();
            // Lose 2 power on death, minimum 0
            tp.setPower(Math.max(0, currentPower - 2.0));
            plugin.getDatabaseManager().savePlayer(tp);
            event.getEntity().sendMessage("§cVous avez perdu 2.0 de Power en mourant.");
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Player victim = (Player) event.getEntity();
            Player attacker = (Player) event.getDamager();

            TeamPlayer victimTP = plugin.getTeamManager().getPlayer(victim.getUniqueId());
            TeamPlayer attackerTP = plugin.getTeamManager().getPlayer(attacker.getUniqueId());

            if (victimTP != null && attackerTP != null && victimTP.getTeamId() != -1 && attackerTP.getTeamId() != -1) {
                TeamManager.RelationType rel = plugin.getTeamManager().getRelation(victimTP.getTeamId(), attackerTP.getTeamId());
                if (rel == TeamManager.RelationType.ALLY) {
                    event.setCancelled(true);
                    attacker.sendMessage("§cVous ne pouvez pas attaquer vos alliés !");
                }
            }
        }
    }
}
