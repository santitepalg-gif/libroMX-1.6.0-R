/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.ChatFormatting
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.ClientConfig;
import com.libromx.client.ClientData;
import com.libromx.client.ClientModEvents;
import com.libromx.client.ComposerScreen;
import com.libromx.client.Icons;
import com.libromx.client.MenuScreen;
import com.libromx.client.MxButton;
import com.libromx.client.PermClient;
import com.libromx.client.Refreshable;
import com.libromx.client.Sounds;
import com.libromx.client.Ui;
import com.libromx.data.Entry;
import com.libromx.net.EditPacket;
import com.libromx.net.Net;
import com.libromx.util.TextFmt;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class BookScreen
extends Screen
implements Refreshable {
    static final int PW = 128;
    static final int PH = 168;
    static final int TOP = 26;
    static final int BOTTOM = 134;
    static final long OPEN_MS = 700L;
    static final long FLIP_MS = 450L;
    static final int TEXT = 2826520;
    static final int TEXT_DIM = 7035722;
    static final int GOLD = 10115840;
    private static final ResourceLocation PAGE_L = BookScreen.tex("page_left");
    private static final ResourceLocation PAGE_R = BookScreen.tex("page_right");
    private static final ResourceLocation[] COVER = new ResourceLocation[]{BookScreen.tex("cover_0"), BookScreen.tex("cover_1"), BookScreen.tex("cover_2"), BookScreen.tex("cover_3")};
    private static final ResourceLocation[] ICON = new ResourceLocation[]{BookScreen.tex("book_0"), BookScreen.tex("book_1"), BookScreen.tex("book_2"), BookScreen.tex("book_3")};
    private static final String[] SUB = new String[]{"", "", "", ""};
    private final int book;
    private final List<List<Block>> pages = new ArrayList<List<Block>>();
    private int spreads = 1;
    private int spread = 0;
    private final long openStart = Util.getMillis();
    private int flipDir = 0;
    private long flipStart = 0L;
    private float sc = 1.0f;
    private int cxS;
    private int cyS;
    private EditBox box;
    private String boxText = "";
    private ItemStack hoverStack;

    private static ResourceLocation tex(String n) {
        return new ResourceLocation("libromx", "textures/gui/" + n + ".png");
    }

    public BookScreen(int book) {
        super((Component)Component.literal((String)MenuScreen.NAMES[book]));
        this.book = book;
        this.playSound(0.8f);
    }

    private void playSound(float pitch) {
        Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)SoundEvents.BOOK_PAGE_TURN, (float)pitch));
    }

    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onData() {
        if (this.box != null) {
            this.boxText = this.box.getValue();
        }
        this.rebuildWidgets();
    }

    public void resize(Minecraft mc, int w, int h) {
        if (this.box != null) {
            this.boxText = this.box.getValue();
        }
        super.resize(mc, w, h);
    }

    protected void init() {
        float s = Math.min((float)(this.width - 16) / 256.0f, (float)(this.height - 58) / 168.0f);
        this.sc = Math.max(0.5f, Math.min(2.0f, (float)Math.floor(s * 2.0f) / 2.0f));
        this.cxS = this.width / 2;
        this.cyS = (this.height - 28) / 2;
        int barY = this.cyS + Math.round(168.0f * this.sc / 2.0f) + 6;
        int bw = Math.max(250, Math.round(256.0f * this.sc));
        int bx = this.cxS - bw / 2;
        this.addRenderableWidget(new MxButton(bx, barY, 56, 20, (Component)Component.literal((String)"Men\u00fa"), b -> this.minecraft.setScreen((Screen)new MenuScreen())));
        this.box = null;
        if (PermClient.admin()) {
            if (this.book == 0) {
                String btn = "A\u00f1adir receta";
                int btnW = this.font.width(btn) + 14;
                int x0 = bx + 60;
                int w0 = bw - 60;
                this.box = new EditBox(this.font, x0, barY, Math.max(40, w0 - btnW - 4), 20, (Component)Component.literal((String)"Item"));
                this.box.setMaxLength(100);
                this.box.setHint((Component)Component.literal((String)"Item (minecraft:torch)"));
                this.box.setValue(this.boxText);
                this.addRenderableWidget(this.box);
                this.addRenderableWidget(new MxButton(x0 + w0 - btnW, barY, btnW, 20, (Component)Component.literal((String)btn), b -> this.submitCraft()));
            } else {
                String btn = this.book == 1 ? "+ Nuevo aviso" : "+ Nuevo texto de dificultad";
                int btnW = this.font.width(btn) + 16;
                this.addRenderableWidget(new MxButton(bx + 60, barY, btnW, 20, (Component)Component.literal((String)btn), b -> this.minecraft.setScreen((Screen)new ComposerScreen(this, this.book, null))).accent(-11141291));
            }
        }
        this.layout();
    }

    private void submitCraft() {
        if (this.box == null) {
            return;
        }
        String s = this.box.getValue().trim();
        if (s.isEmpty()) {
            return;
        }
        Entry e = new Entry();
        e.result = s;
        Net.CHANNEL.sendToServer((Object)EditPacket.of(0, this.book, -1, e));
        this.box.setValue("");
        this.boxText = "";
    }

    private void layout() {
        this.pages.clear();
        this.pages.add(Collections.emptyList());
        List<Entry> list = ClientData.data.list(this.book);
        List<Block> cur = new ArrayList<Block>();
        int y = 20;
        for (int i = 0; i < list.size(); ++i) {
            Block b = this.makeBlock(list.get(i), i);
            if (!cur.isEmpty() && y + b.h > 146) {
                this.pages.add(cur);
                cur = new ArrayList<Block>();
                y = 20;
            }
            b.y = y;
            cur.add(b);
            y += b.h;
        }
        this.pages.add(cur.isEmpty() ? Collections.<Block>emptyList() : cur);
        this.spreads = (this.pages.size() + 1) / 2;
        this.spread = Mth.clamp((int)this.spread, (int)0, (int)(this.spreads - 1));
    }

    private static String ago(long t) {
        long d;
        if (t <= 0L) {
            return "";
        }
        long s = Math.max(0L, (System.currentTimeMillis() - t) / 1000L);
        if (s < 60L) {
            return "hace un momento";
        }
        long m = s / 60L;
        if (m < 60L) {
            return "hace " + m + " min";
        }
        long h = m / 60L;
        if (h < 24L) {
            return "hace " + h + " h";
        }
        return "hace " + d + ((d = h / 24L) == 1L ? " d\u00eda" : " d\u00edas");
    }

    private Block makeBlock(Entry e, int idx) {
        ItemStack out;
        boolean admin = PermClient.admin();
        Block b = new Block();
        b.e = e;
        b.idx = idx;
        b.accent = Ui.argb(this.book == 2 ? e.accent(e.levelColor()) : e.accent(10115840));
        b.icon = this.book == 0 ? null : Icons.stack(e.icon, 1);
        b.tx = b.icon != null ? 20 : 0;
        int tw = 104 - b.tx;
        MutableComponent title = this.book == 0 && e.title.isBlank() ? ((out = Icons.stack(Entry.idOf(e.result), 1)) == null ? Component.empty() : out.getHoverName().copy().withStyle(ChatFormatting.GOLD)) : TextFmt.parse(e.title);
        b.title = this.font.split((FormattedText)title, tw);
        b.desc = e.desc.isEmpty() ? Collections.emptyList() : this.font.split((FormattedText)TextFmt.parse(e.desc), 100);
        int titleH = Math.max(b.title.size() * 10, b.icon != null ? 18 : 0);
        int h = 4 + titleH + b.desc.size() * 10 + 2;
        if (this.book == 2) {
            boolean current = e.id.equals(ClientData.data.currentDifficulty);
            b.extra = "Nivel: " + e.levelLabel() + (current ? "  \u2605 ACTUAL" : "");
            b.extraColor = Ui.argb(current ? 2001466 : e.levelColor());
            h += 10;
        } else if (this.book == 1 && e.time > 0L) {
            b.extra = BookScreen.ago(e.time);
            b.extraColor = -6517589;
            h += 10;
        }
        if (this.book == 0) {
            b.grid = new ItemStack[9];
            for (int i = 0; i < 9; ++i) {
                b.grid[i] = Icons.stack(e.grid.get(i), 1);
            }
            b.result = Icons.stack(Entry.idOf(e.result), Entry.countOf(e.result));
            h += 56;
        }
        b.btns = new ArrayList<Btn>();
        if (admin) {
            int x = 12;
            if (this.book != 0) {
                x = this.addBtn(b, x, "Editar", 1, -5740032);
            }
            if (this.book == 1) {
                x = this.addBtn(b, x, "Reenviar", 3, -16089978);
            }
            if (this.book == 2) {
                x = this.addBtn(b, x, "Marcar actual", 3, -14775750);
            }
            this.addBtn(b, x, "Quitar", 2, -4184024);
            h += 11;
        }
        b.h = h + 8;
        return b;
    }

    private int addBtn(Block b, int x, String label, int action, int color) {
        Btn t = new Btn();
        t.label = label;
        t.x = x;
        t.w = this.font.width(label) + 4;
        t.action = action;
        t.color = color;
        b.btns.add(t);
        return x + t.w + 4;
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = Util.getMillis();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.fillGradient(0, 0, this.width, this.height, 0x50000000, Integer.MIN_VALUE);
        this.hoverStack = null;
        float openT = Mth.clamp((float)((float)(now - this.openStart) / 700.0f), (float)0.0f, (float)1.0f);
        if (this.flipDir != 0 && now - this.flipStart >= 450L) {
            this.spread += this.flipDir;
            this.flipDir = 0;
        }
        float lx = (float)(mx - this.cxS) / this.sc;
        float ly = (float)(my - this.cyS) / this.sc + 84.0f;
        g.pose().pushPose();
        g.pose().translate((float)this.cxS, (float)this.cyS, 0.0f);
        g.pose().scale(this.sc, this.sc, 1.0f);
        g.pose().translate(0.0f, -84.0f, 0.0f);
        if (openT < 1.0f) {
            this.drawOpening(g, openT);
        } else if (this.flipDir != 0) {
            this.drawFlip(g, Mth.clamp((float)((float)(now - this.flipStart) / 450.0f), (float)0.0f, (float)1.0f));
        } else {
            this.drawSpread(g, lx, ly);
        }
        g.pose().popPose();
        super.render(g, mx, my, pt);
        if (this.hoverStack != null) {
            g.renderTooltip(this.font, this.hoverStack, mx, my);
        }
    }

    private void drawOpening(GuiGraphics g, float t) {
        float e = BookScreen.smooth(t);
        float theta = e * 180.0f;
        g.pose().pushPose();
        g.pose().translate(-64.0f * (1.0f - e), 84.0f, 0.0f);
        float zoom = 0.7f + 0.3f * e;
        g.pose().scale(zoom, zoom, 1.0f);
        g.pose().translate(0.0f, -84.0f, 0.0f);
        if (e > 0.02f) {
            this.drawPage(g, 1, true, 0.0f, 0.0f, false);
        }
        float cos = (float)Math.cos(Math.toRadians(theta));
        int shade = (int)(Math.sin(Math.toRadians(theta)) * 100.0);
        g.pose().pushPose();
        g.pose().scale(Math.max(0.001f, Math.abs(cos)), 1.0f, 1.0f);
        if (theta < 90.0f) {
            g.blit(COVER[this.book], 0, 0, 0.0f, 0.0f, 128, 168, 128, 168);
            g.fill(0, 0, 128, 168, shade << 24);
        } else {
            g.pose().translate(-128.0f, 0.0f, 0.0f);
            this.drawPage(g, 0, false, 0.0f, 0.0f, false);
            g.fill(0, 0, 128, 168, shade << 24);
        }
        g.pose().popPose();
        g.pose().popPose();
    }

    private void drawFlip(GuiGraphics g, float f) {
        float e = BookScreen.smooth(f);
        int a = this.flipDir > 0 ? this.spread : this.spread - 1;
        float theta = (this.flipDir > 0 ? e : 1.0f - e) * 180.0f;
        g.pose().pushPose();
        g.pose().translate(-128.0f, 0.0f, 0.0f);
        this.drawPage(g, 2 * a, false, 0.0f, 0.0f, false);
        g.pose().popPose();
        this.drawPage(g, 2 * a + 3, true, 0.0f, 0.0f, false);
        float cos = (float)Math.cos(Math.toRadians(theta));
        int shade = (int)(Math.sin(Math.toRadians(theta)) * 90.0);
        g.pose().pushPose();
        g.pose().scale(Math.max(0.001f, Math.abs(cos)), 1.0f, 1.0f);
        if (theta < 90.0f) {
            this.drawPage(g, 2 * a + 1, true, 0.0f, 0.0f, false);
        } else {
            g.pose().translate(-128.0f, 0.0f, 0.0f);
            this.drawPage(g, 2 * a + 2, false, 0.0f, 0.0f, false);
        }
        g.fill(0, 0, 128, 168, shade << 24);
        g.pose().popPose();
    }

    private void drawSpread(GuiGraphics g, float lx, float ly) {
        boolean h;
        boolean arrowY;
        int l = this.spread * 2;
        g.pose().pushPose();
        g.pose().translate(-128.0f, 0.0f, 0.0f);
        this.drawPage(g, l, false, lx + 128.0f, ly, true);
        g.pose().popPose();
        this.drawPage(g, l + 1, true, lx, ly, true);
        boolean bl = arrowY = ly >= 150.0f && ly <= 163.0f;
        if (this.spread > 0) {
            h = arrowY && lx >= -110.0f && lx <= -94.0f;
            g.drawString(this.font, "<", -104, 154, h ? 0 : 10115840, false);
        }
        if (this.spread < this.spreads - 1) {
            h = arrowY && lx >= 94.0f && lx <= 110.0f;
            g.drawString(this.font, ">", 98, 154, h ? 0 : 10115840, false);
        }
    }

    private void drawPage(GuiGraphics g, int idx, boolean right, float lx, float ly, boolean live) {
        g.blit(right ? PAGE_R : PAGE_L, 0, 0, 0.0f, 0.0f, 128, 168, 128, 168);
        if (idx < 0 || idx >= this.pages.size()) {
            return;
        }
        if (idx == 0) {
            this.drawIntro(g, lx, ly, live);
            return;
        }
        List<Block> blocks = this.pages.get(idx);
        if (blocks.isEmpty()) {
            g.drawCenteredString(this.font, "Nada por aqu\u00ed todav\u00eda.", 64, 80, 7035722);
        }
        for (Block b : blocks) {
            this.drawBlock(g, b, lx, ly, live);
        }
        g.drawCenteredString(this.font, "- " + idx + " -", 64, 154, 10115840);
    }

    private boolean optToasts() {
        return (Boolean)ClientConfig.TOASTS.get();
    }

    private boolean optSounds() {
        return (Boolean)ClientConfig.SOUNDS.get();
    }

    private void drawIntro(GuiGraphics g, float lx, float ly, boolean live) {
        int n;
        g.blit(ICON[this.book], 44, 20, 40, 40, 0.0f, 0.0f, 160, 160, 160, 160);
        g.pose().pushPose();
        g.pose().translate(64.0f, 66.0f, 0.0f);
        g.pose().scale(1.4f, 1.4f, 1.0f);
        String name = this.book == 2 ? "Dificultad" : MenuScreen.NAMES[this.book];
        g.drawCenteredString(this.font, name, 0, 0, -6661376);
        g.pose().popPose();
        int y = 80;
        for (FormattedCharSequence line : this.font.split((FormattedText)Component.literal((String)SUB[this.book]), 104)) {
            int w = this.font.width(line);
            g.drawString(this.font, line, (128 - w) / 2, y, 7035722, false);
            y += 10;
        }
        g.drawCenteredString(this.font, n + ((n = ClientData.data.list(this.book).size()) == 1 ? " entrada" : " entradas"), 64, y + 4, 2826520);
        y += 18;
        if (this.book == 2) {
            for (FormattedCharSequence line : this.font.split((FormattedText)Component.literal((String)""), 100)) {
                int w = this.font.width(line);
                g.drawString(this.font, line, (128 - w) / 2, y, 9067026, false);
                y += 10;
            }
        }
        if (this.book == 1) {
            this.drawToggle(g, 14, 118, "Avisos: " + (this.optToasts() ? "S\u00cd" : "NO"), this.optToasts(), lx, ly, live);
            this.drawToggle(g, 14, 132, "Sonidos: " + (this.optSounds() ? "S\u00cd" : "NO"), this.optSounds(), lx, ly, live);
        }
    }

    private void drawToggle(GuiGraphics g, int x, int y, String text, boolean on, float lx, float ly, boolean live) {
        boolean h = live && lx >= (float)x && lx < (float)(x + 100) && ly >= (float)y && ly < (float)(y + 12);
        g.fill(x, y, x + 100, y + 12, -16777216);
        g.fill(x + 1, y + 1, x + 99, y + 11, h ? -1846616 : -923960);
        g.fill(x + 3, y + 3, x + 9, y + 9, on ? -11141291 : -8960956);
        g.drawString(this.font, text, x + 13, y + 2, h ? 0 : 2826520, false);
    }

    private void drawBlock(GuiGraphics g, Block b, float lx, float ly, boolean live) {
        int x = 12;
        int y = b.y + 2;
        g.fill(9, b.y + 2, 11, b.y + b.h - 6, b.accent);
        int titleH = Math.max(b.title.size() * 10, b.icon != null ? 18 : 0);
        if (b.icon != null) {
            g.fill(x - 1, y - 1, x + 17, y + 17, -16777216);
            g.fill(x, y, x + 16, y + 16, -12899822);
            g.renderItem(b.icon, x, y);
        }
        int ty = y + (titleH - b.title.size() * 10) / 2;
        for (FormattedCharSequence line : b.title) {
            g.drawString(this.font, line, x + b.tx, ty, -13950696, false);
            ty += 10;
        }
        y += titleH;
        for (FormattedCharSequence line : b.desc) {
            g.drawString(this.font, line, x + 2, y, -9741494, false);
            y += 10;
        }
        if (b.extra != null) {
            g.drawString(this.font, b.extra, x + 2, y, b.extraColor, false);
            y += 10;
        }
        if (b.grid != null) {
            int gx = x;
            int gy = y + 2;
            for (int i = 0; i < 9; ++i) {
                int sx = gx + i % 3 * 18;
                int sy = gy + i / 3 * 18;
                BookScreen.slot(g, sx, sy);
                ItemStack st = b.grid[i];
                if (st == null) continue;
                g.renderItem(st, sx + 1, sy + 1);
                if (!live || !(lx >= (float)sx) || !(lx < (float)(sx + 18)) || !(ly >= (float)sy) || !(ly < (float)(sy + 18))) continue;
                this.hoverStack = st;
            }
            int ax = gx + 60;
            int ay = gy + 24;
            g.fill(ax, ay + 3, ax + 10, ay + 5, -3890340);
            g.fill(ax + 10, ay + 1, ax + 11, ay + 7, -3890340);
            g.fill(ax + 11, ay + 2, ax + 12, ay + 6, -3890340);
            g.fill(ax + 12, ay + 3, ax + 13, ay + 5, -3890340);
            int rx = gx + 78;
            int ry = gy + 18;
            BookScreen.slot(g, rx, ry);
            if (b.result != null) {
                g.renderItem(b.result, rx + 1, ry + 1);
                g.renderItemDecorations(this.font, b.result, rx + 1, ry + 1);
                if (live && lx >= (float)rx && lx < (float)(rx + 18) && ly >= (float)ry && ly < (float)(ry + 18)) {
                    this.hoverStack = b.result;
                }
            }
            y = gy + 56;
        }
        for (Btn t : b.btns) {
            int by = b.y + b.h - 16;
            boolean h = live && lx >= (float)t.x && lx < (float)(t.x + t.w) && ly >= (float)by && ly < (float)(by + 11);
            g.drawString(this.font, t.label, t.x + 2, by + 1, h ? -16777216 : t.color, false);
            g.fill(t.x + 2, by + 10, t.x + t.w - 2, by + 11, h ? -16777216 : t.color & 0xFFFFFF | 0x66000000);
        }
        g.fill(12, b.y + b.h - 5, 116, b.y + b.h - 4, 1429940754);
    }

    private static void slot(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, -7631989);
        g.fill(x + 1, y + 1, x + 17, y + 17, -13158601);
    }

    private boolean animating() {
        return this.flipDir != 0 || Util.getMillis() - this.openStart < 700L;
    }

    private void startFlip(int dir) {
        if (this.animating()) {
            return;
        }
        if (dir > 0 && this.spread >= this.spreads - 1) {
            return;
        }
        if (dir < 0 && this.spread <= 0) {
            return;
        }
        this.flipDir = dir;
        this.flipStart = Util.getMillis();
        this.playSound(1.0f);
    }

    public boolean mouseClicked(double mx, double my, int btn) {
        float plx;
        if (super.mouseClicked(mx, my, btn)) {
            return true;
        }
        if (btn != 0 || this.animating()) {
            return false;
        }
        float lx = (float)((mx - (double)this.cxS) / (double)this.sc);
        float ly = (float)((my - (double)this.cyS) / (double)this.sc + 84.0);
        if (ly >= 150.0f && ly <= 163.0f) {
            if (lx >= -110.0f && lx <= -94.0f) {
                this.startFlip(-1);
                return true;
            }
            if (lx >= 94.0f && lx <= 110.0f) {
                this.startFlip(1);
                return true;
            }
        }
        if (lx < -128.0f || lx > 128.0f) {
            return false;
        }
        boolean right = lx >= 0.0f;
        int pageIdx = this.spread * 2 + (right ? 1 : 0);
        float f = plx = right ? lx : lx + 128.0f;
        if (pageIdx == 0 && this.book == 1) {
            if (plx >= 14.0f && plx < 114.0f && ly >= 118.0f && ly < 130.0f) {
                ClientConfig.TOASTS.set(!this.optToasts());
                ClientConfig.TOASTS.save();
                this.playSound(1.2f);
                return true;
            }
            if (plx >= 14.0f && plx < 114.0f && ly >= 132.0f && ly < 144.0f) {
                ClientConfig.SOUNDS.set(!this.optSounds());
                ClientConfig.SOUNDS.save();
                if (this.optSounds()) {
                    Sounds.preview("chime");
                }
                return true;
            }
        }
        if (!PermClient.admin()) {
            return false;
        }
        if (pageIdx <= 0 || pageIdx >= this.pages.size()) {
            return false;
        }
        for (Block b : this.pages.get(pageIdx)) {
            int by = b.y + b.h - 16;
            if (ly < (float)by || ly >= (float)(by + 11)) continue;
            for (Btn t : b.btns) {
                if (plx < (float)t.x || plx >= (float)(t.x + t.w)) continue;
                switch (t.action) {
                    case 1: {
                        this.minecraft.setScreen((Screen)new ComposerScreen(this, this.book, b.e));
                        break;
                    }
                    case 2: {
                        Net.CHANNEL.sendToServer((Object)EditPacket.of(1, this.book, b.idx, null));
                        break;
                    }
                    case 3: {
                        Net.CHANNEL.sendToServer((Object)EditPacket.of(2, this.book, b.idx, null));
                        break;
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        if (delta > 0.0) {
            this.startFlip(-1);
        } else if (delta < 0.0) {
            this.startFlip(1);
        }
        return true;
    }

    public boolean keyPressed(int key, int scan, int mods) {
        boolean typing;
        boolean bl = typing = this.box != null && this.box.isFocused();
        if (!typing) {
            if (key == 263) {
                this.startFlip(-1);
                return true;
            }
            if (key == 262) {
                this.startFlip(1);
                return true;
            }
            if (ClientModEvents.OPEN.matches(key, scan)) {
                this.onClose();
                return true;
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    private static final class Block {
        Entry e;
        int idx;
        int y;
        int h;
        int tx;
        int accent;
        ItemStack icon;
        List<FormattedCharSequence> title = Collections.emptyList();
        List<FormattedCharSequence> desc = Collections.emptyList();
        ItemStack[] grid;
        ItemStack result;
        String extra;
        int extraColor;
        List<Btn> btns = new ArrayList<Btn>();

        private Block() {
        }
    }

    private static final class Btn {
        String label;
        int x;
        int w;
        int action;
        int color;

        private Btn() {
        }
    }
}

