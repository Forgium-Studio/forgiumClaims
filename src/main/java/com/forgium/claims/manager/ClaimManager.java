package com.forgium.claims.manager;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.Claim;
import com.forgium.claims.util.ChunkUtil;
import org.bukkit.Chunk;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClaimManager {
    private final ForgiumClaims plugin;
    // World UUID -> (Packed Chunk Coords -> Claim)
    private final Map<UUID, Map<Long, Claim>> claims = new ConcurrentHashMap<>();

    public ClaimManager(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    public void addClaim(Claim claim) {
        claims.computeIfAbsent(claim.getWorldId(), k -> new ConcurrentHashMap<>())
              .put(ChunkUtil.pack(claim.getX(), claim.getZ()), claim);
        plugin.getDatabaseManager().saveClaim(claim);
    }

    public void removeClaim(UUID worldId, int x, int z) {
        Map<Long, Claim> worldClaims = claims.get(worldId);
        if (worldClaims != null) {
            worldClaims.remove(ChunkUtil.pack(x, z));
        }
        plugin.getDatabaseManager().deleteClaim(worldId, x, z);
    }

    public Claim getClaim(UUID worldId, int x, int z) {
        Map<Long, Claim> worldClaims = claims.get(worldId);
        if (worldClaims == null) return null;
        return worldClaims.get(ChunkUtil.pack(x, z));
    }

    public Claim getClaim(Chunk chunk) {
        return getClaim(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ());
    }

    public boolean isClaimed(Chunk chunk) {
        return getClaim(chunk) != null;
    }

    public int getTeamClaimCount(int teamId) {
        int count = 0;
        for (Map<Long, Claim> worldClaims : claims.values()) {
            for (Claim claim : worldClaims.values()) {
                if (claim.getTeamId() == teamId) {
                    count++;
                }
            }
        }
        return count;
    }

    public void loadClaims() {
        plugin.getDatabaseManager().loadAllClaims().thenAccept(loadedClaims -> {
            for (Claim claim : loadedClaims) {
                claims.computeIfAbsent(claim.getWorldId(), k -> new ConcurrentHashMap<>())
                      .put(ChunkUtil.pack(claim.getX(), claim.getZ()), claim);
            }
            plugin.getLogger().info("Loaded " + loadedClaims.size() + " claims from database.");
        });
    }
}
