/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.libromx.client;

import com.libromx.client.FormatBar;
import com.libromx.client.Refreshable;
import com.libromx.client.Ui;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class MxDialog
extends Screen
implements Refreshable {
    protected final Screen parent;
    protected int px;
    protected int py;
    protected int pw;
    protected int ph;
    protected final FormatBar fmt = new FormatBar();

    protected MxDialog(Screen parent, String title) {
        super((Component)Component.literal((String)title));
        this.parent = parent;
    }

    public boolean isPauseScreen() {
        return false;
    }

    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void onData() {
    }

    protected void place(int w, int h) {
        this.pw = Math.min(this.width - 4, w);
        this.ph = Math.min(this.height - 4, h);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
    }

    protected void frame(GuiGraphics g, String title) {
        g.fillGradient(0, 0, this.width, this.height, 0x60000000, -1610612736);
        Ui.panel(g, this.px, this.py, this.pw, this.ph);
        g.drawString(this.font, title, this.px + 10, this.py + 8, -14741, true);
        Ui.hline(g, this.px + 8, this.px + this.pw - 10, this.py + 19, 1, -4684242);
    }

    protected void label(GuiGraphics g, String s, int x, int y) {
        g.drawString(this.font, s, x, y, -3557728, false);
    }

    protected EditBox box(int x, int y, int w, int h, String hint, String value, int max, Consumer<String> sink) {
        EditBox b = new EditBox(this.font, x, y, w, h, (Component)Component.literal((String)hint));
        b.setMaxLength(max);
        b.setHint((Component)Component.literal((String)this.font.plainSubstrByWidth(hint, Math.max(10, w - 10))));
        b.setValue(value == null ? "" : value);
        b.setResponder(sink);
        this.addRenderableWidget(b);
        return b;
    }

    protected static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        }
        catch (Exception e) {
            return def;
        }
    }
}

