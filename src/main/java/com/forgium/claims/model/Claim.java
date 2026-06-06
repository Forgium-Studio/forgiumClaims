package com.forgium.claims.model;

import java.util.UUID;

public class Claim {
    private final UUID worldId;
    private final int x;
    private final int z;
    private final int teamId;

    public Claim(UUID worldId, int x, int z, int teamId) {
        this.worldId = worldId;
        this.x = x;
        this.z = z;
        this.teamId = teamId;
    }

    public UUID getWorldId() { return worldId; }
    public int getX() { return x; }
    public int getZ() { return z; }
    public int getTeamId() { return teamId; }
}
