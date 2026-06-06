package com.forgium.claims.manager;

import com.forgium.claims.ForgiumClaims;
import com.forgium.claims.model.War;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WarManager {
    private final ForgiumClaims plugin;
    // pairId -> War
    private final Map<Integer, War> wars = new ConcurrentHashMap<>();

    public WarManager(ForgiumClaims plugin) {
        this.plugin = plugin;
    }

    public void requestWar(int attackerId, int defenderId, String conditions) {
        int pairId = attackerId ^ defenderId;
        War war = new War(-1, attackerId, defenderId, LocalDateTime.now().plusHours(2), conditions, War.Status.REQUESTED);
        wars.put(pairId, war);
    }

    public void acceptWar(int teamId1, int teamId2) {
        War war = wars.get(teamId1 ^ teamId2);
        if (war != null && war.getStatus() == War.Status.REQUESTED) {
            war.setStatus(War.Status.SCHEDULED);
        }
    }

    public War getWar(int teamId1, int teamId2) {
        return wars.get(teamId1 ^ teamId2);
    }

    public Map<Integer, War> getWars() {
        return wars;
    }

    public void startCheckTask() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            LocalDateTime now = LocalDateTime.now();
            for (War war : wars.values()) {
                if (war.getStatus() == War.Status.SCHEDULED && now.isAfter(war.getStartTime())) {
                    war.setStatus(War.Status.ACTIVE);
                    plugin.getServer().broadcastMessage("§6[GUERRE] §cLa guerre est désormais ACTIVE !");
                }
            }
        }, 200L, 200L);
    }
}
