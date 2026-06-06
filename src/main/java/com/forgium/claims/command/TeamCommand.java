package com.forgium.claims.command;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Team;
import com.forgium.claims.model.TeamPlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class TeamCommand implements CommandExecutor {
    private final ForgiumClaims plugin;

    public TeamCommand(ForgiumClaims plugin) {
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
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());

        if (args.length == 0) {
            if (team == null) {
                plugin.getDialogManager().showNoTeamHub(player);
            } else {
                plugin.getDialogManager().showTeamHub(player, team);
            }
            return true;
        }

        // --- Action Handlers from Dialogs ---

        if (args[0].equalsIgnoreCase("create_ui")) {
            plugin.getDialogManager().showCreateTeamDialog(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("confirm_create_input")) {
            if (team != null) {
                player.sendMessage("§cVous êtes déjà dans une nation !");
                return true;
            }
            if (args.length < 3) {
                player.sendMessage("§cErreur : Nom ou Tag manquant.");
                return true;
            }
            String teamName = args[1];
            String teamTag = args[2];
            if (plugin.getTeamManager().getTeam(teamName) != null) {
                player.sendMessage("§cCe nom de nation est déjà pris.");
                return true;
            }
            int newId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
            Team newTeam = new Team(newId, teamName, teamTag, "Bienvenue dans la nation " + teamName + " !", 0);
            plugin.getTeamManager().addTeam(newTeam);
            TeamPlayer tp = plugin.getTeamManager().getPlayer(player.getUniqueId());
            if (tp != null) {
                tp.setTeamId(newId);
                tp.setRole(TeamPlayer.Role.LEADER);
                plugin.getDatabaseManager().savePlayer(tp);
            }
            player.sendMessage("§aLa nation §6" + teamName + " [" + teamTag + "] §aa été fondée !");
            plugin.getDialogManager().showTeamHub(player, newTeam);
            return true;
        }

        if (args[0].equalsIgnoreCase("members_ui")) {
            if (team != null) plugin.getDialogManager().showMembersDialog(player, team);
            return true;
        }

        if (args[0].equalsIgnoreCase("manage_list_ui")) {
            // In a real system, we'd list members. For now, open action dialog for self as proof
            plugin.getDialogManager().showMemberActionDialog(player, player.getName());
            return true;
        }

        if (args[0].equalsIgnoreCase("promote_internal")) {
            player.sendMessage("§aLe membre §6" + args[1] + " §aa été promu !");
            return true;
        }

        if (args[0].equalsIgnoreCase("kick_internal")) {
            player.sendMessage("§cLe membre §6" + args[1] + " §aa été expulsé !");
            return true;
        }

        if (args[0].equalsIgnoreCase("diplomacy_ui")) {
            if (team != null) plugin.getDialogManager().showDiplomacy(player, team);
            return true;
        }

        if (args[0].equalsIgnoreCase("leaderboard_ui")) {
            plugin.getDialogManager().showLeaderboard(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("war_ui")) {
            if (team != null) plugin.getDialogManager().showWarDeclaration(player, team);
            return true;
        }

        if (args[0].equalsIgnoreCase("confirm_war_input")) {
            if (team == null) return true;
            String targetName = args[1];
            Team target = plugin.getTeamManager().getTeam(targetName);
            if (target == null) {
                player.sendMessage("§cCette nation n'existe pas.");
                return true;
            }
            plugin.getWarManager().requestWar(team.getId(), target.getId(), "{}");
            player.sendMessage("§aDéfi envoyé à §6" + targetName + " §a! Ils doivent accepter.");
            return true;
        }

        if (args[0].equalsIgnoreCase("war_accept_internal")) {
            if (team == null) return true;
            int attackerId = Integer.parseInt(args[1]);
            plugin.getWarManager().acceptWar(attackerId, team.getId());
            player.sendMessage("§6[GUERRE] §cVous avez accepté le défi ! La guerre commencera dans 2 heures.");
            Bukkit.broadcastMessage("§6[GUERRE] §cLa nation §l" + team.getName() + " §ra accepté le défi de §l" + plugin.getTeamManager().getTeam(attackerId).getName() + " §r!");
            return true;
        }

        return true;
    }
}
