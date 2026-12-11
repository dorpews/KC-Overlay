package com.dorpew.kc.overlay.data;

public final class Rgb {

    public final int red;
    public final int green;
    public final int blue;

    public Rgb(int red, int green, int blue) {
        this.red = clamp(red);
        this.green = clamp(green);
        this.blue = clamp(blue);
    }

    private static int clamp(int value) {
        if (value < 0) return 0;
        if (value > 255) return 255;
        return value;
    }

    public int toInt() {
        return (red << 16) | (green << 8) | blue;
    }

    public static Rgb fromHex(String hex) {
        if (hex == null) return new Rgb(255, 255, 255);
        String clean = hex.replace("#", "").trim();
        if (clean.length() < 6) return new Rgb(255, 255, 255);
        try {
            return new Rgb(
                    Integer.parseInt(clean.substring(0, 2), 16),
                    Integer.parseInt(clean.substring(2, 4), 16),
                    Integer.parseInt(clean.substring(4, 6), 16)
            );
        } catch (NumberFormatException e) {
            return new Rgb(255, 255, 255);
        }
    }

    public static Rgb fromMinecraftColor(char color) {
        switch (color) {
            case '0': return new Rgb(0, 0, 0);
            case '1': return new Rgb(0, 0, 170);
            case '2': return new Rgb(0, 170, 0);
            case '3': return new Rgb(0, 170, 170);
            case '4': return new Rgb(170, 0, 0);
            case '5': return new Rgb(170, 0, 170);
            case '6': return new Rgb(255, 170, 0);
            case '7': return new Rgb(170, 170, 170);
            case '8': return new Rgb(85, 85, 85);
            case '9': return new Rgb(85, 85, 255);
            case 'a': return new Rgb(85, 255, 85);
            case 'b': return new Rgb(85, 255, 255);
            case 'c': return new Rgb(255, 85, 85);
            case 'd': return new Rgb(255, 85, 255);
            case 'e': return new Rgb(255, 255, 85);
            case 'f': return new Rgb(255, 255, 255);
            default: return new Rgb(255, 255, 255);
        }
    }
}
