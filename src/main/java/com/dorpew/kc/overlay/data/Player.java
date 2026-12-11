package com.dorpew.kc.overlay.data;

public final class Player {

    public String username = "";
    public Rgb usernameColor = new Rgb(170, 170, 170);
    public String clan;
    public Rgb clanColor = new Rgb(255, 255, 255);

    public boolean isNicked;
    public boolean isPossibleCheater;
    public long accountCreation;
    public long lastLogin;
    public boolean isConnected;
    public long bans;
    public boolean isMuted;
    public boolean isBanned;

    public String skinHash = "a";
    public Stats stats = new Stats();

    public static Player nicked(String username, StatsType type) {
        Player player = new Player();
        player.username = username;
        player.usernameColor = new Rgb(0, 255, 255);
        player.clan = null;
        player.clanColor = new Rgb(0, 0, 0);
        player.isNicked = true;
        player.isPossibleCheater = false;
        player.isConnected = true;
        player.accountCreation = 0;
        player.lastLogin = 0;
        player.bans = 0;
        player.isMuted = false;
        player.isBanned = false;
        player.skinHash = "a";
        player.stats = Stats.nicked(type);
        return player;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Player)) return false;
        Player other = (Player) obj;
        return username != null && username.equalsIgnoreCase(other.username);
    }

    @Override
    public int hashCode() {
        return username == null ? 0 : username.toLowerCase().hashCode();
    }
}
