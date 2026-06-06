package com.forgium.claims.model;

import java.time.LocalDateTime;

public class War {
    private final int id;
    private final int attackerId;
    private final int defenderId;
    private final LocalDateTime startTime;
    private String conditionsJson;
    private Status status;

    public War(int id, int attackerId, int defenderId, LocalDateTime startTime, String conditionsJson, Status status) {
        this.id = id;
        this.attackerId = attackerId;
        this.defenderId = defenderId;
        this.startTime = startTime;
        this.conditionsJson = conditionsJson;
        this.status = status;
    }

    public int getId() { return id; }
    public int getAttackerId() { return attackerId; }
    public int getDefenderId() { return defenderId; }
    public LocalDateTime getStartTime() { return startTime; }
    public String getConditionsJson() { return conditionsJson; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public enum Status {
        REQUESTED,
        SCHEDULED,
        ACTIVE,
        FINISHED,
        CANCELLED
    }
}
