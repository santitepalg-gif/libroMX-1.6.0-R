/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.chat.Style
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.Icons;
import com.libromx.client.MxButton;
import com.libromx.client.MxDialog;
import com.libromx.client.Sounds;
import com.libromx.client.Ui;
import com.libromx.data.Entry;
import com.libromx.net.EditPacket;
import com.libromx.net.Net;
import com.libromx.util.TextFmt;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public class ComposerScreen
extends MxDialog {
    private static final int[] SWATCH = new int[]{16762475, 0xFF5555, 0x55FF55, 0x55FFFF, 0x5555FF, 14191615, 0xFFAA00, 0xFFFFFF};
    private final int book;
    private final Entry orig;
    private String title;
    private String desc;
    private String icon;
    private String color;
    private String label;
    private int level;
    private int soundIdx;
    private boolean toast;
    private boolean chat;
    private String err = "";
    private EditBox colorBox;
    private MxButton soundBtn;
    private MxButton toastBtn;
    private MxButton chatBtn;
    private MxButton levelBtn;
    private int cy;
    private int lx;
    private int rx;
    private int rw;
    private int botY;

    public ComposerScreen(Screen parent, int book, Entry e) {
        super(parent, (e == null ? "Nuevo " : "Editar ") + (book == 1 ? "aviso" : "texto de dificultad"));
        this.book = book;
        this.orig = e;
        this.title = e == null ? "" : e.title;
        this.desc = e == null ? "" : e.desc;
        this.icon = e == null ? "" : e.icon;
        this.color = e == null ? "" : e.color;
        this.label = e == null ? "" : e.label;
        this.level = e == null ? 2 : e.levelIndex();
        this.soundIdx = e == null ? 1 : Sounds.indexOf(e.sound);
        this.toast = e == null || e.toast;
        this.chat = e == null || e.chat;
    }

    private boolean diff() {
        return this.book == 2;
    }

    private int fallbackColor() {
        return this.diff() ? Entry.LEVEL_COLOR[this.level] : 0xFFAA00;
    }

    private int accent() {
        return Entry.hex(this.color.trim().replace("#", ""), this.fallbackColor());
    }

    private String soundLabel() {
        return "Sonido: " + Sounds.LABELS[this.soundIdx];
    }

    protected void init() {
        this.place(404, 236);
        this.fmt.clear();
        this.cy = this.py + 22;
        this.lx = this.px + 10;
        this.rx = this.px + 204;
        this.rw = this.px + this.pw - 10 - this.rx;
        this.botY = this.py + this.ph - 24;
        EditBox tb = this.box(this.lx, this.cy + 10, 184, 16, this.diff() ? "T\u00edtulo (ej. Pesadilla)" : "T\u00edtulo del aviso", this.title, 100, s -> {
            this.title = s;
        });
        EditBox db = this.box(this.lx, this.cy + 40, 184, 16, "Texto", this.desc, 300, s -> {
            this.desc = s;
        });
        this.fmt.add(tb, db);
        if (this.diff()) {
            this.levelBtn = new MxButton(this.lx, this.cy + 126, 184, 16, (Component)Component.literal((String)""), b -> {
                this.level = (this.level + 1) % Entry.LEVELS.length;
                b.setMessage((Component)Component.literal((String)("Nivel mostrado: " + Entry.LEVEL_LABEL[this.level])));
                this.rebuildWidgets();
            });
            this.levelBtn.setMessage((Component)Component.literal((String)("Nivel mostrado: " + Entry.LEVEL_LABEL[this.level])));
            this.addRenderableWidget(this.levelBtn);
            if (this.level == 4) {
                this.box(this.lx, this.cy + 146, 184, 16, "Etiqueta propia (ej. Apocalipsis)", this.label, 24, s -> {
                    this.label = s;
                });
            }
        }
        this.box(this.rx, this.cy + 10, this.rw - 24, 16, "minecraft:bell", this.icon, 60, s -> {
            this.icon = s;
        });
        this.colorBox = this.box(this.rx, this.cy + 40, 70, 16, "auto (hex)", this.color, 7, s -> {
            this.color = s;
        });
        this.soundBtn = new MxButton(this.rx, this.cy + 70, this.rw - 64, 16, (Component)Component.literal((String)this.soundLabel()), b -> {
            this.soundIdx = (this.soundIdx + 1) % Sounds.KEYS.length;
            b.setMessage((Component)Component.literal((String)this.soundLabel()));
            Sounds.preview(Sounds.KEYS[this.soundIdx]);
        });
        this.addRenderableWidget(this.soundBtn);
        this.addRenderableWidget(new MxButton(this.rx + this.rw - 60, this.cy + 70, 60, 16, (Component)Component.literal((String)"Probar"), b -> Sounds.preview(Sounds.KEYS[this.soundIdx])));
        int half = this.rw / 2;
        this.toastBtn = new MxButton(this.rx, this.cy + 90, half - 1, 16, (Component)Component.literal((String)""), b -> {
            this.toast = !this.toast;
            b.setMessage((Component)Component.literal((String)("Aviso: " + (this.toast ? "S\u00cd" : "NO"))));
        });
        this.toastBtn.setMessage((Component)Component.literal((String)("Aviso: " + (this.toast ? "S\u00cd" : "NO"))));
        this.addRenderableWidget(this.toastBtn);
        this.chatBtn = new MxButton(this.rx + half + 1, this.cy + 90, this.rw - half - 1, 16, (Component)Component.literal((String)""), b -> {
            this.chat = !this.chat;
            b.setMessage((Component)Component.literal((String)("Chat: " + (this.chat ? "S\u00cd" : "NO"))));
        });
        this.chatBtn.setMessage((Component)Component.literal((String)("Chat: " + (this.chat ? "S\u00cd" : "NO"))));
        this.addRenderableWidget(this.chatBtn);
        this.addRenderableWidget(new MxButton(this.lx, this.botY, 90, 18, (Component)Component.literal((String)"Guardar"), b -> this.save()).accent(-11141291));
        this.addRenderableWidget(new MxButton(this.lx + 94, this.botY, 80, 18, (Component)Component.literal((String)"Cancelar"), b -> this.onClose()));
    }

    private void save() {
        String c = this.color.trim().replace("#", "");
        if (this.title.trim().isEmpty()) {
            this.err = "Escribe un t\u00edtulo.";
            return;
        }
        if (!c.isEmpty() && Entry.hex(c, -1) == -1) {
            this.err = "Color inv\u00e1lido (6 d\u00edgitos hex, ej. FFAA00).";
            return;
        }
        Entry e = new Entry();
        e.id = this.orig == null ? "" : this.orig.id;
        e.title = this.title.trim();
        e.desc = this.desc.trim();
        e.icon = this.icon.trim();
        e.color = c;
        e.sound = Sounds.KEYS[this.soundIdx];
        e.toast = this.toast;
        e.chat = this.chat;
        if (this.diff()) {
            e.base = Entry.LEVELS[this.level];
            e.label = this.label.trim();
        }
        e.fix();
        Net.CHANNEL.sendToServer((Object)EditPacket.of(0, this.book, -1, e));
        this.minecraft.setScreen(this.parent);
    }

    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0) {
            if (this.fmt.click(this.lx, this.cy + 70, mx, my)) {
                return true;
            }
            for (int i = 0; i < SWATCH.length; ++i) {
                if (!Ui.in(mx, my, this.rx + 76 + i * 14, this.cy + 42, 12, 12)) continue;
                this.colorBox.setValue(String.format("%06X", SWATCH[i]));
                return true;
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        List bl;
        List tl;
        this.fmt.track();
        this.frame(g, (this.orig == null ? "NUEVO " : "EDITAR ") + (this.diff() ? "TEXTO DE DIFICULTAD" : "AVISO"));
        this.label(g, "T\u00edtulo", this.lx, this.cy);
        this.label(g, "Texto", this.lx, this.cy + 30);
        this.label(g, "Colores y formato", this.lx, this.cy + 60);
        this.fmt.render(g, this.lx, this.cy + 70, mx, my);
        this.label(g, "\u00cdcono (item)", this.rx, this.cy);
        this.label(g, "Color de acento", this.rx, this.cy + 30);
        this.label(g, "Sonido y entrega", this.rx, this.cy + 60);
        this.label(g, "Vista previa", this.rx, this.cy + 110);
        int acc = this.accent();
        ItemStack ic = this.icon.isBlank() ? null : Icons.stack(this.icon, 1);
        Ui.slot(g, this.rx + this.rw - 20, this.cy + 9, false);
        if (ic != null) {
            g.renderItem(ic, this.rx + this.rw - 19, this.cy + 10);
        }
        for (int i = 0; i < SWATCH.length; ++i) {
            int sx;
            boolean h = Ui.in(mx, my, sx = this.rx + 76 + i * 14, this.cy + 42, 12, 12);
            g.fill(sx - 1, this.cy + 41, sx + 13, this.cy + 55, h ? -1 : -16777216);
            g.fill(sx, this.cy + 42, sx + 12, this.cy + 54, Ui.argb(SWATCH[i]));
        }
        if (this.diff()) {
            int ly = this.cy + (this.level == 4 ? 168 : 148);
            for (FormattedCharSequence line : this.font.split((FormattedText)Component.literal((String)"Solo texto: se anuncia el reto, NO cambia la dificultad real del mundo."), 184)) {
                if (ly + 8 > this.botY - 2) break;
                g.drawString(this.font, line, this.lx, ly, -2051984, false);
                ly += 9;
            }
        }
        int tx = this.rx;
        int ty = this.cy + 122;
        g.fill(tx, ty, tx + 160, ty + 32, -16777216);
        g.fill(tx + 1, ty + 1, tx + 159, ty + 31, -14674640);
        g.fill(tx + 1, ty + 1, tx + 4, ty + 31, Ui.argb(acc));
        int textX = tx + 10;
        if (ic != null) {
            g.fill(tx + 8, ty + 7, tx + 26, ty + 25, -16777216);
            g.fill(tx + 9, ty + 8, tx + 25, ty + 24, -14016458);
            g.renderItem(ic, tx + 9, ty + 8);
            textX = tx + 32;
        }
        if (!(tl = this.font.split((FormattedText)TextFmt.parse(this.title.isEmpty() ? "(sin t\u00edtulo)" : this.title), 160 - (textX - tx) - 6)).isEmpty()) {
            g.drawString(this.font, (FormattedCharSequence)tl.get(0), textX, ty + 6, Ui.argb(acc), true);
        }
        if (!(bl = this.font.split((FormattedText)TextFmt.parse(this.desc), 160 - (textX - tx) - 6)).isEmpty()) {
            g.drawString(this.font, (FormattedCharSequence)bl.get(0), textX, ty + 18, -1449776, false);
        }
        if (!this.toast) {
            g.fill(tx, ty, tx + 160, ty + 32, -1728053248);
        }
        int cyy = ty + 36;
        if (this.chat) {
            List cl;
            MutableComponent line = Component.literal((String)(this.diff() ? "[Dificultad] " : "[Aviso] ")).setStyle(Style.EMPTY.withColor(acc).withBold(Boolean.valueOf(true)));
            line.append((Component)TextFmt.parse(this.title.isEmpty() ? "(sin t\u00edtulo)" : this.title));
            if (this.diff()) {
                line.append((Component)Component.literal((String)("  (" + (this.level == 4 ? (this.label.isBlank() ? "Especial" : this.label) : Entry.LEVEL_LABEL[this.level]) + ")")).withStyle(ChatFormatting.GRAY));
            }
            if (!(cl = this.font.split((FormattedText)line, this.rw)).isEmpty()) {
                g.drawString(this.font, (FormattedCharSequence)cl.get(0), this.rx, cyy, -1, false);
            }
        } else {
            g.drawString(this.font, "(sin mensaje en el chat)", this.rx, cyy, -7570788, false);
        }
        if (!this.err.isEmpty()) {
            g.drawString(this.font, Ui.fit(this.font, this.err, this.pw - 200), this.lx + 180, this.botY + 5, -43691, false);
        }
        super.render(g, mx, my, pt);
    }
}

