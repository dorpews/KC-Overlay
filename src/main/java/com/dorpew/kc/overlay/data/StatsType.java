package com.dorpew.kc.overlay.data;

public enum StatsType {

    BedwarsAll("Bedwars Geral"),
    BedwarsSolo("Bedwars Solo"),
    BedwarsDoubles("Bedwars Duplas"),
    BedwarsTrios("Bedwars Trios"),
    BedwarsQuads("Bedwars Quartetos"),
    Bedwars1v1("Bedwars 1v1"),
    Bedwars2v2("Bedwars 2v2"),
    TheBridge("The Bridge"),
    FireballFight("Fireball Fight"),
    BedFight("Bed Fight"),
    Uhc("UHC"),
    Skywars("Skywars");

    public final String display;

    StatsType(String display) {
        this.display = display;
    }

    public boolean isBedwars() {
        return name().startsWith("Bedwars");
    }

    public Stats.Kind kind() {
        switch (this) {
            case BedwarsAll:
            case BedwarsSolo:
            case BedwarsDoubles:
            case BedwarsTrios:
            case BedwarsQuads:
            case Bedwars1v1:
            case Bedwars2v2:
                return Stats.Kind.BEDWARS;
            case TheBridge:
                return Stats.Kind.THE_BRIDGE;
            case Skywars:
                return Stats.Kind.SKYWARS;
            default:
                return Stats.Kind.DUELS;
        }
    }

    public static StatsType byName(String name) {
        if (name != null) {
            for (StatsType type : values()) {
                if (type.name().equals(name)) return type;
            }
        }
        return BedwarsAll;
    }

    public static StatsType byDisplay(String display) {
        if (display != null) {
            for (StatsType type : values()) {
                if (type.display.equalsIgnoreCase(display)) return type;
            }
        }
        return BedwarsAll;
    }

    public static String[] displays() {
        StatsType[] values = values();
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i].display;
        }
        return result;
    }
}
