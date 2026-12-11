package com.dorpew.kc.overlay.data;

public final class Stats {

    public enum Kind {
        BEDWARS,
        THE_BRIDGE,
        DUELS,
        SKYWARS
    }

    public Kind kind = Kind.BEDWARS;

    public int level;
    public String levelSymbol = "?";
    public int winstreak;
    public double winrate;
    public double fkdr;
    public double kdr;
    public Rgb levelColor = new Rgb(255, 255, 255);

    public long wins;
    public long losses;
    public long kills;
    public long deaths;
    public long finalKills;
    public long finalDeaths;
    public long hoursPlayed;
    public long assists;
    public long points;

    public boolean isBedwars() {
        return kind == Kind.BEDWARS;
    }

    public boolean isBridge() {
        return kind == Kind.THE_BRIDGE;
    }

    public static Stats nicked(StatsType type) {
        Stats stats = new Stats();
        stats.kind = type.kind();
        stats.level = 999;
        stats.levelSymbol = "?";
        stats.levelColor = new Rgb(0, 255, 255);
        return stats;
    }
}
