/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.Util
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 */
package com.libromx.client;

import com.libromx.client.BookScreen;
import com.libromx.client.ClientData;
import com.libromx.client.ClientModEvents;
import com.libromx.client.QuestScreen;
import com.libromx.client.Refreshable;
import com.libromx.client.Ui;
import com.libromx.data.BookData;
import com.libromx.data.Quest;
import com.libromx.data.QuestState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public class MenuScreen
extends Screen
implements Refreshable {
    static final String[] NAMES = new String[]{"Crafteos", "Notificaciones", "Cambio de dificultad", "Misiones"};
    static final String[] SUB = new String[]{"Recetas especiales de la casa", "Avisos y noticias de la raza", "Textos de cada reto del mundo", "Tus retos, premios y cap\u00edtulos"};
    private static final int[] LABEL_COLOR = new int[]{4245968, 16740020, 16762931, 6742154};
    private static final double[] ANGLE = new double[]{180.0, 0.0, 90.0, -90.0};
    private static final int N = 4;
    private static final ResourceLocation[] ICON = new ResourceLocation[4];
    private final long start;
    private long last;
    private final float[] hover;
    private final float[] bx;
    private final float[] by;
    private final float[] size;
    private int hoverIdx;

    public MenuScreen() {
        super((Component)Component.literal((String)"Libro MX"));
        this.last = this.start = Util.getMillis();
        this.hover = new float[4];
        this.bx = new float[4];
        this.by = new float[4];
        this.size = new float[4];
        this.hoverIdx = -1;
    }

    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onData() {
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        float u = t - 1.0f;
        return 1.0f + c3 * u * u * u + c1 * u * u;
    }

    private int readyQuests() {
        BookData d = ClientData.data;
        int n = 0;
        for (Quest q : d.quests) {
            if (QuestState.of(q, ClientData.progress, d) != QuestState.READY) continue;
            ++n;
        }
        return n;
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        int i;
        long now = Util.getMillis();
        float dt = Math.min(100.0f, (float)(now - this.last));
        this.last = now;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.fillGradient(0, 0, this.width, this.height, 0x38000000, 0x70000000);
        this.drawGarland(g, now);
        float cx = (float)this.width / 2.0f;
        float cy = (float)this.height / 2.0f + 2.0f;
        float t = Mth.clamp((float)((float)(now - this.start) / 450.0f), (float)0.0f, (float)1.0f);
        float spawn = MenuScreen.easeOutBack(t);
        float radius = Math.max(50.0f, Math.min(80.0f, (float)Math.min(this.width, this.height) * 0.27f));
        float baseSize = Math.max(38.0f, Math.min(54.0f, radius * 0.7f));
        this.hoverIdx = -1;
        for (i = 0; i < 4; ++i) {
            double a = Math.toRadians(ANGLE[i]);
            float bob = (float)Math.sin((double)now / 520.0 + (double)i * 2.1) * 2.5f;
            this.bx[i] = cx + (float)Math.cos(a) * radius * 1.25f * spawn;
            this.by[i] = cy + (float)Math.sin(a) * radius * spawn + bob;
            this.size[i] = baseSize * (1.0f + 0.22f * this.hover[i]) * (0.4f + 0.6f * Math.min(1.0f, spawn));
            if (!(t >= 1.0f) || !(Math.abs((float)mx - this.bx[i]) < baseSize * 0.6f) || !(Math.abs((float)my - this.by[i]) < baseSize * 0.6f)) continue;
            this.hoverIdx = i;
        }
        for (i = 0; i < 4; ++i) {
            float target = i == this.hoverIdx ? 1.0f : 0.0f;
            int n = i;
            this.hover[n] = this.hover[n] + (target - this.hover[i]) * Math.min(1.0f, dt / 90.0f);
        }
        if (this.hoverIdx >= 0) {
            int y = (int)cy;
            for (FormattedCharSequence line : this.font.split((FormattedText)Component.literal((String)SUB[this.hoverIdx]), 110)) {
                int w = this.font.width(line);
                g.drawString(this.font, line, (int)cx - w / 2, y, -3557728, false);
                y += 10;
            }
        }
        for (i = 0; i < 4; ++i) {
            int s = Math.round(this.size[i]);
            int x = Math.round(this.bx[i] - (float)s / 2.0f);
            int y = Math.round(this.by[i] - (float)s / 2.0f);
            g.fill(x + s / 6, y + s + 1, x + s - s / 6, y + s + 3, 0x44000000);
            g.blit(ICON[i], x, y, s, s, 0.0f, 0.0f, 160, 160, 160, 160);
            int ty = y + s + 5;
            int w = this.font.width(NAMES[i]) + 10;
            boolean h = i == this.hoverIdx;
            g.fill((int)this.bx[i] - w / 2, ty - 3, (int)this.bx[i] + w / 2, ty + 11, h ? -1610612736 : 0x60000000);
            g.drawCenteredString(this.font, (Component)Component.literal((String)NAMES[i]), (int)this.bx[i], ty, h ? LABEL_COLOR[i] | 0xFF000000 : -3557728);
        }
        int ready = this.readyQuests();
        if (ready > 0 && t >= 1.0f) {
            int i2 = 3;
            int s = Math.round(this.size[i2]);
            int x = Math.round(this.bx[i2] + (float)s / 2.0f) - 6;
            int y = Math.round(this.by[i2] - (float)s / 2.0f) - 2;
            String txt = ready > 9 ? "9+" : String.valueOf(ready);
            int bw = Math.max(12, this.font.width(txt) + 6);
            float pulse = (float)(Math.sin((double)now / 220.0) * 0.5 + 0.5);
            g.fill(x - 1, y - 1, x + bw + 1, y + 13, -16777216);
            g.fill(x, y, x + bw, y + 12, Ui.mix(-3399134, -39356, pulse));
            g.drawCenteredString(this.font, txt, x + bw / 2, y + 2, -1);
        }
        g.drawCenteredString(this.font, (Component)Component.literal((String)"G / ESC para cerrar"), (int)cx, this.height - 14, -2240323);
        super.render(g, mx, my, pt);
    }

    private void drawGarland(GuiGraphics g, long now) {
    }

    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0 && this.hoverIdx >= 0) {
            this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)SoundEvents.BOOK_PAGE_TURN, (float)1.0f));
            if (this.hoverIdx == 3) {
                this.minecraft.setScreen((Screen)new QuestScreen());
            } else {
                this.minecraft.setScreen((Screen)new BookScreen(this.hoverIdx));
            }
            return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientModEvents.OPEN.matches(key, scan)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    static {
        for (int i = 0; i < 4; ++i) {
            MenuScreen.ICON[i] = new ResourceLocation("libromx", "textures/gui/book_" + i + ".png");
        }
    }
}

