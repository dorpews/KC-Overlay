package com.dorpew.kc.overlay.data;

import java.util.List;

public final class Colors {

    public static final int GRAY = 0xAAAAAA;
    public static final int WHITE = 0xFFFFFF;
    public static final int ORANGE = 0xFF8000;
    public static final int RED = 0xFF0000;
    public static final int PURPLE = 0xC800C8;

    private Colors() {
    }

    private static boolean marked(Player player, List<String> markedPlayers) {
        if (markedPlayers == null) return false;
        for (String name : markedPlayers) {
            if (name != null && name.trim().equalsIgnoreCase(player.username)) return true;
        }
        return false;
    }

    public static int ws(Player player, List<String> marked) {
        if (marked(player, marked)) return RED;
        int ws = player.stats.winstreak;
        if (ws < 5) return GRAY;
        if (ws < 10) return WHITE;
        if (ws < 20) return ORANGE;
        if (ws < 50) return RED;
        return PURPLE;
    }

    public static int wlr(Player player, List<String> marked) {
        if (marked(player, marked)) return RED;
        double wlr = player.stats.winrate;
        if (wlr < 1) return GRAY;
        if (wlr < 2) return WHITE;
        if (wlr < 3) return ORANGE;
        if (wlr < 5) return RED;
        return PURPLE;
    }

    public static int fkdr(Player player, List<String> marked) {
        if (marked(player, marked)) return RED;
        if (!player.stats.isBedwars()) return GRAY;
        double fkdr = player.stats.fkdr;
        if (fkdr < 2) return GRAY;
        if (fkdr < 5) return WHITE;
        if (fkdr < 10) return ORANGE;
        if (fkdr < 15) return RED;
        return PURPLE;
    }

    public static int kdr(Player player, List<String> marked) {
        if (marked(player, marked)) return RED;
        double kdr = player.stats.kdr;
        if (kdr < 1) return GRAY;
        if (kdr < 1.5) return WHITE;
        if (kdr < 2) return ORANGE;
        if (kdr < 3) return RED;
        return PURPLE;
    }

    public static int wins(Player player, List<String> marked) {
        if (marked(player, marked)) return RED;
        long wins = player.stats.wins;
        if (wins < 1000) return GRAY;
        if (wins < 2000) return WHITE;
        if (wins < 5000) return ORANGE;
        if (wins < 10000) return RED;
        return PURPLE;
    }

    public static int losses(Player player, List<String> marked) {
        if (marked(player, marked)) return RED;
        return GRAY;
    }

    public static boolean possibleSniper(Player player) {
        if (!player.stats.isBedwars() || player.stats.finalDeaths <= 0) return false;
        double ratio = (double) player.stats.losses / (double) player.stats.finalDeaths;
        return ratio > 1.5 && ratio < 2;
    }

    public static boolean veryLikelySniper(Player player) {
        if (!player.stats.isBedwars() || player.stats.finalDeaths <= 0) return false;
        double ratio = (double) player.stats.losses / (double) player.stats.finalDeaths;
        return ratio > 2;
    }
}
