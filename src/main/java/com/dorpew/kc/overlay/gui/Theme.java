package com.dorpew.kc.overlay.gui;

import net.minecraft.util.ResourceLocation;

public final class Theme {

    public static final int BG = 0x181825;
    public static final int BTN = 0x313244;
    public static final int BTN_HOVER = 0x45475A;
    public static final int HOVER_BORDER = 0x396CD8;
    public static final int SHADOW = 0x1D1D1D;
    public static final int SEPARATOR = 0x45475A;
    public static final int LINK = 0x74C7EC;
    public static final int GREEN = 0x3EEDAD;
    public static final int GREEN_BTN = 0x40A02B;
    public static final int WHITE = 0xFFFFFF;
    public static final int GRAY = 0xAAAAAA;
    public static final int RED = 0xFF0000;

    public static final int PANEL_W = 745;
    public static final int PANEL_H = 460;
    public static final int PANEL_RADIUS = 15;

    public static final float TEXT = 1.25F;
    public static final float TEXT_SMALL = 1.0F;
    public static final float TEXT_HEADER = 1.1F;

    public static final ResourceLocation ROUND =
            new ResourceLocation("kcoverlay", "textures/gui/round.png");

    private Theme() {
    }

    public static ResourceLocation icon(String name) {
        return new ResourceLocation("kcoverlay", "textures/icons/" + name + ".png");
    }
}
