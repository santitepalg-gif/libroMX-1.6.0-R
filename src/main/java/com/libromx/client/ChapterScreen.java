/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.Icons;
import com.libromx.client.MxButton;
import com.libromx.client.MxDialog;
import com.libromx.client.Ui;
import com.libromx.data.Chapter;
import com.libromx.data.Entry;
import com.libromx.net.EditPacket;
import com.libromx.net.Net;
import com.libromx.util.TextFmt;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public class ChapterScreen
extends MxDialog {
    private final Chapter orig;
    private String name;
    private String icon;
    private String color;
    private String err = "";
    private boolean confirm = false;
    private EditBox colorBox;
    private static final int[] SWATCH = new int[]{16762475, 0xFF5555, 0x55FF55, 0x55FFFF, 0x5555FF, 14191615, 0xFFAA00, 0xFFFFFF};

    public ChapterScreen(Screen parent, Chapter c) {
        super(parent, c == null ? "Nuevo cap\u00edtulo" : "Editar cap\u00edtulo");
        this.orig = c;
        this.name = c == null ? "" : c.name;
        this.icon = c == null ? "minecraft:book" : c.icon;
        this.color = c == null ? "FFC66B" : c.color;
    }

    protected void init() {
        this.place(292, 196);
        this.fmt.clear();
        EditBox nb = this.box(this.px + 10, this.py + 34, this.pw - 20, 16, "Nombre del cap\u00edtulo", this.name, 40, s -> {
            this.name = s;
        });
        this.fmt.add(nb);
        this.box(this.px + 10, this.py + 122, 104, 16, "minecraft:book", this.icon, 60, s -> {
            this.icon = s;
        });
        this.colorBox = this.box(this.px + 150, this.py + 122, 58, 16, "FFC66B", this.color, 7, s -> {
            this.color = s;
        });
        int by = this.py + this.ph - 24;
        this.addRenderableWidget(new MxButton(this.px + 10, by, 78, 18, (Component)Component.literal((String)"Guardar"), b -> this.save()).accent(-11141291));
        this.addRenderableWidget(new MxButton(this.px + 92, by, 78, 18, (Component)Component.literal((String)"Cancelar"), b -> this.onClose()));
        if (this.orig != null) {
            this.addRenderableWidget(new MxButton(this.px + this.pw - 88, by, 78, 18, (Component)Component.literal((String)(this.confirm ? "\u00bfSeguro?" : "Eliminar")), b -> {
                if (!this.confirm) {
                    this.confirm = true;
                    b.setMessage((Component)Component.literal((String)"\u00bfSeguro?"));
                    return;
                }
                Net.CHANNEL.sendToServer((Object)EditPacket.id(6, 0, this.orig.id));
                this.minecraft.setScreen(this.parent);
            }).accent(-43691));
        }
    }

    private void save() {
        String c = this.color.trim().replace("#", "");
        if (this.name.trim().isEmpty()) {
            this.err = "Escribe un nombre.";
            return;
        }
        if (!c.isEmpty() && Entry.hex(c, -1) == -1) {
            this.err = "Color inv\u00e1lido (usa 6 d\u00edgitos hex, ej. FFC66B).";
            return;
        }
        Chapter ch = new Chapter();
        ch.id = this.orig == null ? "" : this.orig.id;
        ch.name = this.name.trim();
        ch.icon = this.icon.trim();
        ch.color = c;
        Net.CHANNEL.sendToServer((Object)EditPacket.of(5, 0, -1, ch));
        this.minecraft.setScreen(this.parent);
    }

    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0) {
            if (this.fmt.click(this.px + 10, this.py + 58, mx, my)) {
                return true;
            }
            for (int i = 0; i < SWATCH.length; ++i) {
                if (!Ui.in(mx, my, this.px + 150 + i * 16, this.py + 142, 14, 10)) continue;
                this.colorBox.setValue(String.format("%06X", SWATCH[i]));
                return true;
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        ItemStack ic;
        List nm;
        this.fmt.track();
        this.frame(g, this.orig == null ? "NUEVO CAP\u00cdTULO" : "EDITAR CAP\u00cdTULO");
        this.label(g, "Nombre", this.px + 10, this.py + 24);
        this.label(g, "Colores y formato", this.px + 10, this.py + 52 - 0);
        this.fmt.render(g, this.px + 10, this.py + 62, mx, my);
        this.label(g, "\u00cdcono (item)", this.px + 10, this.py + 112);
        this.label(g, "Color (hex)", this.px + 150, this.py + 112);
        int acc = Entry.hex(this.color.trim().replace("#", ""), 16762475);
        int tx = this.px + 176;
        int ty = this.py + 62;
        int tw = this.pw - 186;
        this.label(g, "Vista previa", tx, this.py + 52);
        Ui.inset(g, tx, ty, tw, 26);
        g.fill(tx + 1, ty + 1, tx + 4, ty + 25, Ui.argb(acc));
        ItemStack st = Icons.stack(this.icon.isBlank() ? "minecraft:book" : this.icon, 1);
        if (st != null) {
            g.renderItem(st, tx + 8, ty + 5);
        }
        if (!(nm = this.font.split((FormattedText)TextFmt.parse(this.name.isEmpty() ? "(sin nombre)" : this.name), tw - 34)).isEmpty()) {
            g.drawString(this.font, (FormattedCharSequence)nm.get(0), tx + 28, ty + 9, -1, false);
        }
        if ((ic = Icons.stack(this.icon.isBlank() ? null : this.icon, 1)) != null) {
            Ui.slot(g, this.px + 118, this.py + 121, false);
            g.renderItem(ic, this.px + 119, this.py + 122);
        }
        g.fill(this.px + 212, this.py + 122, this.px + 228, this.py + 138, -16777216);
        g.fill(this.px + 213, this.py + 123, this.px + 227, this.py + 137, Ui.argb(acc));
        for (int i = 0; i < SWATCH.length; ++i) {
            int sx;
            g.fill(sx - 1, this.py + 141, sx + 15, this.py + 153, Ui.in(mx, my, sx = this.px + 150 + i * 16, this.py + 142, 14, 10) ? -1 : -16777216);
            g.fill(sx, this.py + 142, sx + 14, this.py + 152, Ui.argb(SWATCH[i]));
        }
        if (!this.err.isEmpty()) {
            g.drawString(this.font, Ui.fit(this.font, this.err, this.pw - 20), this.px + 10, this.py + this.ph - 38, -43691, false);
        }
        super.render(g, mx, my, pt);
    }
}

