package com.dorpew.kc.overlay.skin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public final class SkinCache {

    public static final class Skin {
        public final ResourceLocation location;
        public final int width;
        public final int height;

        Skin(ResourceLocation location, int width, int height) {
            this.location = location;
            this.width = width;
            this.height = height;
        }
    }

    private static final Map<String, Skin> HEADS = new HashMap<String, Skin>();
    private static final Map<String, Skin> BODIES = new HashMap<String, Skin>();
    private static final Set<String> HEAD_PENDING = new HashSet<String>();
    private static final Set<String> BODY_PENDING = new HashSet<String>();

    private static final ExecutorService POOL = Executors.newFixedThreadPool(2, new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "kc-overlay-skins");
            thread.setDaemon(true);
            return thread;
        }
    });

    private SkinCache() {
    }

    public static Skin head(String hash) {
        return get(HEADS, HEAD_PENDING, hash, "head", "https://mc-heads.net/avatar/%s/64");
    }

    public static Skin body(String hash) {
        return get(BODIES, BODY_PENDING, hash, "body", "https://mc-heads.net/player/%s/256");
    }

    private static Skin get(Map<String, Skin> cache, Set<String> pending, String hash,
                            String kind, String urlFormat) {
        if (hash == null || hash.isEmpty()) hash = "a";
        final String key = kind + ":" + hash;
        Skin skin = cache.get(key);
        if (skin != null) return skin;
        if (pending.contains(key)) return null;

        pending.add(key);
        final String actualHash = hash;
        final String texturePath = kind + "/" + hash.toLowerCase();
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String url = String.format(urlFormat, actualHash);
                    HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                    connection.setConnectTimeout(8000);
                    connection.setReadTimeout(8000);
                    connection.setRequestProperty("User-Agent", "KcOverlay/1.0");
                    try (InputStream input = connection.getInputStream()) {
                        final BufferedImage image = ImageIO.read(input);
                        if (image == null) return;
                        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    ResourceLocation location = new ResourceLocation("kcoverlay", texturePath);
                                    DynamicTexture texture = new DynamicTexture(image);
                                    Minecraft.getMinecraft().getTextureManager().loadTexture(location, texture);
                                    Skin created = new Skin(location, image.getWidth(), image.getHeight());
                                    synchronized (cache) {
                                        cache.put(key, created);
                                    }
                                } catch (Exception e) {
                                    System.err.println("[KC Overlay] Falha ao registrar skin: " + e);
                                } finally {
                                    synchronized (pending) {
                                        pending.remove(key);
                                    }
                                }
                            }
                        });
                    }
                } catch (Exception e) {
                    synchronized (pending) {
                        pending.remove(key);
                    }
                }
            }
        });
        return null;
    }
}
