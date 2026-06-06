package com.forgium.claims.manager;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Claim;
import com.forgium.claims.model.Team;
import com.forgium.claims.model.TeamPlayer;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class DatabaseManager {
    private final ForgiumClaims plugin;
    private Connection connection;

    public DatabaseManager(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    public boolean init() {
        try {
            File dataFolder = new File(plugin.getDataFolder(), "nations.db");
            if (!dataFolder.getParentFile().exists()) dataFolder.getParentFile().mkdirs();
            
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dataFolder);
            
            createTables();
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Could not initialize SQLite database", e);
            return false;
        }
    }

    private synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            init();
        }
        return connection;
    }

    private void createTables() {
        try (Statement s = getConnection().createStatement()) {
            // Teams table
            s.execute("CREATE TABLE IF NOT EXISTS teams (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE, " +
                    "tag TEXT NOT NULL UNIQUE, " +
                    "description TEXT, " +
                    "glory BIGINT DEFAULT 0)");

            // Players table
            s.execute("CREATE TABLE IF NOT EXISTS players (" +
                    "uuid TEXT PRIMARY KEY, " +
                    "team_id INTEGER, " +
                    "role TEXT, " +
                    "power DOUBLE DEFAULT 10.0, " +
                    "max_power DOUBLE DEFAULT 10.0, " +
                    "FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE SET NULL)");

            // Claims table
            s.execute("CREATE TABLE IF NOT EXISTS claims (" +
                    "world_uuid TEXT NOT NULL, " +
                    "chunk_x INTEGER NOT NULL, " +
                    "chunk_z INTEGER NOT NULL, " +
                    "team_id INTEGER NOT NULL, " +
                    "PRIMARY KEY (world_uuid, chunk_x, chunk_z), " +
                    "FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE)");

            // Diplomacy table
            s.execute("CREATE TABLE IF NOT EXISTS diplomacy (" +
                    "team_id_1 INTEGER NOT NULL, " +
                    "team_id_2 INTEGER NOT NULL, " +
                    "relation_type TEXT NOT NULL, " +
                    "PRIMARY KEY (team_id_1, team_id_2), " +
                    "FOREIGN KEY (team_id_1) REFERENCES teams(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (team_id_2) REFERENCES teams(id) ON DELETE CASCADE)");

            // Wars table
            s.execute("CREATE TABLE IF NOT EXISTS wars (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "attacker_id INTEGER NOT NULL, " +
                    "defender_id INTEGER NOT NULL, " +
                    "start_time TEXT NOT NULL, " +
                    "conditions_json TEXT, " +
                    "status TEXT NOT NULL, " +
                    "FOREIGN KEY (attacker_id) REFERENCES teams(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (defender_id) REFERENCES teams(id) ON DELETE CASCADE)");

        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not create SQLite tables", e);
        }
    }

    public CompletableFuture<List<Claim>> loadAllClaims() {
        return CompletableFuture.supplyAsync(() -> {
            List<Claim> claims = new ArrayList<>();
            try (Statement s = getConnection().createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM claims")) {
                while (rs.next()) {
                    claims.add(new Claim(
                            UUID.fromString(rs.getString("world_uuid")),
                            rs.getInt("chunk_x"),
                            rs.getInt("chunk_z"),
                            rs.getInt("team_id")
                    ));
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error loading claims", e);
            }
            return claims;
        });
    }

    public CompletableFuture<List<Team>> loadAllTeams() {
        return CompletableFuture.supplyAsync(() -> {
            List<Team> teams = new ArrayList<>();
            try (Statement s = getConnection().createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM teams")) {
                while (rs.next()) {
                    teams.add(new Team(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("tag"),
                            rs.getString("description"),
                            rs.getLong("glory")
                    ));
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error loading teams", e);
            }
            return teams;
        });
    }

    public CompletableFuture<List<TeamPlayer>> loadAllPlayers() {
        return CompletableFuture.supplyAsync(() -> {
            List<TeamPlayer> players = new ArrayList<>();
            try (Statement s = getConnection().createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM players")) {
                while (rs.next()) {
                    int teamId = rs.getInt("team_id");
                    if (rs.wasNull()) teamId = -1;
                    
                    players.add(new TeamPlayer(
                            UUID.fromString(rs.getString("uuid")),
                            teamId,
                            TeamPlayer.Role.valueOf(rs.getString("role")),
                            rs.getDouble("power"),
                            rs.getDouble("max_power")
                    ));
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error loading players", e);
            }
            return players;
        });
    }

    public void saveRelation(int teamId1, int teamId2, TeamManager.RelationType type) {
        CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT OR REPLACE INTO diplomacy (team_id_1, team_id_2, relation_type) VALUES (?, ?, ?)")) {
                ps.setInt(1, Math.min(teamId1, teamId2));
                ps.setInt(2, Math.max(teamId1, teamId2));
                ps.setString(3, type.name());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error saving relation", e);
            }
        });
    }

    public CompletableFuture<List<RelationData>> loadAllRelations() {
        return CompletableFuture.supplyAsync(() -> {
            List<RelationData> list = new ArrayList<>();
            try (Statement s = getConnection().createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM diplomacy")) {
                while (rs.next()) {
                    list.add(new RelationData(
                            rs.getInt("team_id_1"),
                            rs.getInt("team_id_2"),
                            TeamManager.RelationType.valueOf(rs.getString("relation_type"))
                    ));
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error loading relations", e);
            }
            return list;
        });
    }

    public static class RelationData {
        public final int t1, t2;
        public final TeamManager.RelationType type;
        public RelationData(int t1, int t2, TeamManager.RelationType type) {
            this.t1 = t1; this.t2 = t2; this.type = type;
        }
    }

    public void saveTeam(Team team) {
        CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT OR REPLACE INTO teams (id, name, tag, description, glory) VALUES (?, ?, ?, ?, ?)")) {
                ps.setInt(1, team.getId());
                ps.setString(2, team.getName());
                ps.setString(3, team.getTag());
                ps.setString(4, team.getDescription());
                ps.setLong(5, team.getGlory());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error saving team", e);
            }
        });
    }

    public void deleteTeam(int teamId) {
        CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(
                    "DELETE FROM teams WHERE id = ?")) {
                ps.setInt(1, teamId);
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error deleting team", e);
            }
        });
    }

    public void saveClaim(Claim claim) {
        CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT OR REPLACE INTO claims (world_uuid, chunk_x, chunk_z, team_id) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, claim.getWorldId().toString());
                ps.setInt(2, claim.getX());
                ps.setInt(3, claim.getZ());
                ps.setInt(4, claim.getTeamId());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error saving claim", e);
            }
        });
    }

    public void savePlayer(TeamPlayer tp) {
        CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT OR REPLACE INTO players (uuid, team_id, role, power, max_power) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, tp.getUuid().toString());
                if (tp.getTeamId() == -1) {
                    ps.setNull(2, Types.INTEGER);
                } else {
                    ps.setInt(2, tp.getTeamId());
                }
                ps.setString(3, tp.getRole().name());
                ps.setDouble(4, tp.getPower());
                ps.setDouble(5, tp.getMaxPower());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error saving player", e);
            }
        });
    }

    public void deleteClaim(UUID worldId, int x, int z) {
        CompletableFuture.runAsync(() -> {
            try (PreparedStatement ps = getConnection().prepareStatement(
                    "DELETE FROM claims WHERE world_uuid = ? AND chunk_x = ? AND chunk_z = ?")) {
                ps.setString(1, worldId.toString());
                ps.setInt(2, x);
                ps.setInt(3, z);
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error deleting claim", e);
            }
        });
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error closing database connection", e);
        }
    }
}
