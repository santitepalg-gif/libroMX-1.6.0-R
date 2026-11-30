/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 */
package com.libromx.client;

import com.libromx.client.Ui;
import com.libromx.util.TextFmt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class FormatBar {
    public static final String[] CODES = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    public static final int[] RGB = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    private static final String[][] FMT = new String[][]{{"N", "&l", "Negrita"}, {"K", "&o", "Cursiva"}, {"S", "&n", "Subrayado"}, {"R", "&r", "Restablecer"}};
    private final List<EditBox> boxes = new ArrayList<EditBox>();
    private EditBox last;
    private String tip = null;
    public static final int SW = 12;
    public static final int GAP = 2;

    public static int width() {
        return 154;
    }

    public static int height() {
        return 46;
    }

    public FormatBar add(EditBox ... bs) {
        for (EditBox b : bs) {
            this.boxes.add(b);
            if (this.last != null) continue;
            this.last = b;
        }
        return this;
    }

    public void clear() {
        this.boxes.clear();
        this.last = null;
    }

    public void track() {
        for (EditBox b : this.boxes) {
            if (!b.isFocused()) continue;
            this.last = b;
        }
    }

    private void insert(String s) {
        if (this.last == null) {
            return;
        }
        this.last.insertText(s);
        this.last.setFocused(true);
    }

    public void render(GuiGraphics g, int x, int y, int mx, int my) {
        Font f = Minecraft.getInstance().font;
        this.tip = null;
        for (int i = 0; i < 16; ++i) {
            int cy;
            int cx;
            boolean h = Ui.in(mx, my, cx = x + i % 8 * 14, cy = y + i / 8 * 14, 12, 12);
            g.fill(cx - 1, cy - 1, cx + 12 + 1, cy + 12 + 1, h ? -1 : -16777216);
            g.fill(cx, cy, cx + 12, cy + 12, Ui.argb(RGB[i]));
            if (!h) continue;
            this.tip = "&" + CODES[i];
        }
        int fx = x + 112 + 6;
        for (int i = 0; i < 4; ++i) {
            int bx = fx + i % 2 * 18;
            int by = y + i / 2 * 14;
            boolean h = Ui.in(mx, my, bx, by, 16, 12);
            g.fill(bx, by, bx + 16, by + 12, -16777216);
            g.fill(bx + 1, by + 1, bx + 15, by + 12 - 1, h ? -11913624 : -13425590);
            String label = FMT[i][0];
            MutableComponent c = Component.literal((String)label);
            if (i == 0) {
                c = Component.literal((String)label).withStyle(ChatFormatting.BOLD);
            }
            if (i == 1) {
                c = Component.literal((String)label).withStyle(ChatFormatting.ITALIC);
            }
            if (i == 2) {
                c = Component.literal((String)label).withStyle(ChatFormatting.UNDERLINE);
            }
            g.drawCenteredString(f, (Component)c, bx + 8, by + 2, -792381);
            if (!h) continue;
            this.tip = FMT[i][2] + " (" + FMT[i][1] + ")";
        }
        int ey = y + 28 + 2;
        int i = 0;
        for (String name : TextFmt.EMOJI.keySet()) {
            int ex = x + i * 18;
            boolean h = Ui.in(mx, my, ex, ey, 16, 14);
            g.fill(ex, ey, ex + 16, ey + 14, -16777216);
            g.fill(ex + 1, ey + 1, ex + 15, ey + 13, h ? -11913624 : -13425590);
            g.drawCenteredString(f, (Component)TextFmt.parse(":" + name + ":"), ex + 8, ey + 3, -1);
            if (h) {
                this.tip = ":" + name + ":";
            }
            ++i;
        }
        if (this.tip != null) {
            int tw = f.width(this.tip) + 6;
            int tx = Math.min(mx + 8, Minecraft.getInstance().getWindow().getGuiScaledWidth() - tw - 2);
            g.pose().pushPose();
            g.pose().translate(0.0f, 0.0f, 400.0f);
            g.fill(tx, my - 14, tx + tw, my - 2, -267386864);
            g.drawString(f, this.tip, tx + 3, my - 12, -1, false);
            g.pose().popPose();
        }
    }

    public boolean click(int x, int y, double mx, double my) {
        for (int i = 0; i < 16; ++i) {
            int cx = x + i % 8 * 14;
            int cy = y + i / 8 * 14;
            if (!Ui.in(mx, my, cx, cy, 12, 12)) continue;
            this.insert("&" + CODES[i]);
            return true;
        }
        int fx = x + 112 + 6;
        for (int i = 0; i < 4; ++i) {
            int bx = fx + i % 2 * 18;
            int by = y + i / 2 * 14;
            if (!Ui.in(mx, my, bx, by, 16, 12)) continue;
            this.insert(FMT[i][1]);
            return true;
        }
        int ey = y + 28 + 2;
        int i = 0;
        for (String name : TextFmt.EMOJI.keySet()) {
            if (Ui.in(mx, my, x + i * 18, ey, 16, 14)) {
                this.insert(":" + name + ":");
                return true;
            }
            ++i;
        }
        return false;
    }
}

