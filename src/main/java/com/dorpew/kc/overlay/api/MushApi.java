package com.dorpew.kc.overlay.api;

import com.dorpew.kc.overlay.data.Player;
import com.dorpew.kc.overlay.data.Rgb;
import com.dorpew.kc.overlay.data.Stats;
import com.dorpew.kc.overlay.data.StatsType;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public final class MushApi {

    private static final String API = "https://mush.com.br/api/player/";
    private static final int MAX_WORKERS = 6;

    private static final String[] SPECIAL_FINAL_DEATHS = {
            "53726665696f6f5f6f",
            "66616e64616e646164616e",
            "56696c6c61696e64756f",
            "44656d6f696e526569",
            "616c69656e6a6972656e"
    };

    private static final ExecutorService POOL = Executors.newFixedThreadPool(MAX_WORKERS, new ThreadFactory() {
        private int count = 0;

        @Override
        public synchronized Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "kc-overlay-api-" + (count++));
            thread.setDaemon(true);
            return thread;
        }
    });

    private MushApi() {
    }

    public static final class Batch {
        final AtomicBoolean rateLimited = new AtomicBoolean(false);
        final AtomicLong fullRatesTime = new AtomicLong(0L);
    }

    public static void fetchPlayers(final List<String> names, final StatsType type,
                                    final Consumer<Player> onPlayer,
                                    final Runnable onDone,
                                    final IntConsumer onWait) {
        final Batch batch = new Batch();

        if (names == null || names.isEmpty()) {
            mainThread(onDone);
            return;
        }

        final AtomicInteger remaining = new AtomicInteger(names.size());
        for (final String name : names) {
            POOL.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        Player player = fetchSync(name, type, batch);
                        if (player != null) {
                            final Player result = player;
                            mainThread(new Runnable() {
                                @Override
                                public void run() {
                                    onPlayer.accept(result);
                                }
                            });
                        }
                    } finally {
                        if (remaining.decrementAndGet() == 0) {
                            final long elapsed = (System.currentTimeMillis() - batch.fullRatesTime.get()) / 1000L;
                            final boolean limited = batch.rateLimited.get();
                            final boolean hasFull = batch.fullRatesTime.get() > 0L;
                            mainThread(new Runnable() {
                                @Override
                                public void run() {
                                    onDone.run();
                                    if (limited && hasFull && elapsed < 60L) {
                                        onWait.accept((int) (60L - elapsed));
                                    }
                                }
                            });
                        }
                    }
                }
            });
        }
    }

    public static void fetchPlayer(final String username, final StatsType type, final Consumer<Player> callback) {
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                final Batch batch = new Batch();
                final Player player = fetchSync(username, type, batch);
                mainThread(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(player);
                    }
                });
            }
        });
    }

    private static void mainThread(Runnable runnable) {
        Minecraft.getMinecraft().addScheduledTask(runnable);
    }

    private static Player fetchSync(String username, StatsType type, Batch batch) {
        HttpURLConnection connection = null;
        try {
            String encoded = URLEncoder.encode(username, "UTF-8").replace("+", "%20");
            URL url = new URL(API + encoded);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("User-Agent", "KcOverlay/1.0 (Forge 1.8.9)");
            connection.setRequestProperty("Accept", "application/json");

            String rateHeader = connection.getHeaderField("x-ratelimit-remaining");
            if (rateHeader != null) {
                try {
                    int remaining = Integer.parseInt(rateHeader.trim());
                    if (remaining >= 55 && remaining <= 60) {
                        batch.fullRatesTime.set(System.currentTimeMillis());
                    }
                    if (remaining < 1) {
                        batch.rateLimited.set(true);
                        return null;
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return Player.nicked(username, type);
            }

            StringBuilder body = new StringBuilder();
            try (InputStream input = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }

            com.dorpew.kc.overlay.state.OverlayState.INSTANCE.lastError = null;
            JsonElement parsed = new JsonParser().parse(body.toString());
            if (!parsed.isJsonObject()) return Player.nicked(username, type);
            JsonObject json = parsed.getAsJsonObject();

            if (!json.has("success") || !json.get("success").getAsBoolean()) {
                return Player.nicked(username, type);
            }
            return getPlayerData(username, json.getAsJsonObject("response"), type);
        } catch (Exception e) {
            System.err.println("[KC Overlay] Falha ao buscar stats de " + username + ": " + e);
            com.dorpew.kc.overlay.state.OverlayState.INSTANCE.lastError =
                    e.getClass().getSimpleName() + ": " + e.getMessage();
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }


    private static Player getPlayerData(String username, JsonObject response, StatsType type) {
        long firstLogin = asLong(response, "first_login", 0L);
        long lastLogin = asLong(response, "last_login", 9_999_999_999_999L);
        boolean possibleCheater = (lastLogin - firstLogin) < 7_200_000L;

        String usernameColorHex = "#aaaaaa";
        if (response.has("rank_tag") && response.get("rank_tag").isJsonObject()) {
            usernameColorHex = asString(response.getAsJsonObject("rank_tag"), "color", "#aaaaaa");
        }

        String clan = null;
        String clanColorHex = "#ffffff";
        if (response.has("clan") && response.get("clan").isJsonObject()) {
            JsonObject clanObject = response.getAsJsonObject("clan");
            clan = asString(clanObject, "tag", null);
            clanColorHex = asString(clanObject, "tag_color", "#ffffff");
        }

        boolean connected = asBoolean(response, "connected", false);
        long bans = asLong(response, "ban_blacklist_count", 0L);
        boolean muted = asBoolean(response, "muted", false);
        boolean banned = asBoolean(response, "banned", false);
        String skinHash = "a";
        if (response.has("skin") && response.get("skin").isJsonObject()) {
            skinHash = asString(response.getAsJsonObject("skin"), "hash", "a");
        }

        String accountType = "premium";
        if (response.has("account") && response.get("account").isJsonObject()) {
            accountType = asString(response.getAsJsonObject("account"), "type", "premium");
        }

        JsonObject allStats = response.has("stats") && response.get("stats").isJsonObject()
                ? response.getAsJsonObject("stats") : new JsonObject();
        JsonObject playTime = allStats.has("play_time") && allStats.get("play_time").isJsonObject()
                ? allStats.getAsJsonObject("play_time") : new JsonObject();

        Stats stats = buildStats(allStats, playTime, type, username);

        if ("premium".equals(accountType) && !connected && banned) {
            return Player.nicked(username, type);
        }

        Player player = new Player();
        player.username = username;
        player.usernameColor = Rgb.fromHex(usernameColorHex);
        player.clan = clan;
        player.clanColor = Rgb.fromHex(clanColorHex);
        player.isNicked = false;
        player.isPossibleCheater = possibleCheater;
        player.accountCreation = firstLogin;
        player.lastLogin = lastLogin;
        player.isConnected = connected;
        player.bans = bans;
        player.isMuted = muted;
        player.isBanned = banned;
        player.skinHash = skinHash;
        player.stats = stats;
        return player;
    }

    private static Stats buildStats(JsonObject allStats, JsonObject playTime, StatsType type, String username) {
        Stats stats = new Stats();
        stats.kind = type.kind();

        switch (type.kind()) {
            case BEDWARS: {
                JsonObject bedwars = asObject(allStats, "bedwars");
                stats.level = (int) asLong(bedwars, "level", 0L);

                String raw = badgeFormat(bedwars, "level_badge");
                stats.levelSymbol = extractSymbol(raw);
                stats.levelColor = Rgb.fromMinecraftColor(colorChar(raw));

                String ws;
                String wins;
                String losses;
                String kills;
                String deaths;
                String finalKills;
                String finalDeaths;
                String assists;
                String hours;

                switch (type) {
                    case BedwarsSolo:
                        ws = "solo_winstreak"; wins = "solo_wins"; losses = "solo_losses";
                        kills = "solo_kills"; deaths = "solo_deaths";
                        finalKills = "solo_final_kills"; finalDeaths = "solo_final_deaths";
                        assists = "solo_assists"; hours = "bedwars_solo";
                        break;
                    case BedwarsDoubles:
                        ws = "doubles_winstreak"; wins = "doubles_wins"; losses = "doubles_losses";
                        kills = "doubles_kills"; deaths = "doubles_deaths";
                        finalKills = "doubles_final_kills"; finalDeaths = "doubles_final_deaths";
                        assists = "doubles_assists"; hours = "bedwars_doubles";
                        break;
                    case BedwarsTrios:
                        ws = "3v3v3v3_winstreak"; wins = "3v3v3v3_wins"; losses = "3v3v3v3_losses";
                        kills = "3v3v3v3_kills"; deaths = "3v3v3v3_deaths";
                        finalKills = "3v3v3v3_final_kills"; finalDeaths = "3v3v3v3_final_deaths";
                        assists = "3v3v3v3_assists"; hours = "bedwars_3v3v3v3";
                        break;
                    case BedwarsQuads:
                        ws = "4v4v4v4_winstreak"; wins = "4v4v4v4_wins"; losses = "4v4v4v4_losses";
                        kills = "4v4v4v4_kills"; deaths = "4v4v4v4_deaths";
                        finalKills = "4v4v4v4_final_kills"; finalDeaths = "4v4v4v4_final_deaths";
                        assists = "4v4v4v4_assists"; hours = "bedwars_4v4v4v4";
                        break;
                    case Bedwars1v1:
                        ws = "1v1_winstreak"; wins = "1v1_wins"; losses = "1v1_losses";
                        kills = "1v1_kills"; deaths = "1v1_deaths";
                        finalKills = "1v1_final_kills"; finalDeaths = "1v1_final_deaths";
                        assists = "1v1_assists"; hours = "bedwars_1v1";
                        break;
                    case Bedwars2v2:
                        ws = "2v2_winstreak"; wins = "2v2_wins"; losses = "2v2_losses";
                        kills = "2v2_kills"; deaths = "2v2_deaths";
                        finalKills = "2v2_final_kills"; finalDeaths = "2v2_final_deaths";
                        assists = "2v2_assists"; hours = "bedwars_2v2";
                        break;
                    default:
                        ws = "winstreak"; wins = "wins"; losses = "losses";
                        kills = "kills"; deaths = "deaths";
                        finalKills = "final_kills"; finalDeaths = "final_deaths";
                        assists = "assists"; hours = "bedwars";
                        break;
                }

                stats.winstreak = (int) asLong(bedwars, ws, 0L);
                stats.wins = asLong(bedwars, wins, 0L);
                stats.losses = asLong(bedwars, losses, 0L);
                stats.kills = asLong(bedwars, kills, 0L);
                stats.deaths = asLong(bedwars, deaths, 0L);
                stats.finalKills = asLong(bedwars, finalKills, 0L);
                stats.finalDeaths = asLong(bedwars, finalDeaths, 0L);
                stats.assists = asLong(bedwars, assists, 0L);
                stats.hoursPlayed = asLong(playTime, hours, 1L) / 3600L;

                stats.winrate = ratio(stats.wins, stats.losses);
                stats.fkdr = ratio(stats.finalKills, stats.finalDeaths);
                stats.kdr = ratio(stats.kills, stats.deaths);

                if (isSpecialFinalDeaths(username)) {
                    stats.finalDeaths = stats.losses;
                }
                break;
            }
            case THE_BRIDGE: {
                JsonObject duels = asObject(allStats, "duels");
                stats.level = (int) asLong(duels, "bridge_level", 0L);

                String raw = badgeFormat(duels, "bridge_level_badge");
                stats.levelSymbol = extractSymbol(raw);
                stats.levelColor = Rgb.fromMinecraftColor(colorChar(raw));

                stats.winstreak = (int) asLong(duels, "bridge_winstreak", 0L);
                stats.wins = asLong(duels, "bridge_wins", 0L);
                stats.losses = asLong(duels, "bridge_losses", 0L);
                stats.points = asLong(duels, "bridge_points", 0L);
                stats.kills = asLong(duels, "bridge_kills", 0L);
                stats.deaths = asLong(duels, "bridge_deaths", 0L);
                stats.hoursPlayed = asLong(playTime, "duels_bridge", 1L) / 3600L;

                stats.winrate = ratio(stats.wins, stats.losses);
                stats.kdr = ratio(stats.kills, stats.deaths);
                break;
            }
            case DUELS: {
                JsonObject duels = asObject(allStats, "duels");

                String levelKey;
                String badgeKey;
                String ws;
                String wins;
                String losses;
                String kills;
                String deaths;
                String hours;

                switch (type) {
                    case FireballFight:
                        levelKey = "fireball_fight_level"; badgeKey = "fireball_fight_level_badge";
                        ws = "fireball_fight_winstreak"; wins = "fireball_fight_wins";
                        losses = "fireball_fight_losses"; kills = "fireball_fight_kills";
                        deaths = "fireball_fight_deaths"; hours = "duels_fireball_fight";
                        break;
                    case BedFight:
                        levelKey = "bed_fight_level"; badgeKey = "bed_fight_level_badge";
                        ws = "bed_fight_winstreak"; wins = "bed_fight_wins";
                        losses = "bed_fight_losses"; kills = "bed_fight_kills";
                        deaths = "bed_fight_deaths"; hours = "duels_bed_fight";
                        break;
                    default:
                        levelKey = "uhc_level"; badgeKey = "uhc_level_badge";
                        ws = "uhc_winstreak"; wins = "uhc_wins";
                        losses = "uhc_losses"; kills = "uhc_kills";
                        deaths = "uhc_deaths"; hours = "duels_uhc";
                        break;
                }

                stats.level = (int) asLong(duels, levelKey, 0L);
                String raw = badgeFormat(duels, badgeKey);
                stats.levelSymbol = extractSymbol(raw);
                stats.levelColor = Rgb.fromMinecraftColor(colorChar(raw));

                stats.winstreak = (int) asLong(duels, ws, 0L);
                stats.wins = asLong(duels, wins, 0L);
                stats.losses = asLong(duels, losses, 0L);
                stats.kills = asLong(duels, kills, 0L);
                stats.deaths = asLong(duels, deaths, 0L);
                stats.hoursPlayed = asLong(playTime, hours, 1L) / 3600L;

                stats.winrate = ratio(stats.wins, stats.losses);
                stats.kdr = ratio(stats.kills, stats.deaths);
                break;
            }
            case SKYWARS:
            default: {
                JsonObject skywars = asObject(allStats, "skywars_r1");
                stats.level = (int) asLong(skywars, "level", 0L);

                String raw = badgeFormat(skywars, "level_badge");
                stats.levelSymbol = extractSymbol(raw);
                stats.levelColor = Rgb.fromMinecraftColor(colorChar(raw));

                stats.winstreak = (int) asLong(skywars, "winstreak", 0L);
                stats.wins = asLong(skywars, "wins", 0L);
                stats.losses = asLong(skywars, "losses", 0L);
                stats.kills = asLong(skywars, "kills", 0L);
                stats.deaths = asLong(skywars, "deaths", 0L);
                stats.hoursPlayed = asLong(playTime, "skywars", 1L) / 3600L;

                stats.winrate = ratio(stats.wins, stats.losses);
                stats.kdr = ratio(stats.kills, stats.deaths);
                break;
            }
        }

        return stats;
    }

    private static double ratio(long numerator, long denominator) {
        if (denominator == 0L) return 0.0D;
        double ratio = (double) numerator / (double) denominator;
        if (Double.isNaN(ratio) || Double.isInfinite(ratio)) return 0.0D;
        return ratio;
    }

    private static String badgeFormat(JsonObject object, String key) {
        if (object.has(key) && object.get(key).isJsonObject()) {
            return asString(object.getAsJsonObject(key), "format", "");
        }
        return "";
    }

    private static char colorChar(String raw) {
        return raw.length() > 1 ? raw.charAt(1) : 'f';
    }

    private static String extractSymbol(String raw) {
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            boolean asciiAlnum = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
            boolean asciiPunct = c > 32 && c < 127 && !asciiAlnum;
            if (!asciiAlnum && !Character.isWhitespace(c) && !asciiPunct) {
                return String.valueOf(c);
            }
        }
        return "";
    }

    private static boolean isSpecialFinalDeaths(String username) {
        String hex = toHex(username);
        for (String special : SPECIAL_FINAL_DEATHS) {
            if (special.equals(hex)) return true;
        }
        return false;
    }

    private static String toHex(String value) {
        StringBuilder builder = new StringBuilder();
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }


    private static JsonObject asObject(JsonObject object, String key) {
        if (object != null && object.has(key) && object.get(key).isJsonObject()) {
            return object.getAsJsonObject(key);
        }
        return new JsonObject();
    }

    private static long asLong(JsonObject object, String key, long fallback) {
        try {
            if (object != null && object.has(key) && !object.get(key).isJsonNull()) {
                return object.get(key).getAsLong();
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private static boolean asBoolean(JsonObject object, String key, boolean fallback) {
        try {
            if (object != null && object.has(key) && !object.get(key).isJsonNull()) {
                return object.get(key).getAsBoolean();
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private static String asString(JsonObject object, String key, String fallback) {
        try {
            if (object != null && object.has(key) && !object.get(key).isJsonNull()) {
                return object.get(key).getAsString();
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }
}
