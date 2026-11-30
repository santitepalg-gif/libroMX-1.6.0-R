/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.core.Holder
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.ClientData;
import com.libromx.client.Icons;
import com.libromx.client.MxButton;
import com.libromx.client.MxDialog;
import com.libromx.client.PermClient;
import com.libromx.client.QuestEditorScreen;
import com.libromx.client.Ui;
import com.libromx.data.Chapter;
import com.libromx.data.Entry;
import com.libromx.data.Progress;
import com.libromx.data.Quest;
import com.libromx.data.QuestState;
import com.libromx.net.ClaimPacket;
import com.libromx.net.Net;
import com.libromx.util.TextFmt;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class QuestDetailScreen
extends MxDialog {
    private final String qid;
    private int scroll = 0;
    private int contentH = 0;
    private int bx;
    private int by;
    private int bw;
    private int bh;
    private ItemStack hoverStack;
    private Component hoverText;

    public QuestDetailScreen(Screen parent, String questId) {
        super(parent, "Misi\u00f3n");
        this.qid = questId;
    }

    private Quest quest() {
        return ClientData.data.quest(this.qid);
    }

    @Override
    public void onData() {
        this.rebuildWidgets();
    }

    protected void init() {
        this.place(272, 252);
        this.bx = this.px + 10;
        this.by = this.py + 40;
        this.bw = this.pw - 20 - 6;
        this.bh = this.ph - 40 - 32;
        Quest q = this.quest();
        if (q == null) {
            return;
        }
        QuestState st = QuestState.of(q, ClientData.progress, ClientData.data);
        int fy = this.py + this.ph - 26;
        int editW = PermClient.admin() ? 54 : 0;
        String label = switch (st) {
            case READY -> "Reclamar recompensa";
            case CLAIMED -> "Reclamada";
            case LOCKED -> "Bloqueada";
            default -> "En progreso";
        };
        MxButton claim = new MxButton(this.px + 10, fy, this.pw - 20 - (editW > 0 ? editW + 4 : 0), 18, (Component)Component.literal((String)label), b -> {
            Net.CHANNEL.sendToServer((Object)new ClaimPacket(this.qid));
            this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
        });
        boolean bl = claim.active = st == QuestState.READY;
        if (st == QuestState.READY) {
            claim.accent(-14741);
        }
        this.addRenderableWidget(claim);
        if (PermClient.admin()) {
            this.addRenderableWidget(new MxButton(this.px + this.pw - 10 - editW, fy, editW, 18, (Component)Component.literal((String)"Editar"), b -> this.minecraft.setScreen((Screen)new QuestEditorScreen(this, this.quest(), this.quest() == null ? "" : this.quest().chapter))).accent(-11141291));
        }
        this.addRenderableWidget(new MxButton(this.px + this.pw - 22, this.py + 6, 14, 14, (Component)Component.literal((String)"x"), b -> this.onClose()).accent(-43691));
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        if (Ui.in(mx, my, this.bx, this.by, this.bw + 6, this.bh)) {
            this.scroll = Mth.clamp((int)(this.scroll - (int)Math.signum(delta) * 14), (int)0, (int)Math.max(0, this.contentH - this.bh));
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    private static String verb(Quest q) {
        return q.type.equals("kill") ? "Elimina" : (q.type.equals("obtain") ? "Consigue" : "Craftea");
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        List tl;
        Quest q = this.quest();
        if (q == null) {
            this.onClose();
            return;
        }
        this.hoverStack = null;
        this.hoverText = null;
        Progress prog = ClientData.progress;
        QuestState st = QuestState.of(q, prog, ClientData.data);
        g.fillGradient(0, 0, this.width, this.height, 0x60000000, -1610612736);
        Ui.panel(g, this.px, this.py, this.pw, this.ph);
        Ui.inset(g, this.px + 8, this.py + 8, 22, 22);
        ItemStack ic = Icons.quest(q);
        if (ic != null) {
            g.renderItem(ic, this.px + 11, this.py + 11);
        }
        if (!(tl = this.font.split((FormattedText)TextFmt.parse(q.title), this.pw - 70)).isEmpty()) {
            g.drawString(this.font, (FormattedCharSequence)tl.get(0), this.px + 36, this.py + 9, -1, true);
        }
        Chapter ch = ClientData.data.chapter(q.chapter);
        int stColor = switch (st) {
            case READY -> -14741;
            case CLAIMED -> -11141291;
            case LOCKED -> -43691;
            default -> -14240344;
        };
        String stText = switch (st) {
            case READY -> "Lista para reclamar";
            case CLAIMED -> "Completada";
            case LOCKED -> "Bloqueada";
            default -> "En progreso";
        };
        String sub = (String)(ch == null ? "" : TextFmt.strip(ch.name) + "  -  ") + stText;
        g.drawString(this.font, Ui.fit(this.font, sub, this.pw - 70), this.px + 36, this.py + 20, stColor, false);
        Ui.hline(g, this.px + 8, this.px + this.pw - 10, this.py + 33, 1, -4684242);
        g.enableScissor(this.bx, this.by, this.bx + this.bw + 6, this.by + this.bh);
        int y = this.by - this.scroll;
        boolean inBody = Ui.in(mx, my, this.bx, this.by, this.bw + 6, this.bh);
        if (!q.desc.isEmpty()) {
            for (String para : TextFmt.paragraphs(q.desc)) {
                for (FormattedCharSequence line : this.font.split((FormattedText)TextFmt.parse(para), this.bw)) {
                    g.drawString(this.font, line, this.bx, y, -1449776, false);
                    y += 10;
                }
                y += 3;
            }
            y += 3;
        }
        if (st == QuestState.LOCKED) {
            Quest p = ClientData.data.quest(q.parent);
            String pt2 = "Primero reclama: " + (p == null ? "?" : TextFmt.strip(p.title));
            Ui.lock(g, this.bx, y, -43691);
            g.drawString(this.font, Ui.fit(this.font, pt2, this.bw - 14), this.bx + 13, y + 1, -43691, false);
            y += 14;
        }
        g.drawString(this.font, "REQUISITOS", this.bx, y, -14741, false);
        y += 12;
        int[] cnt = prog.peek(q);
        for (int i = 0; i < q.targets.size(); ++i) {
            String id = q.targetId(i);
            int need = q.need(i);
            int have = st == QuestState.CLAIMED || st == QuestState.READY ? need : Math.min(need, cnt[i]);
            boolean ok = have >= need;
            Ui.slot(g, this.bx, y, false);
            ItemStack ts = Icons.target(q.type, id);
            if (ts != null) {
                g.renderItem(ts, this.bx + 1, y + 1);
            }
            String nm = QuestDetailScreen.verb(q) + " " + Icons.targetName(q.type, id).getString();
            String num = have + "/" + need;
            int nw = this.font.width(num);
            g.drawString(this.font, Ui.fit(this.font, nm, this.bw - 26 - nw), this.bx + 22, y + 1, ok ? -11141291 : -792381, false);
            g.drawString(this.font, num, this.bx + this.bw - nw, y + 1, ok ? -11141291 : -3557728, false);
            Ui.bar(g, this.bx + 22, y + 11, this.bw - 22, 6, need <= 0 ? 1.0f : (float)have / (float)need, ok ? -13648049 : -14240344);
            if (inBody && Ui.in(mx, my, this.bx, y, this.bw, 18)) {
                this.hoverText = Icons.targetName(q.type, id);
            }
            y += 21;
        }
        if (q.consume && q.type.equals("obtain")) {
            for (FormattedCharSequence line : this.font.split((FormattedText)Component.literal((String)"Los items se entregan al reclamar."), this.bw)) {
                g.drawString(this.font, line, this.bx, y, -7570788, false);
                y += 10;
            }
        }
        g.drawString(this.font, "RECOMPENSAS", this.bx, y += 4, -14741, false);
        y += 12;
        if (q.rewards.isEmpty() && q.xp <= 0) {
            g.drawString(this.font, "Sin recompensas", this.bx, y, -7570788, false);
            y += 12;
        }
        int perRow = Math.max(1, this.bw / 20);
        for (int i = 0; i < q.rewards.size(); ++i) {
            int rx = this.bx + i % perRow * 20;
            int ry = y + i / perRow * 20;
            int n = Quest.countOf(q.rewards.get(i));
            Ui.slot(g, rx, ry, false);
            ItemStack rs = Icons.spec(q.rewards.get(i));
            if (rs != null) {
                g.renderItem(rs, rx + 1, ry + 1);
            }
            if (n > 1) {
                String s = String.valueOf(n);
                g.pose().pushPose();
                g.pose().translate(0.0f, 0.0f, 200.0f);
                g.drawString(this.font, s, rx + 18 - this.font.width(s), ry + 9, -1, true);
                g.pose().popPose();
            }
            if (!inBody || !Ui.in(mx, my, rx, ry, 18, 18) || rs == null) continue;
            this.hoverStack = rs;
        }
        y += (q.rewards.size() + perRow - 1) / perRow * 20;
        if (q.xp > 0) {
            g.drawString(this.font, "+" + q.xp + " puntos de experiencia", this.bx, y + 2, -8388801, false);
            y += 14;
        }
        this.contentH = y + this.scroll - this.by + 4;
        g.disableScissor();
        if (this.contentH > this.bh) {
            int th = Math.max(10, this.bh * this.bh / this.contentH);
            int ty = this.by + (this.bh - th) * this.scroll / Math.max(1, this.contentH - this.bh);
            g.fill(this.bx + this.bw + 3, this.by, this.bx + this.bw + 5, this.by + this.bh, 0x55000000);
            g.fill(this.bx + this.bw + 3, ty, this.bx + this.bw + 5, ty + th, -14741);
        }
        this.scroll = Mth.clamp((int)this.scroll, (int)0, (int)Math.max(0, this.contentH - this.bh));
        super.render(g, mx, my, pt);
        if (this.hoverStack != null) {
            g.renderTooltip(this.font, this.hoverStack, mx, my);
        } else if (this.hoverText != null) {
            g.renderTooltip(this.font, this.hoverText, mx, my);
        }
    }
}

