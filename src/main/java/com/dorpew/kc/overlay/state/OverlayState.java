package com.dorpew.kc.overlay.state;

import com.dorpew.kc.overlay.config.Config;
import com.dorpew.kc.overlay.data.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class OverlayState {

    public static final OverlayState INSTANCE = new OverlayState();

    public final List<Player> players = new ArrayList<Player>();

    public volatile boolean loading;
    public volatile int waitSeconds;
    public volatile long ratesFullTime;
    public volatile String lastError;

    private OverlayState() {
    }

    public void clearPlayers() {
        players.clear();
    }

    public static boolean isBotName(String name) {
        if (name == null) return true;
        String clean = name.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (clean.isEmpty()) return true;
        return clean.startsWith("bot") || clean.endsWith("bot") || clean.matches(".*bot\\d+.*");
    }

    public void addPlayer(Player player) {
        if (player == null) return;
        if (player.isNicked) return;
        if (Config.get().isIgnored(player.username)) return;
        for (Player existing : players) {
            if (existing.username.equalsIgnoreCase(player.username)) return;
        }
        players.add(player);
        sortPlayers();
    }

    public void removePlayer(String username) {
        if (username == null) return;
        players.removeIf(player -> player.username.equalsIgnoreCase(username));
    }

    public void sortPlayers() {
        Collections.sort(players, new Comparator<Player>() {
            @Override
            public int compare(Player a, Player b) {
                return Integer.compare(b.stats.level, a.stats.level);
            }
        });
    }

    public List<Player> snapshot() {
        return new ArrayList<Player>(players);
    }

}
