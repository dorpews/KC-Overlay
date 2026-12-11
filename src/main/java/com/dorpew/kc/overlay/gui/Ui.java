package com.dorpew.kc.overlay.gui;

import com.dorpew.kc.overlay.skin.SkinCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.util.function.Consumer;

public final class Ui {

    private Ui() {
    }


    public static void text(FontRenderer fr, String text, float x, float y, int color) {
        text(fr, text, x, y, color, Theme.TEXT);
    }

    public static void text(FontRenderer fr, String text, float x, float y, int color, float scale) {
        if (text == null || text.isEmpty()) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0.0F);
        GlStateManager.scale(scale, scale, 1.0F);
        fr.drawString(text, 1, 1, Theme.SHADOW, false);
        fr.drawString(text, 0, 0, color, false);
        GlStateManager.popMatrix();
    }

    public static void textCentered(FontRenderer fr, String text, float cx, float y, int color, float scale) {
        text(fr, text, cx - width(fr, text, scale) / 2.0F, y, color, scale);
    }

    public static void textRight(FontRenderer fr, String text, float rx, float y, int color, float scale) {
        text(fr, text, rx - width(fr, text, scale), y, color, scale);
    }

    public static float width(FontRenderer fr, String text, float scale) {
        if (text == null) return 0.0F;
        return fr.getStringWidth(text) * scale;
    }

    public static java.util.List<String> wrap(FontRenderer fr, String text, float maxWidth, float scale) {
        java.util.List<String> lines = new java.util.ArrayList<String>();
        if (text == null) return lines;
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (width(fr, candidate, scale) > maxWidth && current.length() > 0) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (current.length() > 0) lines.add(current.toString());
        return lines;
    }

    public static void openUrl(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
                return;
            }
        } catch (Exception ignored) {
        }
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
            } else if (os.contains("mac")) {
                Runtime.getRuntime().exec(new String[]{"open", url});
            } else {
                Runtime.getRuntime().exec(new String[]{"xdg-open", url});
            }
        } catch (Exception ignored) {
        }
    }


    public static void roundedRect(float x, float y, float w, float h, float radius, int rgb, float alpha) {
        if (w <= 0 || h <= 0) return;

        int xi = Math.round(x);
        int yi = Math.round(y);
        int wi = Math.max(1, Math.round(w));
        int hi = Math.max(1, Math.round(h));
        int r = (int) Math.min(radius, Math.min(w / 2.0F, h / 2.0F));
        if (r < 0) r = 0;
        if (r * 2 > wi) r = wi / 2;
        if (r * 2 > hi) r = hi / 2;

        int a = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
        int color = (a << 24) | (rgb & 0xFFFFFF);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();

        Gui.drawRect(xi, yi + r, xi + wi, yi + hi - r, color);

        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5D;
            int inset = r - (int) Math.round(Math.sqrt(Math.max(0.0D, r * r - dy * dy)));
            Gui.drawRect(xi + inset, yi + i, xi + wi - inset, yi + i + 1, color);
            Gui.drawRect(xi + inset, yi + hi - 1 - i, xi + wi - inset, yi + hi - i, color);
        }

        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    public static void icon(ResourceLocation texture, float x, float y, float size) {
        if (texture == null) return;
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        Gui.drawScaledCustomSizeModalRect(
                Math.round(x), Math.round(y), 0, 0, 16, 16,
                Math.round(size), Math.round(size), 16.0F, 16.0F
        );
        GlStateManager.disableBlend();
    }

    public static void image(SkinCache.Skin skin, float x, float y, float w, float h) {
        if (skin == null) return;
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        Minecraft.getMinecraft().getTextureManager().bindTexture(skin.location);
        Gui.drawScaledCustomSizeModalRect(
                Math.round(x), Math.round(y), 0, 0, skin.width, skin.height,
                Math.round(w), Math.round(h), (float) skin.width, (float) skin.height
        );
        GlStateManager.disableBlend();
    }


    public static class UiButton {
        public interface Action {
            void run();
        }

        public float x;
        public float y;
        public float w;
        public float h;
        public String label;
        public ResourceLocation iconTexture;
        public float textScale = Theme.TEXT_SMALL;
        public int background = -1;
        public boolean enabled = true;
        public Action action;

        public UiButton(float x, float y, float w, float h, String label, Action action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
            this.action = action != null ? action : () -> {
            };
        }

        public UiButton withIcon(ResourceLocation texture) {
            this.iconTexture = texture;
            return this;
        }

        public UiButton scale(float scale) {
            this.textScale = scale;
            return this;
        }

        public UiButton background(int color) {
            this.background = color;
            return this;
        }

        public boolean inside(float mx, float my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }

        public boolean mousePressed(float mx, float my) {
            if (!enabled || !inside(mx, my)) return false;
            action.run();
            return true;
        }

        public void draw(FontRenderer fr, float mx, float my) {
            boolean hover = enabled && inside(mx, my);
            if (hover) {
                roundedRect(x - 1, y - 1, w + 2, h + 2, 9, Theme.HOVER_BORDER, 1.0F);
            }
            roundedRect(x, y, w, h, 8, background >= 0 ? background : Theme.BTN, 1.0F);

            float iconSize = h * 0.62F;
            float gap = iconTexture != null ? 5.0F : 0.0F;
            float contentW = (iconTexture != null ? iconSize + gap : 0.0F) + width(fr, label, textScale);
            float cx = x + (w - contentW) / 2.0F;
            float cy = y + (h - iconSize) / 2.0F;

            if (iconTexture != null) {
                Ui.icon(iconTexture, cx, cy, iconSize);
                cx += iconSize + gap;
            }
            text(fr, label, cx, y + (h - 9.0F * textScale) / 2.0F + 0.5F, Theme.WHITE, textScale);
        }

        public static float preferredWidth(FontRenderer fr, String label, boolean hasIcon, float textScale) {
            float iconSize = hasIcon ? 14.0F : 0.0F;
            float gap = hasIcon ? 5.0F : 0.0F;
            return width(fr, label, textScale) + iconSize + gap + 12.0F;
        }
    }


    public static class UiSlider {
        public float x;
        public float y;
        public float w;
        public float min;
        public float max;
        public float value;
        public boolean integer;
        public String suffix = "%";
        public boolean dragging;
        public boolean enabled = true;
        public Consumer<Float> onChange;

        public UiSlider(float x, float y, float w, float min, float max, float value) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.min = min;
            this.max = max;
            this.value = value;
        }

        public UiSlider integer(boolean integer) {
            this.integer = integer;
            return this;
        }

        public UiSlider suffix(String suffix) {
            this.suffix = suffix;
            return this;
        }

        public boolean inside(float mx, float my) {
            return mx >= x && mx <= x + w && my >= y - 6 && my <= y + 12;
        }

        public boolean mousePressed(float mx, float my) {
            if (!enabled || !inside(mx, my)) return false;
            dragging = true;
            update(mx);
            return true;
        }

        public void mouseDragged(float mx) {
            if (dragging) update(mx);
        }

        public void mouseReleased() {
            if (dragging) {
                dragging = false;
                if (onChange != null) onChange.accept(value);
            }
        }

        private void update(float mx) {
            float ratio = (mx - x) / w;
            if (ratio < 0) ratio = 0;
            if (ratio > 1) ratio = 1;
            value = min + (max - min) * ratio;
            if (integer) value = Math.round(value);
        }

        public void draw(FontRenderer fr, float mx, float my) {
            roundedRect(x, y + 3, w, 5, 3, Theme.BTN, 1.0F);
            float ratio = (value - min) / (max - min);
            if (ratio < 0) ratio = 0;
            if (ratio > 1) ratio = 1;
            roundedRect(x, y + 3, w * ratio, 5, 3, Theme.HOVER_BORDER, 1.0F);
            float knobX = x + w * ratio - 4;
            roundedRect(knobX, y, 8, 11, 4, inside(mx, my) || dragging ? Theme.HOVER_BORDER : Theme.BTN_HOVER, 1.0F);

            String label = integer ? String.valueOf((int) value) : String.format("%.0f", (value * 100));
            text(fr, "(" + label + suffix + ")", x + w + 8, y, Theme.WHITE, Theme.TEXT_SMALL);
        }
    }


    public static class UiSelect {
        public float x;
        public float y;
        public float w;
        public float h = 22;
        public String[] options;
        public String value;
        public boolean open;
        public Consumer<String> onChange;

        public UiSelect(float x, float y, float w, String[] options, String value) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.options = options;
            this.value = value;
        }

        private boolean insideBox(float mx, float my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }

        public boolean mousePressed(float mx, float my) {
            if (insideBox(mx, my)) {
                open = !open;
                return true;
            }
            if (open) {
                for (int i = 0; i < options.length; i++) {
                    float oy = y + h + i * h;
                    if (mx >= x && mx <= x + w && my >= oy && my <= oy + h) {
                        value = options[i];
                        open = false;
                        if (onChange != null) onChange.accept(value);
                        return true;
                    }
                }
            }
            open = false;
            return false;
        }

        public void draw(FontRenderer fr, float mx, float my) {
            roundedRect(x, y, w, h, 8, Theme.BTN, 1.0F);
            textCentered(fr, value, x + w / 2.0F, y + (h - 9.0F * Theme.TEXT_SMALL) / 2.0F + 0.5F,
                    Theme.WHITE, Theme.TEXT_SMALL);

            if (!open) return;

            float total = options.length * h;
            roundedRect(x, y + h, w, total, 8, Theme.BTN, 1.0F);
            for (int i = 0; i < options.length; i++) {
                float oy = y + h + i * h;
                boolean hover = mx >= x && mx <= x + w && my >= oy && my <= oy + h;
                if (hover || options[i].equals(value)) {
                    Gui.drawRect(Math.round(x + 1), Math.round(oy), Math.round(x + w - 1), Math.round(oy + h), 0xFF45475A);
                }
                text(fr, options[i], x + 8, oy + (h - 9.0F * Theme.TEXT_SMALL) / 2.0F + 0.5F,
                        Theme.WHITE, Theme.TEXT_SMALL);
            }
        }
    }
}
