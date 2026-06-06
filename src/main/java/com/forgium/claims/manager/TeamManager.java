package com.forgium.claims.manager;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Team;
import com.forgium.claims.model.TeamPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TeamManager {
    private final ForgiumClaims plugin;
    private final Map<Integer, Team> teams = new ConcurrentHashMap<>();
    private final Map<UUID, TeamPlayer> players = new ConcurrentHashMap<>();
    // teamId1 -> (teamId2 -> RelationType)
    private final Map<Integer, Map<Integer, RelationType>> relations = new ConcurrentHashMap<>();

    public TeamManager(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    public enum RelationType {
        ALLY,
        ENEMY,
        NEUTRAL
    }

    public void setRelation(int teamId1, int teamId2, RelationType type) {
        relations.computeIfAbsent(teamId1, k -> new ConcurrentHashMap<>()).put(teamId2, type);
        relations.computeIfAbsent(teamId2, k -> new ConcurrentHashMap<>()).put(teamId1, type);
        plugin.getDatabaseManager().saveRelation(teamId1, teamId2, type);
    }

    public RelationType getRelation(int teamId1, int teamId2) {
        if (teamId1 == teamId2) return RelationType.ALLY; // Teammates are allies
        Map<Integer, RelationType> teamRelations = relations.get(teamId1);
        if (teamRelations == null) return RelationType.NEUTRAL;
        return teamRelations.getOrDefault(teamId2, RelationType.NEUTRAL);
    }

    public void addTeam(Team team) {
        teams.put(team.getId(), team);
        plugin.getDatabaseManager().saveTeam(team);
    }

    public void removeTeam(int teamId) {
        teams.remove(teamId);
        plugin.getDatabaseManager().deleteTeam(teamId);
    }

    public Team getTeam(int teamId) {
        return teams.get(teamId);
    }

    public Team getTeam(String name) {
        return teams.values().stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public void addPlayer(TeamPlayer player) {
        players.put(player.getUuid(), player);
    }

    public TeamPlayer getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public Team getPlayerTeam(UUID uuid) {
        TeamPlayer tp = getPlayer(uuid);
        if (tp == null || tp.getTeamId() == -1) return null;
        return getTeam(tp.getTeamId());
    }

    public double getTeamPower(int teamId) {
        return players.values().stream()
                .filter(tp -> tp.getTeamId() == teamId)
                .mapToDouble(TeamPlayer::getPower)
                .sum();
    }

    public int getTeamClaimCount(int teamId) {
        return plugin.getClaimManager().getTeamClaimCount(teamId);
    }

    public Map<Integer, Team> getTeams() {
        return teams;
    }

    public List<Team> getTopTeams(int limit) {
        return teams.values().stream()
                .sorted((t1, t2) -> Long.compare(t2.getGlory(), t1.getGlory()))
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }

    public void loadData() {
        plugin.getDatabaseManager().loadAllTeams().thenAccept(loadedTeams -> {
            for (Team team : loadedTeams) {
                teams.put(team.getId(), team);
            }
            plugin.getLogger().info("Loaded " + loadedTeams.size() + " teams from database.");
        });

        plugin.getDatabaseManager().loadAllPlayers().thenAccept(loadedPlayers -> {
            for (TeamPlayer player : loadedPlayers) {
                players.put(player.getUuid(), player);
            }
            plugin.getLogger().info("Loaded " + loadedPlayers.size() + " players from database.");
        });

        plugin.getDatabaseManager().loadAllRelations().thenAccept(loadedRelations -> {
            for (DatabaseManager.RelationData data : loadedRelations) {
                relations.computeIfAbsent(data.t1, k -> new ConcurrentHashMap<>()).put(data.t2, data.type);
                relations.computeIfAbsent(data.t2, k -> new ConcurrentHashMap<>()).put(data.t1, data.type);
            }
            plugin.getLogger().info("Loaded " + loadedRelations.size() + " relations from database.");
        });
    }
}
