/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.ChatFormatting
 *  net.minecraft.Util
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.core.Holder
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.ChapterScreen;
import com.libromx.client.ClientData;
import com.libromx.client.ClientModEvents;
import com.libromx.client.Icons;
import com.libromx.client.MenuScreen;
import com.libromx.client.MxButton;
import com.libromx.client.PermClient;
import com.libromx.client.QuestDetailScreen;
import com.libromx.client.QuestEditorScreen;
import com.libromx.client.Refreshable;
import com.libromx.client.Ui;
import com.libromx.data.BookData;
import com.libromx.data.Chapter;
import com.libromx.data.Progress;
import com.libromx.data.Quest;
import com.libromx.data.QuestState;
import com.libromx.util.QuestLayout;
import com.libromx.util.TextFmt;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class QuestScreen
extends Screen
implements Refreshable {
    private static final int SPX = 44;
    private static final int SPY = 48;
    private static final int NODE = 26;
    private static final int ROW = 22;
    private static String lastChapter = "";
    private static final Map<String, float[]> PAN = new HashMap<String, float[]>();
    private int px;
    private int py;
    private int pw;
    private int ph;
    private int sx;
    private int sy;
    private int sw;
    private int sh;
    private int mx0;
    private int my0;
    private int mw;
    private int mh;
    private int chapScroll = 0;
    private Chapter cur;
    private Map<String, float[]> pos = new HashMap<String, float[]>();
    private float treeMid = 0.0f;
    private boolean dragging;
    private boolean moved;
    private double downX;
    private double downY;
    private final Map<String, int[]> stats = new HashMap<String, int[]>();
    private final Map<String, FormattedCharSequence> sideNames = new HashMap<String, FormattedCharSequence>();
    private List<Quest> chapterQuests = new ArrayList<Quest>();
    private FormattedCharSequence curTitle;

    public QuestScreen() {
        super((Component)Component.literal((String)"Misiones"));
    }

    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onData() {
        this.rebuildWidgets();
    }

    protected void init() {
        boolean admin = PermClient.admin();
        this.pw = Mth.clamp((int)(this.width - 20), (int)280, (int)460);
        this.ph = Mth.clamp((int)(this.height - 52), (int)170, (int)290);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph - 24) / 2;
        this.sx = this.px + 6;
        this.sy = this.py + 34;
        this.sw = Mth.clamp((int)(this.pw / 3), (int)84, (int)108);
        this.sh = this.ph - 40 - (admin ? 22 : 0);
        this.mx0 = this.sx + this.sw + 6;
        this.my0 = this.sy;
        this.mw = this.px + this.pw - 6 - this.mx0;
        this.mh = this.ph - 40;
        this.addRenderableWidget(new MxButton(this.px, this.py + this.ph + 4, 52, 18, (Component)Component.literal((String)"Men\u00fa"), b -> this.minecraft.setScreen((Screen)new MenuScreen())));
        BookData d = ClientData.data;
        Progress p = ClientData.progress;
        this.stats.clear();
        for (Chapter c : d.chapters) {
            this.stats.put(c.id, new int[3]);
        }
        for (Quest q : d.quests) {
            int[] s = this.stats.get(q.chapter);
            if (s == null) continue;
            QuestState st = QuestState.of(q, p, d);
            s[1] = s[1] + 1;
            if (st == QuestState.CLAIMED) {
                s[0] = s[0] + 1;
            }
            if (st != QuestState.READY) continue;
            s[2] = s[2] + 1;
        }
        this.sideNames.clear();
        for (Chapter c : d.chapters) {
            List<FormattedCharSequence> nl = this.font.split((FormattedText) TextFmt.parse(c.name), this.sw - 30);
            if (!nl.isEmpty()) {
                this.sideNames.put(c.id, nl.get(0));
            }
        }
        this.cur = d.chapter(lastChapter);
        if (this.cur == null && !d.chapters.isEmpty()) {
            this.cur = d.chapters.get(0);
        }
        lastChapter = this.cur == null ? "" : this.cur.id;
        this.chapScroll = Mth.clamp((int)this.chapScroll, (int)0, (int)Math.max(0, d.chapters.size() - Math.max(1, this.sh / 22)));
        this.layoutTree();
        if (admin) {
            this.addRenderableWidget(new MxButton(this.sx, this.sy + this.sh + 4, this.sw, 18, (Component)Component.literal((String)"+ Cap\u00edtulo"), b -> this.minecraft.setScreen((Screen)new ChapterScreen((Screen)this, null))).accent(-11141291));
            if (this.cur != null) {
                this.addRenderableWidget(new MxButton(this.mx0 + this.mw - 72, this.my0 + 1, 70, 14, (Component)Component.literal((String)"+ Misi\u00f3n"), b -> this.minecraft.setScreen((Screen)new QuestEditorScreen(this, null, this.cur.id))).accent(-11141291));
                this.addRenderableWidget(new MxButton(this.mx0 + this.mw - 72 - 62, this.my0 + 1, 60, 14, (Component)Component.literal((String)"Cap\u00edtulo"), b -> this.minecraft.setScreen((Screen)new ChapterScreen((Screen)this, this.cur))));
            }
        }
    }

    private void layoutTree() {
        this.pos = new HashMap<String, float[]>();
        this.chapterQuests = new ArrayList<Quest>();
        this.curTitle = null;
        if (this.cur == null) {
            return;
        }
        BookData d = ClientData.data;
        Progress p = ClientData.progress;
        ArrayList<Quest> vis = new ArrayList<Quest>();
        for (Quest q : d.inChapter(this.cur.id)) {
            if (q.hidden && !QuestState.unlocked(q, p, d) && !PermClient.admin()) continue;
            vis.add(q);
        }
        this.chapterQuests = d.inChapter(this.cur.id);
        List<FormattedCharSequence> tl = this.font.split((FormattedText) TextFmt.parse(this.cur.name), Math.max(40, this.mw - (PermClient.admin() ? 160 : 20)));
        this.curTitle = tl.isEmpty() ? null : tl.get(0);
        this.pos = QuestLayout.compute(vis);
        float min = Float.MAX_VALUE;
        float max = -3.4028235E38f;
        for (float[] f : this.pos.values()) {
            min = Math.min(min, f[0]);
            max = Math.max(max, f[0]);
        }
        this.treeMid = this.pos.isEmpty() ? 0.0f : (min + max) / 2.0f;
    }

    private float[] pan() {
        return this.cur == null ? new float[2] : PAN.computeIfAbsent(this.cur.id, k -> new float[2]);
    }

    private int originX() {
        return this.mx0 + this.mw / 2 - Math.round(this.treeMid * 44.0f) + Math.round(this.pan()[0]);
    }

    private int originY() {
        return this.my0 + 16 + 30 + Math.round(this.pan()[1]);
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        Quest q;
        long now = Util.getMillis();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.fillGradient(0, 0, this.width, this.height, 0x60000000, -1610612736);
        Ui.panel(g, this.px, this.py, this.pw, this.ph);
        Ui.papel(g, this.px + 2, this.py + 2, this.pw - 4, (int)Math.round(Math.sin((double)now / 1400.0) * 2.0));
        BookData d = ClientData.data;
        Progress prog = ClientData.progress;
        int claimed = 0;
        int total = d.quests.size();
        for (Quest q2 : d.quests) {
            if (!prog.claimed.contains(q2.id)) continue;
            ++claimed;
        }
        g.drawString(this.font, "MISIONES", this.px + 10, this.py + 21, -14741, true);
        String sum = claimed + "/" + total + " reclamadas";
        int sumW = this.font.width(sum);
        g.drawString(this.font, sum, this.px + this.pw - 10 - sumW, this.py + 21, -3557728, false);
        Ui.bar(g, this.px + 62, this.py + 23, Math.max(20, this.pw - 62 - sumW - 24), 5, total == 0 ? 0.0f : (float)claimed / (float)total, -12599445);
        this.drawSidebar(g, mx, my, now);
        String hover = this.drawMap(g, mx, my, now);
        super.render(g, mx, my, pt);
        if (hover != null && (q = d.quest(hover)) != null) {
            this.drawQuestTooltip(g, q, mx, my);
        }
    }

    private void drawSidebar(GuiGraphics g, int mx, int my, long now) {
        BookData d = ClientData.data;
        Ui.inset(g, this.sx, this.sy, this.sw, this.sh);
        int rows = Math.max(1, this.sh / 22);
        g.enableScissor(this.sx + 1, this.sy + 1, this.sx + this.sw - 1, this.sy + this.sh - 1);
        for (int i = 0; i < rows && i + this.chapScroll < d.chapters.size(); ++i) {
            int[] s;
            Chapter c = d.chapters.get(i + this.chapScroll);
            int y = this.sy + 1 + i * 22;
            boolean sel = this.cur != null && c.id.equals(this.cur.id);
            boolean h = Ui.in(mx, my, this.sx + 1, y, this.sw - 2, 22);
            int col = Ui.argb(c.rgb());
            if (sel) {
                g.fill(this.sx + 1, y, this.sx + this.sw - 1, y + 22 - 1, col & 0xFFFFFF | 0x50000000);
                g.fill(this.sx + 1, y, this.sx + 3, y + 22 - 1, col);
            } else if (h) {
                g.fill(this.sx + 1, y, this.sx + this.sw - 1, y + 22 - 1, 0x30FFFFFF);
            }
            ItemStack icon = Icons.stack(c.icon, 1);
            if (icon != null) {
                g.renderItem(icon, this.sx + 5, y + 2);
            }
            FormattedCharSequence nm0 = this.sideNames.get(c.id);
            if (nm0 != null) {
                g.drawString(this.font, nm0, this.sx + 24, y + 3, -1, false);
            }
            if ((s = this.stats.get(c.id)) == null) continue;
            boolean all = s[1] > 0 && s[0] >= s[1];
            g.drawString(this.font, s[0] + "/" + s[1], this.sx + 24, y + 12, all ? -11141291 : -7570788, false);
            if (all) {
                Ui.check(g, this.sx + this.sw - 14, y + 4, -11141291);
                continue;
            }
            if (s[2] <= 0) continue;
            int k = (int)(Math.sin((double)now / 200.0) * 20.0 + 235.0);
            g.fill(this.sx + this.sw - 12, y + 5, this.sx + this.sw - 6, y + 11, 0xFF000000 | k << 16 | k << 8);
        }
        g.disableScissor();
        if (d.chapters.isEmpty()) {
            g.drawCenteredString(this.font, "Sin cap\u00edtulos", this.sx + this.sw / 2, this.sy + 10, -7570788);
        }
        if (d.chapters.size() > rows) {
            int th = Math.max(8, this.sh * rows / d.chapters.size());
            int ty = this.sy + (this.sh - th) * this.chapScroll / Math.max(1, d.chapters.size() - rows);
            g.fill(this.sx + this.sw - 3, ty, this.sx + this.sw - 1, ty + th, -1426078101);
        }
    }

    private String drawMap(GuiGraphics g, int mx, int my, long now) {
        Ui.inset(g, this.mx0, this.my0, this.mw, this.mh);
        if (this.cur == null) {
            g.drawCenteredString(this.font, "A\u00fan no hay cap\u00edtulos.", this.mx0 + this.mw / 2, this.my0 + this.mh / 2 - 8, -3557728);
            if (PermClient.admin()) {
                g.drawCenteredString(this.font, "Crea uno con \"+ Cap\u00edtulo\".", this.mx0 + this.mw / 2, this.my0 + this.mh / 2 + 4, -7570788);
            }
            return null;
        }
        BookData d = ClientData.data;
        Progress prog = ClientData.progress;
        int chCol = Ui.argb(this.cur.rgb());
        if (this.curTitle != null) {
            int w = this.font.width(this.curTitle);
            int tx = PermClient.admin() ? this.mx0 + 8 : this.mx0 + (this.mw - w) / 2;
            g.drawString(this.font, this.curTitle, tx, this.my0 + 4, -1, true);
            if (!PermClient.admin()) {
                g.fill(tx - 18, this.my0 + 7, tx - 6, this.my0 + 9, chCol);
                g.fill(tx + w + 6, this.my0 + 7, tx + w + 18, this.my0 + 9, chCol);
            }
        }
        g.fill(this.mx0 + 1, this.my0 + 15, this.mx0 + this.mw - 1, this.my0 + 16, chCol & 0xFFFFFF | 0x66000000);
        g.enableScissor(this.mx0 + 1, this.my0 + 16, this.mx0 + this.mw - 1, this.my0 + this.mh - 1);
        float[] pan = this.pan();
        int ox = this.originX();
        int oy = this.originY();
        List<Quest> qs = this.chapterQuests;
        for (Quest q : qs) {
            float[] c = this.pos.get(q.id);
            float[] p = this.pos.get(q.parent);
            if (c == null || p == null) continue;
            int ccx = ox + Math.round(c[0] * 44.0f);
            int ccy = oy + Math.round(c[1] * 48.0f);
            int pcx = ox + Math.round(p[0] * 44.0f);
            int pcy = oy + Math.round(p[1] * 48.0f);
            boolean on = prog.claimed.contains(q.parent);
            int col = on ? -12599445 : -11911084;
            int midY = pcy + (ccy - pcy) / 2;
            Ui.vline(g, pcx - 1, pcy + 13, midY, 2, col);
            Ui.hline(g, pcx - 1, ccx - 1, midY - 1, 2, col);
            Ui.vline(g, ccx - 1, midY, ccy - 13, 2, col);
        }
        String hover = null;
        for (Quest q : qs) {
            boolean h;
            float[] c = this.pos.get(q.id);
            if (c == null) continue;
            int cx = ox + Math.round(c[0] * 44.0f);
            int cy = oy + Math.round(c[1] * 48.0f);
            if (cx + 26 < this.mx0 || cx - 26 > this.mx0 + this.mw || cy + 26 < this.my0 || cy - 26 > this.my0 + this.mh) continue;
            QuestState st = QuestState.of(q, prog, d);
            int x = cx - 13;
            int y = cy - 13;
            boolean bl = h = Ui.in(mx, my, this.mx0, this.my0 + 16, this.mw, this.mh - 16) && Ui.in(mx, my, x, y, 26, 26);
            if (h) {
                hover = q.id;
            }
            this.drawNode(g, q, st, x, y, h, chCol, now, prog);
        }
        g.disableScissor();
        if (qs.isEmpty()) {
            g.drawCenteredString(this.font, "Este cap\u00edtulo est\u00e1 vac\u00edo.", this.mx0 + this.mw / 2, this.my0 + this.mh / 2 - 4, -3557728);
            if (PermClient.admin()) {
                g.drawCenteredString(this.font, "Usa \"+ Misi\u00f3n\" para agregar la primera.", this.mx0 + this.mw / 2, this.my0 + this.mh / 2 + 8, -7570788);
            }
        } else {
            g.drawString(this.font, "Arrastra para mover", this.mx0 + 6, this.my0 + this.mh - 11, 0x66FFFFFF, false);
        }
        return hover;
    }

    private void drawNode(GuiGraphics g, Quest q, QuestState st, int x, int y, boolean hover, int chCol, long now, Progress prog) {
        int border = switch (st) {
            case LOCKED -> -11911084;
            case ACTIVE -> chCol;
            case READY -> Ui.mix(-11442, -11141291, (float)(Math.sin((double)now / 180.0) * 0.5 + 0.5));
            case CLAIMED -> -12599445;
        };
        g.fill(x - 1, y - 1, x + 26 + 1, y + 26 + 1, -16777216);
        g.fill(x, y, x + 26, y + 26, border);
        g.fill(x + 2, y + 2, x + 26 - 2, y + 26 - 2, st == QuestState.CLAIMED ? -15323105 : -15068636);
        g.renderItem(Icons.quest(q), x + 5, y + 5);
        if (st == QuestState.LOCKED) {
            g.fill(x + 2, y + 2, x + 26 - 2, y + 26 - 2, -1340862946);
            Ui.lock(g, x + 9, y + 8, -4675127);
        }
        if (st == QuestState.ACTIVE) {
            int[] t = QuestState.totals(q, prog);
            Ui.bar(g, x + 2, y + 26 + 2, 22, 4, t[1] == 0 ? 0.0f : (float)t[0] / (float)t[1], chCol);
        }
        if (st == QuestState.READY) {
            g.fill(x + 26 - 8, y - 6, x + 26 + 4, y + 6, -16777216);
            g.fill(x + 26 - 7, y - 5, x + 26 + 3, y + 5, -11442);
            g.drawString(this.font, "!", x + 26 - 3, y - 4, -16777216, false);
        }
        if (st == QuestState.CLAIMED) {
            g.fill(x + 26 - 8, y - 6, x + 26 + 4, y + 6, -16777216);
            g.fill(x + 26 - 7, y - 5, x + 26 + 3, y + 5, -13722033);
            Ui.check(g, x + 26 - 7, y - 4, -1);
        }
        if (hover) {
            g.fill(x - 2, y - 2, x + 26 + 2, y - 1, -1);
            g.fill(x - 2, y + 26 + 1, x + 26 + 2, y + 26 + 2, -1);
            g.fill(x - 2, y - 1, x - 1, y + 26 + 1, -1);
            g.fill(x + 26 + 1, y - 1, x + 26 + 2, y + 26 + 1, -1);
        }
    }

    private void drawQuestTooltip(GuiGraphics g, Quest q, int mx, int my) {
        BookData d = ClientData.data;
        Progress prog = ClientData.progress;
        QuestState st = QuestState.of(q, prog, d);
        ArrayList<Component> tip = new ArrayList<Component>();
        tip.add(TextFmt.parse(q.title));
        switch (st) {
            case LOCKED: {
                Quest par = d.quest(q.parent);
                tip.add(Component.literal((String)"Bloqueada").withStyle(ChatFormatting.RED));
                if (par == null) break;
                tip.add(Component.literal((String)"Requiere: ").withStyle(ChatFormatting.GRAY).append((Component)TextFmt.parse(par.title)));
                break;
            }
            case ACTIVE: {
                int[] t = QuestState.totals(q, prog);
                tip.add(Component.literal((String)("En progreso: " + t[0] + "/" + t[1])).withStyle(ChatFormatting.YELLOW));
                break;
            }
            case READY: {
                tip.add(Component.literal((String)"\u00a1Lista para reclamar!").withStyle(ChatFormatting.GREEN));
                break;
            }
            case CLAIMED: {
                tip.add(Component.literal((String)"Completada").withStyle(ChatFormatting.DARK_GREEN));
            }
        }
        tip.add(Component.literal((String)"Clic para ver los detalles").withStyle(ChatFormatting.DARK_GRAY));
        g.renderComponentTooltip(this.font, tip, mx, my);
    }

    private Quest nodeAt(double mx, double my) {
        if (this.cur == null || !Ui.in(mx, my, this.mx0, this.my0 + 16, this.mw, this.mh - 16)) {
            return null;
        }
        int ox = this.originX();
        int oy = this.originY();
        BookData d = ClientData.data;
        for (Quest q : d.inChapter(this.cur.id)) {
            int y;
            int x;
            float[] c = this.pos.get(q.id);
            if (c == null || !Ui.in(mx, my, x = ox + Math.round(c[0] * 44.0f) - 13, y = oy + Math.round(c[1] * 48.0f) - 13, 26, 26)) continue;
            return q;
        }
        return null;
    }

    public boolean mouseClicked(double mx, double my, int btn) {
        if (super.mouseClicked(mx, my, btn)) {
            return true;
        }
        if (btn != 0) {
            return false;
        }
        if (Ui.in(mx, my, this.sx, this.sy, this.sw, this.sh)) {
            int i = ((int)my - this.sy - 1) / 22 + this.chapScroll;
            List<Chapter> cs = ClientData.data.chapters;
            if (i >= 0 && i < cs.size() && !cs.get((int)i).id.equals(lastChapter)) {
                lastChapter = cs.get((int)i).id;
                this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)SoundEvents.BOOK_PAGE_TURN, (float)1.2f));
                this.rebuildWidgets();
            }
            return true;
        }
        if (Ui.in(mx, my, this.mx0, this.my0 + 16, this.mw, this.mh - 16)) {
            this.dragging = true;
            this.moved = false;
            this.downX = mx;
            this.downY = my;
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (this.dragging && btn == 0) {
            if (Math.abs(mx - this.downX) > 3.0 || Math.abs(my - this.downY) > 3.0) {
                this.moved = true;
            }
            if (this.moved) {
                float[] p = this.pan();
                p[0] = p[0] + (float)dx;
                p[1] = p[1] + (float)dy;
            }
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    public boolean mouseReleased(double mx, double my, int btn) {
        if (this.dragging && btn == 0) {
            Quest q;
            this.dragging = false;
            if (!this.moved && (q = this.nodeAt(mx, my)) != null) {
                this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                this.minecraft.setScreen((Screen)new QuestDetailScreen(this, q.id));
            }
            return true;
        }
        return super.mouseReleased(mx, my, btn);
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        if (Ui.in(mx, my, this.sx, this.sy, this.sw, this.sh)) {
            int rows = Math.max(1, this.sh / 22);
            int max = Math.max(0, ClientData.data.chapters.size() - rows);
            this.chapScroll = Mth.clamp((int)(this.chapScroll - (int)Math.signum(delta)), (int)0, (int)max);
            return true;
        }
        if (Ui.in(mx, my, this.mx0, this.my0, this.mw, this.mh)) {
            float[] fArray = this.pan();
            fArray[1] = fArray[1] + (float)(delta * 24.0);
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientModEvents.OPEN.matches(key, scan)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}

