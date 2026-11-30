/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.Button$OnPress
 *  net.minecraft.network.chat.Component
 */
package com.libromx.client;

import com.libromx.client.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class MxButton
extends Button {
    private int accent = -14741;
    private boolean selected = false;

    public MxButton(int x, int y, int w, int h, Component msg, Button.OnPress press) {
        super(x, y, w, h, msg, press, DEFAULT_NARRATION);
    }

    public MxButton accent(int argb) {
        this.accent = argb;
        return this;
    }

    public MxButton selected(boolean sel) {
        this.selected = sel;
        return this;
    }

    public void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        int border;
        boolean hover = this.active && this.isHoveredOrFocused();
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();
        int n = !this.active ? -11911084 : (border = this.selected || hover ? this.accent : -4684242);
        int fill = !this.active ? -14410962 : (this.selected ? Ui.mix(-14017220, this.accent, 0.35f) : (hover ? -11913624 : -13425590));
        g.fill(x, y, x + w, y + h, -16777216);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        if (this.active) {
            g.fill(x + 2, y + 2, x + w - 2, y + 3, 0x22FFFFFF);
        }
        Font f = Minecraft.getInstance().font;
        int color = !this.active ? -8687992 : (this.selected || hover ? -1 : -792381);
        g.drawCenteredString(f, this.getMessage(), x + w / 2, y + (h - 8) / 2, color);
    }
}

