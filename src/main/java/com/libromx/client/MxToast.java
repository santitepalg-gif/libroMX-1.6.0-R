/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.toasts.Toast
 *  net.minecraft.client.gui.components.toasts.Toast$Visibility
 *  net.minecraft.client.gui.components.toasts.ToastComponent
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.Icons;
import com.libromx.client.Ui;
import com.libromx.util.TextFmt;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public class MxToast
implements Toast {
    private final Component title;
    private final Component body;
    private final ItemStack icon;
    private final int accent;
    private final long durationMs;

    public MxToast(String title, String body, String icon, int accent, long durationMs) {
        this.title = TextFmt.parse(title);
        this.body = TextFmt.parse(body);
        this.icon = Icons.stack(icon, 1);
        this.accent = Ui.argb(accent);
        this.durationMs = durationMs;
    }

    public Toast.Visibility render(GuiGraphics g, ToastComponent tc, long time) {
        List b;
        int w;
        List t;
        Font f = tc.getMinecraft().font;
        g.fill(0, 0, 160, 32, -16777216);
        g.fill(1, 1, 159, 31, -14674640);
        g.fill(1, 1, 4, 31, this.accent);
        g.fill(1, 1, 159, 2, Ui.mix(this.accent, -1, 0.25f) & 0x88FFFFFF);
        int tx = 10;
        if (this.icon != null) {
            g.fill(8, 7, 26, 25, -16777216);
            g.fill(9, 8, 25, 24, -14016458);
            g.renderItem(this.icon, 9, 8);
            tx = 32;
        }
        if (!(t = f.split((FormattedText)this.title, w = 160 - tx - 6)).isEmpty()) {
            g.drawString(f, (FormattedCharSequence)t.get(0), tx, 6, Ui.argb(this.accent), true);
        }
        if (!(b = f.split((FormattedText)this.body, w)).isEmpty()) {
            g.drawString(f, (FormattedCharSequence)b.get(0), tx, 18, -1449776, false);
        }
        return time >= this.durationMs ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }
}

