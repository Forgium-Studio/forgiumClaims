package com.forgium.claims.listener;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Claim;
import com.forgium.claims.model.Team;
import org.bukkit.Chunk;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockListener implements Listener {
    private final ForgiumClaims plugin;

    public BlockListener(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!canModify(event.getPlayer(), event.getBlock().getChunk())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cCe terrain est protégé par une nation !");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!canModify(event.getPlayer(), event.getBlock().getChunk())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cCe terrain est protégé par une nation !");
        }
    }

    private boolean canModify(org.bukkit.entity.Player player, Chunk chunk) {
        Claim claim = plugin.getClaimManager().getClaim(chunk);
        if (claim == null) return true; // Land is wild
        
        Team playerTeam = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (playerTeam == null) return false;

        return claim.getTeamId() == playerTeam.getId();
    }
}
