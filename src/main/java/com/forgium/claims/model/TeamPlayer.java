package com.forgium.claims.model;

import java.util.UUID;

public class TeamPlayer {
    private final UUID uuid;
    private int teamId;
    private Role role;
    private double power;
    private double maxPower;

    public TeamPlayer(UUID uuid, int teamId, Role role, double power, double maxPower) {
        this.uuid = uuid;
        this.teamId = teamId;
        this.role = role;
        this.power = power;
        this.maxPower = maxPower;
    }

    public UUID getUuid() { return uuid; }
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public double getPower() { return power; }
    public void setPower(double power) { this.power = power; }
    public double getMaxPower() { return maxPower; }
    public void setMaxPower(double maxPower) { this.maxPower = maxPower; }

    public enum Role {
        LEADER,
        OFFICER,
        MEMBER,
        NONE
    }
}
