/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 */
package com.libromx.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class Ui {
    public static final int GOLD = -14741;
    public static final int GOLD_DK = -4684242;
    public static final int TEXT = -792381;
    public static final int DIM = -3557728;
    public static final int FAINT = -7570788;
    public static final int PANEL = -266332880;
    public static final int PANEL_LT = -265412796;
    public static final int INK = -15594724;
    public static final int GREEN = -11141291;
    public static final int RED = -43691;
    public static final int TEAL = -14240344;
    public static final ResourceLocation PAPEL = new ResourceLocation("libromx", "textures/gui/papel_picado.png");

    private Ui() {
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, -16777216);
        g.fill(x, y, x + w, y + h, -4684242);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, -12899822);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, -266332880);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, 0x22FFFFFF);
    }

    public static void inset(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, -16777216);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, -15594724);
    }

    public static void slot(GuiGraphics g, int x, int y, boolean selected) {
        g.fill(x, y, x + 18, y + 18, selected ? -14741 : -7631989);
        g.fill(x + 1, y + 1, x + 17, y + 17, selected ? -10860768 : -13158601);
    }

    public static void papel(GuiGraphics g, int x, int y, int w, int sway) {
        g.enableScissor(x, y, x + w, y + 16);
        for (int tx = x - 64 + sway; tx < x + w; tx += 64) {
            g.blit(PAPEL, tx, y, 0.0f, 0.0f, 64, 16, 64, 16);
        }
        g.disableScissor();
    }

    public static void hline(GuiGraphics g, int x1, int x2, int y, int th, int c) {
        g.fill(Math.min(x1, x2), y, Math.max(x1, x2) + th, y + th, c);
    }

    public static void vline(GuiGraphics g, int x, int y1, int y2, int th, int c) {
        g.fill(x, Math.min(y1, y2), x + th, Math.max(y1, y2) + th, c);
    }

    public static void check(GuiGraphics g, int x, int y, int c) {
        g.fill(x, y + 3, x + 2, y + 5, c);
        g.fill(x + 1, y + 4, x + 3, y + 6, c);
        g.fill(x + 2, y + 5, x + 4, y + 7, c);
        g.fill(x + 3, y + 4, x + 5, y + 6, c);
        g.fill(x + 4, y + 3, x + 6, y + 5, c);
        g.fill(x + 5, y + 2, x + 7, y + 4, c);
        g.fill(x + 6, y + 1, x + 8, y + 3, c);
        g.fill(x + 7, y, x + 9, y + 2, c);
    }

    public static void lock(GuiGraphics g, int x, int y, int c) {
        g.fill(x + 2, y, x + 6, y + 1, c);
        g.fill(x + 1, y + 1, x + 2, y + 4, c);
        g.fill(x + 6, y + 1, x + 7, y + 4, c);
        g.fill(x, y + 4, x + 8, y + 9, c);
        g.fill(x + 3, y + 5, x + 5, y + 7, -16777216);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float frac, int color) {
        g.fill(x, y, x + w, y + h, -16777216);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, -14016458);
        int fw = Math.round((float)(w - 2) * Math.max(0.0f, Math.min(1.0f, frac)));
        if (fw > 0) {
            g.fill(x + 1, y + 1, x + 1 + fw, y + h - 1, color);
        }
    }

    public static int argb(int rgb) {
        return 0xFF000000 | rgb & 0xFFFFFF;
    }

    public static int mix(int a, int b, float t) {
        int ar = a >> 16 & 0xFF;
        int ag = a >> 8 & 0xFF;
        int ab = a & 0xFF;
        int br = b >> 16 & 0xFF;
        int bg = b >> 8 & 0xFF;
        int bb = b & 0xFF;
        int r = Math.round((float)ar + (float)(br - ar) * t);
        int gg = Math.round((float)ag + (float)(bg - ag) * t);
        int bl = Math.round((float)ab + (float)(bb - ab) * t);
        return 0xFF000000 | r << 16 | gg << 8 | bl;
    }

    public static String fit(Font f, String s, int w) {
        if (f.width(s) <= w) {
            return s;
        }
        String t = s;
        while (!t.isEmpty() && f.width(t + "...") > w) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "...";
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= (double)x && mx < (double)(x + w) && my >= (double)y && my < (double)(y + h);
    }
}

