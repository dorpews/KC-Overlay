package com.dorpew.kc.overlay.config;

import com.dorpew.kc.overlay.data.StatsType;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public final class Config {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Config instance;
    private static File baseDir;

    public String stats_type = StatsType.BedwarsAll.name();
    public double window_scale = 1.0D;
    public double window_pos_x = 0.5D;
    public double window_pos_y = 0.5D;
    public boolean show_ws = true;
    public boolean show_wlr = true;
    public boolean show_fkdr = true;
    public boolean show_kdr = true;
    public boolean show_wins = true;
    public boolean show_losses = true;
    public boolean show_bans = true;
    public int transparency = 75;
    public boolean automatic = true;
    public boolean remove_players = true;
    public boolean filter_bots = true;
    public List<String> marked_players = new ArrayList<String>();

    public boolean use_custom_client = false;
    public String custom_client_path = "";
    public boolean never_minimize = false;
    public long seconds_to_minimize = 12L;
    public String hotkey = "Shift+Alt+Z";

    private Config() {
    }

    public static void setBaseDir(File dir) {
        baseDir = dir;
    }

    public static File file() {
        File dir = baseDir;
        if (dir == null) {
            dir = new File(System.getProperty("user.dir", "."));
        }
        return new File(dir, ".kc/overlay/config.json");
    }



    public static Config get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        Config config = new Config();
        File file = file();
        if (!file.isFile() && baseDir != null) {
            File old = new File(baseDir, "kc_overlay_config.json");
            if (old.isFile()) file = old;
        }
        if (file.isFile()) {
            try (Reader reader = new FileReader(file)) {
                JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
                Config parsed = GSON.fromJson(json, Config.class);
                if (parsed != null) {
                    config = parsed;
                }
                if (config.marked_players == null) config.marked_players = new ArrayList<String>();
            } catch (Exception e) {
                System.err.println("[KC Overlay] Falha ao ler configuração: " + e);
            }
        }
        instance = config;
        save();
    }

    public static void save() {
        if (instance == null) return;
        File file = file();
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (Writer writer = new FileWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (Exception e) {
            System.err.println("[KC Overlay] Falha ao salvar configuração: " + e);
        }
    }

    public StatsType statsType() {
        return StatsType.byName(stats_type);
    }

    public void setStatsType(StatsType type) {
        this.stats_type = type.name();
    }

    public float alpha() {
        float alpha = transparency / 100.0F;
        if (alpha < 0.0F) alpha = 0.0F;
        if (alpha > 1.0F) alpha = 1.0F;
        return alpha;
    }

    public boolean isIgnored(String username) {
        if (username == null) return true;
        String clean = username.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (filter_bots && (clean.contains("npc") || clean.contains("bot"))) return true;
        return clean.equals("mush") || clean.equals("server") || clean.equals("mushbot");
    }

    public boolean isMarked(String username) {
        if (marked_players == null || username == null) return false;
        for (String name : marked_players) {
            if (name != null && name.trim().equalsIgnoreCase(username)) return true;
        }
        return false;
    }
}
