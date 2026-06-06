package com.forgium.claims.manager;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Claim;
import com.forgium.claims.model.Team;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Advanced Manager for the 'Nations Glory' styled Dialog system.
 * Final implementation with exact 1.21.6 registry keys.
 */
public class DialogManager {
    private final ForgiumClaims plugin;

    public DialogManager(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    /**
     * Shows the initial hub for players without a team.
     */
    public void showNoTeamHub(Player player) {
        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"FORGIUM NATIONS\", \"color\": \"#FF5555\", \"bold\": true}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"Bienvenue sur le SMP.\\nFondez votre propre empire ou rejoignez une alliance existante pour dominer le monde.\"}]" +
                "}," +
                "\"actions\": [" +
                "  {\"label\": \"§6Créer une Nation\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team create_ui\"}}," +
                "  {\"label\": \"§bRejoindre\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team join_ui\"}}," +
                "  {\"label\": \"§7Classement\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team leaderboard_ui\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    /**
     * Shows the Creation Form with text inputs.
     * Uses 1.21.6 keys: minecraft:text and minecraft:dynamic/run_command.
     */
    public void showCreateTeamDialog(Player player) {
        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"Fonder une Nation\", \"color\": \"gold\"}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"Entrez les détails de votre future puissance :\"}]" +
                "}," +
                "\"inputs\": [" +
                "  {\"type\": \"minecraft:text\", \"key\": \"n_name\", \"label\": \"Nom de la Nation\", \"max_length\": 24}," +
                "  {\"type\": \"minecraft:text\", \"key\": \"n_tag\", \"label\": \"Tag (ex: FR)\", \"max_length\": 4}" +
                "]," +
                "\"actions\": [" +
                "  {\"label\": \"§a§l[ CONFIRMER LA CRÉATION ]\", \"action\": {\"type\": \"minecraft:dynamic/run_command\", \"command\": \"/team confirm_create_input $(n_name) $(n_tag)\"}}," +
                "  {\"label\": \"Retour\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    /**
     * Shows the main Nation Dashboard (Hub).
     */
    public void showTeamHub(Player player, Team team) {
        double power = plugin.getTeamManager().getTeamPower(team.getId());
        int claims = plugin.getTeamManager().getTeamClaimCount(team.getId());

        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"Nation: " + team.getName().toUpperCase() + "\", \"color\": \"#55FFFF\", \"bold\": true}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [" +
                "    {\"text\": \"Stats Actuelles:\\n\", \"color\": \"gray\", \"italic\": true}," +
                "    {\"text\": \"⭐ Gloire: " + team.getGlory() + "\\n\", \"color\": \"gold\"}," +
                "    {\"text\": \"⚡ Power: " + String.format("%.1f", power) + " / \"}," +
                "    {\"text\": \"◈ Claims: " + claims + "\\n\", \"color\": \"green\"}," +
                "    {\"text\": \"\\n" + team.getDescription() + "\"}" +
                "  ]" +
                "}," +
                "\"actions\": [" +
                "  {\"label\": \"§aDiplomatie\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team diplomacy_ui\"}}," +
                "  {\"label\": \"§cSalle de Guerre\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team war_ui\"}}," +
                "  {\"label\": \"§eMembres\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team members_ui\"}}," +
                "  {\"label\": \"§7Classement\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team leaderboard_ui\"}}," +
                "  {\"label\": \"§dParamètres\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team settings_ui\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    public void showLeaderboard(Player player) {
        StringBuilder content = new StringBuilder("§6§lCLASSEMENT MONDIAL\\n\\n");
        java.util.List<Team> top = plugin.getTeamManager().getTopTeams(5);
        for (int i = 0; i < top.size(); i++) {
            Team t = top.get(i);
            content.append("§e#").append(i + 1).append(" §f").append(t.getName())
                    .append(" §7(").append(t.getGlory()).append(" pt)\\n");
        }

        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"Leaderboard Gloire\", \"color\": \"gold\", \"bold\": true}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"" + content.toString() + "\"}]" +
                "}," +
                "\"actions\": [" +
                "  {\"label\": \"Retour\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    public void showMembersDialog(Player player, Team team) {
        StringBuilder content = new StringBuilder("§eListe des Citoyens:\\n\\n");
        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"Gestion des Membres\", \"color\": \"yellow\"}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"" + content.toString() + "\"}]" +
                "}," +
                "\"actions\": [" +
                "  {\"label\": \"§aRecruter\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team invite_ui\"}}," +
                "  {\"label\": \"§cAction Rapide\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team manage_list_ui\"}}," +
                "  {\"label\": \"Retour\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    public void showMemberActionDialog(Player player, String targetName) {
        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"Action: " + targetName + "\", \"color\": \"gold\"}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"Modifiez le statut de ce citoyen.\"}]" +
                "}," +
                "\"actions\": [" +
                "  {\"label\": \"§aPromouvoir\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team promote_internal " + targetName + "\"}}," +
                "  {\"label\": \"§cRétrograder\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team demote_internal " + targetName + "\"}}," +
                "  {\"label\": \"§4Expulser\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team kick_internal " + targetName + "\"}}," +
                "  {\"label\": \"Annuler\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team members_ui\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    public void showDiplomacy(Player player, Team team) {
        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"Relations Internationales\", \"color\": \"#55FF55\"}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"Gérez vos pactes de non-agression et vos alliances.\"}]" +
                "}," +
                "\"actions\": [" +
                "  {\"label\": \"§bDemander Alliance\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team ally_input_ui\"}}," +
                "  {\"label\": \"§cDéclarer Ennemi\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team enemy_input_ui\"}}," +
                "  {\"label\": \"Retour\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    public void showWarDeclaration(Player player, Team team) {
        java.util.Optional<com.forgium.claims.model.War> pending = plugin.getWarManager().getWars().values().stream()
                .filter(w -> w.getDefenderId() == team.getId() && w.getStatus() == com.forgium.claims.model.War.Status.REQUESTED)
                .findFirst();

        String bodyText = "Une guerre doit être déclarée 2 heures à l'avance.";
        String acceptButton = "";
        if (pending.isPresent()) {
            Team attacker = plugin.getTeamManager().getTeam(pending.get().getAttackerId());
            bodyText = "§c§lALERTE ! §rLa nation §6" + attacker.getName() + " §rvous défie !";
            acceptButton = "{\"label\": \"§a§l[ ACCEPTER LE DÉFI ]\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team war_accept_internal " + attacker.getId() + "\"}},";
        }

        String json = "{" +
                "\"type\": \"minecraft:multi_action\"," +
                "\"title\": {\"text\": \"SALLE DE GUERRE\", \"color\": \"red\", \"bold\": true}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"" + bodyText + "\"}]" +
                "}," +
                "\"inputs\": [" +
                "  {\"type\": \"minecraft:text\", \"key\": \"target\", \"label\": \"Attaquer une Nation\", \"max_length\": 24}" +
                "]," +
                "\"actions\": [" +
                acceptButton +
                "  {\"label\": \"§c§l[ DÉCLARER LE SIÈGE ]\", \"action\": {\"type\": \"minecraft:dynamic/run_command\", \"command\": \"/team confirm_war_input $(target)\"}}," +
                "  {\"label\": \"Retour\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/team\"}}" +
                "]" +
                "}";
        dispatch(player, json);
    }

    public void showClaimConfirm(Player player) {
        String json = "{" +
                "\"type\": \"minecraft:confirmation\"," +
                "\"title\": {\"text\": \"SÉCURISER LE TERRITOIRE\", \"color\": \"green\", \"bold\": true}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"Voulez-vous dépenser du Power pour protéger ce chunk ?\"}]" +
                "}," +
                "\"yes\": {" +
                "  \"label\": \"Confirmer\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/claim confirm\"}" +
                "}," +
                "\"no\": {" +
                "  \"label\": \"Annuler\", \"action\": {\"type\": \"minecraft:run_command\", \"command\": \"/dialog close\"}" +
                "}" +
                "}";
        dispatch(player, json);
    }

    public void showClaimInfo(Player player, Claim claim) {
        Team team = plugin.getTeamManager().getTeam(claim.getTeamId());
        String teamName = (team != null) ? team.getName() : "Inconnue";

        String json = "{" +
                "\"type\": \"minecraft:notice\"," +
                "\"title\": {\"text\": \"Données du Terrain\", \"color\": \"aqua\"}," +
                "\"body\": {" +
                "  \"type\": \"minecraft:plain_message\"," +
                "  \"contents\": [{\"text\": \"Ce territoire appartient à la nation §l" + teamName + "\\n§7Position: " + claim.getX() + ", " + claim.getZ() + "\"}]" +
                "}" +
                "}";
        dispatch(player, json);
    }

    private void dispatch(Player player, String json) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "dialog show " + player.getName() + " " + json);
    }
}
