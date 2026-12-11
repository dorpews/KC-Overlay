package com.dorpew.kc.overlay.handler;

import com.dorpew.kc.overlay.api.MushApi;
import com.dorpew.kc.overlay.config.Config;
import com.dorpew.kc.overlay.data.Player;
import com.dorpew.kc.overlay.data.StatsType;
import com.dorpew.kc.overlay.state.OverlayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ChatHandler {

    private static Set<String> lastTabNames = new java.util.LinkedHashSet<String>();

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.message == null) {
            return;
        }
        String message = event.message.getUnformattedText();
        if (message == null || message.isEmpty()) {
            return;
        }
        if (!com.dorpew.kc.overlay.util.ServerGate.isAllowed()) {
            return;
        }

        if (message.contains(",") || message.contains("Jogadores") || message.contains("entrou")
                || message.contains("saiu") || message.contains("KILL FINAL")
                || message.contains("Enviando para") || message.contains("This server is running")) {
            System.out.println("[KC Overlay] CHAT: " + message);
        }

        Config config = Config.get();
        OverlayState state = OverlayState.INSTANCE;

        if (message.contains("entrou na party")) {
            String name = nameBefore(message, "entrou");
            if (name != null) {
                cachePlayer(name, config.statsType());
            }
        }

        if (message.contains("entrou na sala") && config.automatic && !state.loading) {
            String name = nameBefore(message, "entrou");
            if (name != null) {
                addPlayer(name, config.statsType());
            }
        }
        else if (message.contains("saiu da sala") && config.automatic) {
            String name = nameBefore(message, "saiu");
            if (name != null) {
                state.removePlayer(name);
            }
        }
        else if (message.contains("KILL FINAL") && config.automatic) {
            String name = nameBefore(message, "morreu");
            if (name != null) {
                state.removePlayer(name);
            }
        }

        if (looksLikePlayerList(message) && !state.loading) {
            List<String> names = new ArrayList<String>();
            for (String part : message.trim().split(",")) {
                String name = part.trim();
                if (name.isEmpty()) continue;
                if (name.equals("remove") || name.equals("remover") || name.equals("list") || name.equals("lista")) {
                    continue;
                }
                names.add(name);
            }
            loadPlayers(names, config.statsType());
        }
        else if (message.contains("Jogadores") && !state.loading) {
            String[] parts = message.split(java.util.regex.Pattern.quote("):"));
            if (parts.length > 1) {
                String cleaned = parts[1].replace(" ", "").replace("+", "");
                List<String> names = new ArrayList<String>();
                for (String part : cleaned.split(",")) {
                    if (!part.trim().isEmpty()) names.add(part.trim());
                }
                loadPlayers(names, config.statsType());
            }
        }
        else if (message.contains("Enviando para") && !state.loading) {
            resetTabSync();
            if (config.remove_players) {
                state.clearPlayers();
            }
        }
        else if (message.contains("This server is running") && !state.loading) {
            syncTabList();
        }
    }

    private static boolean looksLikePlayerList(String message) {
        return message.contains(",")
                && message.indexOf(':') < 0
                && message.indexOf('.') < 0
                && message.indexOf('(') < 0
                && message.indexOf(')') < 0
                && message.indexOf('!') < 0
                && message.indexOf('+') < 0;
    }

    private static String nameBefore(String message, String marker) {
        String[] parts = message.split(" ");
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].equals(marker)) {
                return parts[i - 1];
            }
        }
        return null;
    }

    private static void cachePlayer(String name, StatsType type) {
        final OverlayState state = OverlayState.INSTANCE;
        MushApi.fetchPlayers(Collections.singletonList(name), type,
                player -> { },
                () -> {
                },
                wait -> {
                });
    }

    private static void addPlayer(String name, StatsType type) {
        if (Config.get().isIgnored(name)) return;
        final OverlayState state = OverlayState.INSTANCE;
        MushApi.fetchPlayers(Collections.singletonList(name), type,
                state::addPlayer,
                () -> {
                },
                wait -> state.waitSeconds = wait);
    }

    public static void resetTabSync() {
        lastTabNames = tabNames();
    }

    public static void syncTabList() {
        if (!com.dorpew.kc.overlay.util.ServerGate.isAllowed()) return;
        Config config = Config.get();
        if (!config.automatic) return;

        Set<String> current = tabNames();
        Set<String> previous = lastTabNames;
        if (previous.equals(current)) return;
        lastTabNames = current;

        OverlayState state = OverlayState.INSTANCE;
        List<String> removed = new ArrayList<String>();
        for (Player player : state.snapshot()) {
            if (!current.contains(player.username)) removed.add(player.username);
        }
        for (String name : removed) {
            state.removePlayer(name);
        }
        for (String name : current) {
            if (!previous.contains(name)) addPlayer(name, config.statsType());
        }
    }

    private static Set<String> tabNames() {
        Set<String> names = new java.util.LinkedHashSet<String>();
        for (String name : tabListNames()) {
            if (name == null) continue;
            String clean = name.trim();
            if (!clean.isEmpty() && !Config.get().isIgnored(clean)) names.add(clean);
        }
        return names;
    }

    public static void refreshFromTabList() {
        if (!com.dorpew.kc.overlay.util.ServerGate.isAllowed()) return;
        if (OverlayState.INSTANCE.loading) return;
        loadPlayers(tabListNames(), Config.get().statsType());
    }

    public static void addPlayerByName(String name) {
        if (!com.dorpew.kc.overlay.util.ServerGate.isAllowed()) return;
        addPlayer(name, Config.get().statsType());
    }

    private static void loadPlayers(List<String> names, StatsType type) {
        if (names == null || names.isEmpty()) {
            return;
        }
        final OverlayState state = OverlayState.INSTANCE;

        LinkedHashSet<String> unique = new LinkedHashSet<String>();
        for (String name : names) {
            if (name == null) continue;
            String clean = name.trim();
            if (clean.isEmpty() || Config.get().isIgnored(clean)) continue;
            unique.add(clean);
        }

        state.clearPlayers();

        state.loading = true;
        MushApi.fetchPlayers(new ArrayList<String>(unique), type,
                state::addPlayer,
                () -> state.loading = false,
                wait -> state.waitSeconds = wait);
    }

    private static List<String> tabListNames() {
        List<String> names = new ArrayList<String>();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null || minecraft.getNetHandler() == null) {
            return names;
        }
        for (NetworkPlayerInfo info : minecraft.getNetHandler().getPlayerInfoMap()) {
            String name = info.getGameProfile().getName();
            if (name != null && !name.isEmpty()) {
                names.add(name);
            }
        }
        return names;
    }
}
