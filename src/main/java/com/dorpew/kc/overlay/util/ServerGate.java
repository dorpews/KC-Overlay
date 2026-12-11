package com.dorpew.kc.overlay.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

public final class ServerGate {

    private static long lastWarning;

    private ServerGate() {
    }

    public static boolean isAllowed() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && !mc.isSingleplayer() && mc.getNetHandler() != null;
    }

    public static boolean isBlocked() {
        return !isAllowed();
    }

    public static String blockedMessage() {
        return "\u00a7c[KC Overlay] \u00a7fO mod funciona apenas em servidores multiplayer. "
                + "Entre em um servidor para usar.";
    }

    public static boolean warnIfBlocked() {
        if (isAllowed()) return false;

        long now = System.currentTimeMillis();
        if (now - lastWarning >= 3000L) {
            lastWarning = now;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.thePlayer != null) {
                mc.thePlayer.addChatMessage(new ChatComponentText(blockedMessage()));
            }
        }
        return true;
    }
}
