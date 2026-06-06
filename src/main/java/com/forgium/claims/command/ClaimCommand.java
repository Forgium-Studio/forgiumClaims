package com.forgium.claims.command;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Claim;
import com.forgium.claims.model.Team;
import org.bukkit.Chunk;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ClaimCommand implements CommandExecutor {
    private final ForgiumClaims plugin;

    public ClaimCommand(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!plugin.isReady()) {
            sender.sendMessage("§cLe plugin n'est pas prêt car la base de données est déconnectée.");
            return true;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage("Seul un joueur peut utiliser cette commande.");
            return true;
        }

        Player player = (Player) sender;
        Chunk chunk = player.getLocation().getChunk();
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());

        if (args.length > 0 && args[0].equalsIgnoreCase("confirm")) {
            if (team == null) {
                player.sendMessage("§cVous devez d'abord créer ou rejoindre une nation !");
                return true;
            }

            double teamPower = plugin.getTeamManager().getTeamPower(team.getId());
            int claimCount = plugin.getTeamManager().getTeamClaimCount(team.getId());

            Claim existingClaim = plugin.getClaimManager().getClaim(chunk);
            if (existingClaim != null) {
                if (existingClaim.getTeamId() == team.getId()) {
                    player.sendMessage("§cCe terrain appartient déjà à votre nation.");
                    return true;
                }

                // Overclaiming logic
                double targetTeamPower = plugin.getTeamManager().getTeamPower(existingClaim.getTeamId());
                int targetClaimCount = plugin.getTeamManager().getTeamClaimCount(existingClaim.getTeamId());

                if (targetTeamPower < targetClaimCount) {
                    // Allowed to steal
                    plugin.getClaimManager().removeClaim(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ());
                    Claim newClaim = new Claim(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ(), team.getId());
                    plugin.getClaimManager().addClaim(newClaim);
                    player.sendMessage("§aVous avez overclaim ce terrain !");
                } else {
                    player.sendMessage("§cCette nation a assez de Power pour protéger ce terrain.");
                }
                return true;
            }

            if (teamPower <= claimCount) {
                player.sendMessage("§cVotre nation n'a pas assez de Power (Power: " + String.format("%.1f", teamPower) + ", Claims: " + claimCount + ")");
                return true;
            }
            
            Claim claim = new Claim(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ(), team.getId());
            plugin.getClaimManager().addClaim(claim);
            player.sendMessage("§aTerrain protégé avec succès !");
            return true;
        }

        Claim claim = plugin.getClaimManager().getClaim(chunk);
        if (claim == null) {
            plugin.getDialogManager().showClaimConfirm(player);
        } else {
            plugin.getDialogManager().showClaimInfo(player, claim);
        }

        return true;
    }
}
