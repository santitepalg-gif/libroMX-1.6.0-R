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
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.FormattedCharSequence
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemStack
 */
package com.libromx.client;

import com.libromx.client.ClientData;
import com.libromx.client.Icons;
import com.libromx.client.MxButton;
import com.libromx.client.MxDialog;
import com.libromx.client.Ui;
import com.libromx.data.BookData;
import com.libromx.data.Chapter;
import com.libromx.data.Entry;
import com.libromx.data.Quest;
import com.libromx.net.EditPacket;
import com.libromx.net.Net;
import com.libromx.util.ItemSpec;
import com.libromx.util.TextFmt;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public class QuestEditorScreen
extends MxDialog {
    private static final int GRID_ROWS = 4;
    private static final int GRID_H = 72;
    private static final int CELL = 17;
    private static final int COLS = 8;
    private static final int REWARD_CAP = 2304;
    private static List<String> ITEMS;
    private static List<String> MOBS;
    private static List<String> MOBS_ALL;
    private static final Map<String, String> ITEM_NAMES;
    private static final Map<String, String> MOB_NAMES;
    private final Quest orig;
    private final String chapterId;
    private final Quest q;
    private String title;
    private String desc;
    private String xpText;
    private String search = "";
    private String manualText = "";
    private boolean modeRewards = false;
    private boolean invMode = false;
    private boolean allMobs = false;
    private List<ItemStack> invCache = new ArrayList<ItemStack>();
    private MxButton viewBtn;
    private Component hoverExtra;
    private boolean confirmDel = false;
    private String err = "";
    private int gridScroll = 0;
    private List<String> filtered = new ArrayList<String>();
    private List<String> parentOptions = new ArrayList<String>();
    private MxButton modeT;
    private MxButton modeR;
    private MxButton parentBtn;
    private MxButton consumeBtn;
    private MxButton hiddenBtn;
    private int cy;
    private int lx;
    private int mxx;
    private int rx;
    private int rw;
    private int gy;
    private int tgtY;
    private int rewY;
    private int fmtY;
    private int pvY;
    private int pvH;
    private int botY;
    private Component hoverTip;
    private ItemStack hoverStack;

    public QuestEditorScreen(Screen parent, Quest existing, String chapterId) {
        super(parent, existing == null ? "Nueva misi\u00f3n" : "Editar misi\u00f3n");
        this.orig = existing;
        this.chapterId = chapterId;
        if (existing == null) {
            this.q = new Quest();
            this.q.chapter = chapterId;
        } else {
            this.q = (Quest)BookData.NET_GSON.fromJson(BookData.NET_GSON.toJson((Object)existing), Quest.class);
        }
        this.q.fix();
        this.title = this.q.title;
        this.desc = this.q.desc;
        this.xpText = this.q.xp > 0 ? String.valueOf(this.q.xp) : "";
        QuestEditorScreen.ensureLists();
    }

    private static void ensureLists() {
        if (ITEMS != null) {
            return;
        }
        ITEMS = Icons.listItems();
        MOBS = Icons.listMobs(false);
        MOBS_ALL = Icons.listMobs(true);
    }

    private static String nameOf(String id, boolean mobs) {
        Map<String, String> m = mobs ? MOB_NAMES : ITEM_NAMES;
        String n = m.get(id);
        if (n == null) {
            n = Icons.targetName(mobs ? "kill" : "obtain", id).getString().toLowerCase(Locale.ROOT);
            m.put(id, n);
        }
        return n;
    }

    private boolean mobMode() {
        return !this.modeRewards && this.q.type.equals("kill");
    }

    private List<String> active() {
        return this.modeRewards ? this.q.rewards : this.q.targets;
    }

    private String viewLabel() {
        if (this.modeRewards) {
            return this.invMode ? "Registro" : "Inventario";
        }
        if (this.mobMode()) {
            return this.allMobs ? "Solo mobs" : "Todas ent.";
        }
        return "";
    }

    private boolean invActive() {
        return this.modeRewards && this.invMode;
    }

    private void refreshInv() {
        this.invCache = new ArrayList<ItemStack>();
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        String s = this.search.trim().toLowerCase(Locale.ROOT);
        Inventory inv = this.minecraft.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); ++i) {
            ItemStack st = inv.getItem(i);
            if (st.isEmpty()) continue;
            if (!s.isEmpty()) {
                ResourceLocation k = ForgeRegistries.ITEMS.getKey(st.getItem());
                String id = k == null ? "" : k.toString();
                if (!id.contains(s) && !st.getHoverName().getString().toLowerCase(Locale.ROOT).contains(s)) continue;
            }
            this.invCache.add(st);
        }
    }

    private int gridCount() {
        return this.invActive() ? this.invCache.size() : this.filtered.size();
    }

    private void refilter(boolean resetScroll) {
        boolean mobs = this.mobMode();
        List<String> src = mobs ? (this.allMobs ? MOBS_ALL : MOBS) : ITEMS;
        String s = this.search.trim().toLowerCase(Locale.ROOT);
        this.filtered = new ArrayList<String>();
        if (!this.invActive()) {
            for (String id : src) {
                if (!s.isEmpty() && !id.contains(s) && !nameOf(id, mobs).contains(s)) continue;
                this.filtered.add(id);
            }
        }
        this.refreshInv();
        if (resetScroll) {
            this.gridScroll = 0;
        }
    }

    private int cols() {
        return Math.max(3, this.rw / 18);
    }

    private int maxScroll() {
        int rows = (this.gridCount() + this.cols() - 1) / this.cols();
        return Math.max(0, rows - GRID_ROWS);
    }

    private static String enc(String id, int n) {
        return n <= 1 ? id : id + "*" + n;
    }

    private void addId(String id, int n) {
        this.addSpec(id, "", n);
    }

    private void addSpec(String id, String nbt, int n) {
        List<String> l = this.active();
        int max = this.modeRewards ? 18 : 27;
        int cap = this.modeRewards ? 2304 : 100000;
        String key = id.toLowerCase(Locale.ROOT) + nbt;
        for (int i = 0; i < l.size(); ++i) {
            ItemSpec sp = ItemSpec.parse(l.get(i));
            if (!sp.key().equals(key)) continue;
            l.set(i, ItemSpec.encode(id, nbt, Math.min(cap, sp.count + n)));
            this.err = "";
            this.refreshCounts();
            return;
        }
        if (l.size() >= max) {
            this.err = this.modeRewards ? "M\u00e1ximo 18 recompensas." : "M\u00e1ximo 27 objetivos.";
            return;
        }
        l.add(ItemSpec.encode(id, nbt, Math.min(cap, n)));
        this.err = "";
        this.refreshCounts();
    }

    /** Agrega un item del inventario del jugador, con todo su NBT (items custom). */
    private void addFromInventory(ItemStack st, boolean single) {
        ResourceLocation k = ForgeRegistries.ITEMS.getKey(st.getItem());
        if (k == null) {
            return;
        }
        String nbt = "";
        if (st.hasTag() && st.getTag() != null && !st.getTag().isEmpty()) {
            nbt = ItemSpec.normalizeNbt(st.getTag().toString());
            if (nbt == null) {
                this.err = "El NBT de ese item es demasiado grande.";
                return;
            }
        }
        this.addSpec(k.toString(), nbt, single ? 1 : st.getCount());
    }

    private void addManual() {
        String s = this.manualText.trim();
        if (s.isEmpty()) {
            return;
        }
        ItemSpec sp = ItemSpec.parse(s);
        String id = sp.id.toLowerCase(Locale.ROOT);
        if (!id.contains(":")) {
            id = "minecraft:" + id;
        }
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) {
            this.err = "Id inv\u00e1lido: " + id;
            return;
        }
        boolean mob = this.mobMode();
        if (mob ? !ForgeRegistries.ENTITY_TYPES.containsKey(rl) : !ForgeRegistries.ITEMS.containsKey(rl)) {
            this.err = (mob ? "No existe el mob: " : "No existe el item: ") + id;
            return;
        }
        String nbt = "";
        if (sp.hasNbt()) {
            if (!this.modeRewards) {
                this.err = "El NBT solo aplica a recompensas.";
                return;
            }
            nbt = ItemSpec.normalizeNbt(sp.nbt);
            if (nbt == null) {
                this.err = "NBT inv\u00e1lido o demasiado grande.";
                return;
            }
        }
        this.addSpec(rl.toString(), nbt, sp.count);
        this.manualText = "";
        this.rebuildWidgets();
    }

    private void refreshCounts() {
        if (this.modeT != null) {
            this.modeT.setMessage((Component)Component.literal((String)("Objetivos " + this.q.targets.size() + "/27")));
        }
        if (this.modeR != null) {
            this.modeR.setMessage((Component)Component.literal((String)("Recompensas " + this.q.rewards.size() + "/18")));
        }
    }

    private void setType(String type) {
        if (this.q.type.equals(type)) {
            return;
        }
        boolean wasKill = this.q.type.equals("kill");
        boolean nowKill = type.equals("kill");
        this.q.type = type;
        if (wasKill != nowKill) {
            this.q.targets.clear();
        }
        if (!type.equals("obtain")) {
            this.q.consume = false;
        }
        this.refilter(true);
        this.rebuildWidgets();
    }

    private boolean isDescendant(Quest cand, String ancestorId) {
        BookData d = ClientData.data;
        Quest cur = cand;
        for (int guard = 0; guard < 64 && cur != null; ++guard) {
            if (cur.parent == null || cur.parent.isEmpty()) {
                return false;
            }
            if (cur.parent.equals(ancestorId)) {
                return true;
            }
            cur = d.quest(cur.parent);
        }
        return false;
    }

    private void buildParentOptions() {
        this.parentOptions = new ArrayList<String>();
        this.parentOptions.add("");
        for (Quest o : ClientData.data.quests) {
            if (!o.chapter.equals(this.chapterId) || o.id.equals(this.q.id) || this.orig != null && this.isDescendant(o, this.orig.id)) continue;
            this.parentOptions.add(o.id);
        }
        if (!this.parentOptions.contains(this.q.parent)) {
            this.q.parent = "";
        }
    }

    private String parentLabel() {
        if (this.q.parent == null || this.q.parent.isEmpty()) {
            return "Requiere: ninguna";
        }
        Quest p = ClientData.data.quest(this.q.parent);
        return "Requiere: " + (p == null ? "?" : TextFmt.strip(p.title));
    }

    protected void init() {
        this.place(434, 262);
        this.fmt.clear();
        this.cy = this.py + 22;
        this.lx = this.px + 8;
        this.mxx = this.lx + 136 + 6;
        this.rx = this.mxx + 156 + 6;
        this.rw = Math.max(60, this.px + this.pw - 8 - this.rx);
        this.botY = this.py + this.ph - 22;
        this.fmtY = this.cy + 66;
        this.pvY = this.cy + 126;
        this.pvH = Math.max(30, this.botY - 4 - this.pvY);
        this.gy = this.cy + 20;
        this.tgtY = this.cy + 45;
        this.rewY = this.cy + 131;
        this.buildParentOptions();
        this.refilter(false);
        this.gridScroll = Mth.clamp((int)this.gridScroll, (int)0, (int)this.maxScroll());
        String[] tl = new String[]{"Matar", "Obtener", "Craftear"};
        String[] tk = new String[]{"kill", "obtain", "craft"};
        for (int i = 0; i < 3; ++i) {
            String type = tk[i];
            this.addRenderableWidget(new MxButton(this.lx + i * 46, this.cy + 10, 44, 16, (Component)Component.literal((String)tl[i]), b -> this.setType(type)).selected(this.q.type.equals(tk[i])));
        }
        this.modeT = new MxButton(this.lx, this.cy + 30, 136, 13, (Component)Component.literal((String)""), b -> {
            this.modeRewards = false;
            this.refilter(true);
            this.rebuildWidgets();
        }).selected(!this.modeRewards);
        this.modeR = new MxButton(this.lx, this.cy + 116, 136, 13, (Component)Component.literal((String)""), b -> {
            this.modeRewards = true;
            this.refilter(true);
            this.rebuildWidgets();
        }).selected(this.modeRewards);
        this.addRenderableWidget(this.modeT);
        this.addRenderableWidget(this.modeR);
        this.refreshCounts();
        this.box(this.lx, this.cy + 186, 110, 16, "id*3  o  id{nbt}*1", this.manualText, 4000, s -> {
            this.manualText = s;
        });
        this.addRenderableWidget(new MxButton(this.lx + 114, this.cy + 186, 22, 16, (Component)Component.literal((String)"+"), b -> this.addManual()).accent(-11141291));
        EditBox tb = this.box(this.mxx, this.cy + 10, 156, 16, "T\u00edtulo de la misi\u00f3n", this.title, 80, s -> {
            this.title = s;
        });
        EditBox db = this.box(this.mxx, this.cy + 38, 156, 16, "Descripci\u00f3n", this.desc, 400, s -> {
            this.desc = s;
        });
        this.fmt.add(tb, db);
        this.box(this.rx, this.cy, this.rw, 16, "Buscar...", this.search, 40, s -> {
            this.search = s;
            this.refilter(true);
        });
        this.viewBtn = new MxButton(this.rx + 52, this.cy + 93, Math.max(30, this.rw - 52), 11, (Component) Component.literal((String) this.viewLabel()), b -> {
            if (this.modeRewards) {
                this.invMode = !this.invMode;
            } else if (this.mobMode()) {
                this.allMobs = !this.allMobs;
            }
            this.refilter(true);
            this.rebuildWidgets();
        }).selected(this.invActive() || this.allMobs && this.mobMode());
        this.viewBtn.active = this.modeRewards || this.mobMode();
        this.addRenderableWidget(this.viewBtn);
        EditBox xb = this.box(this.rx, this.cy + 114, 50, 16, "XP", this.xpText, 7, s -> {
            this.xpText = s;
        });
        xb.setFilter(s -> s.matches("\\d*"));
        this.box(this.rx + 54, this.cy + 114, Math.max(30, this.rw - 54 - 20), 16, "\u00cdcono", this.q.icon, 60, s -> {
            this.q.icon = s;
        });
        this.parentBtn = new MxButton(this.rx, this.cy + 134, this.rw, 16, (Component)Component.literal((String)this.parentLabel()), b -> {
            int i = this.parentOptions.indexOf(this.q.parent);
            this.q.parent = this.parentOptions.get((i + 1) % this.parentOptions.size());
            b.setMessage((Component)Component.literal((String)this.parentLabel()));
        });
        this.addRenderableWidget(this.parentBtn);
        int half = this.rw / 2;
        this.consumeBtn = new MxButton(this.rx, this.cy + 154, half - 1, 16, (Component)Component.literal((String)""), b -> {
            this.q.consume = !this.q.consume;
            b.setMessage((Component)Component.literal((String)("Entregar: " + (this.q.consume ? "S\u00cd" : "NO"))));
        });
        this.consumeBtn.setMessage((Component)Component.literal((String)("Entregar: " + (this.q.consume ? "S\u00cd" : "NO"))));
        this.consumeBtn.active = this.q.type.equals("obtain");
        this.addRenderableWidget(this.consumeBtn);
        this.hiddenBtn = new MxButton(this.rx + half + 1, this.cy + 154, this.rw - half - 1, 16, (Component)Component.literal((String)""), b -> {
            this.q.hidden = !this.q.hidden;
            b.setMessage((Component)Component.literal((String)("Oculta: " + (this.q.hidden ? "S\u00cd" : "NO"))));
        });
        this.hiddenBtn.setMessage((Component)Component.literal((String)("Oculta: " + (this.q.hidden ? "S\u00cd" : "NO"))));
        this.addRenderableWidget(this.hiddenBtn);
        this.addRenderableWidget(new MxButton(this.lx, this.botY, 90, 18, (Component)Component.literal((String)"Guardar misi\u00f3n"), b -> this.save()).accent(-11141291));
        this.addRenderableWidget(new MxButton(this.lx + 94, this.botY, 70, 18, (Component)Component.literal((String)"Cancelar"), b -> this.onClose()));
        if (this.orig != null) {
            this.addRenderableWidget(new MxButton(this.lx + 168, this.botY, 70, 18, (Component)Component.literal((String)(this.confirmDel ? "\u00bfSeguro?" : "Eliminar")), b -> {
                if (!this.confirmDel) {
                    this.confirmDel = true;
                    b.setMessage((Component)Component.literal((String)"\u00bfSeguro?"));
                    return;
                }
                Net.CHANNEL.sendToServer((Object)EditPacket.id(4, 0, this.orig.id));
                this.minecraft.setScreen(this.parent);
            }).accent(-43691));
        }
    }

    private void save() {
        this.q.title = this.title.trim();
        this.q.desc = this.desc.trim();
        this.q.icon = this.q.icon == null ? "" : this.q.icon.trim();
        this.q.xp = Math.max(0, QuestEditorScreen.parseInt(this.xpText, 0));
        if (this.q.title.isEmpty()) {
            this.err = "Escribe un t\u00edtulo.";
            return;
        }
        if (this.q.targets.isEmpty()) {
            this.err = "Agrega al menos un objetivo.";
            return;
        }
        this.q.chapter = this.chapterId;
        this.q.id = this.orig == null ? "" : this.orig.id;
        EditPacket.sendQuest(this.q);
        this.minecraft.setScreen(this.parent);
    }

    private int slotAt(List<String> l, int ox, int oy, double mx, double my) {
        for (int i = 0; i < l.size(); ++i) {
            if (!Ui.in(mx, my, ox + i % 8 * 17, oy + i / 8 * 17, 16, 16)) continue;
            return i;
        }
        return -1;
    }

    private int gridIndexAt(double mx, double my) {
        int cols = this.cols();
        int count = this.gridCount();
        for (int r = 0; r < GRID_ROWS; ++r) {
            for (int c = 0; c < cols; ++c) {
                int idx = (this.gridScroll + r) * cols + c;
                if (idx >= count) {
                    return -1;
                }
                if (!Ui.in(mx, my, this.rx + c * 18, this.gy + r * 18, 18, 18)) continue;
                return idx;
            }
        }
        return -1;
    }

    public boolean mouseClicked(double mx, double my, int btn) {
        int gi;
        if (btn == 0 && this.fmt.click(this.mxx, this.fmtY, mx, my)) {
            return true;
        }
        if (btn == 1) {
            int i = this.slotAt(this.q.targets, this.lx, this.tgtY, mx, my);
            if (i >= 0) {
                this.q.targets.remove(i);
                this.refreshCounts();
                return true;
            }
            i = this.slotAt(this.q.rewards, this.lx, this.rewY, mx, my);
            if (i >= 0) {
                this.q.rewards.remove(i);
                this.refreshCounts();
                return true;
            }
        }
        if (btn == 0 && (gi = this.gridIndexAt(mx, my)) >= 0) {
            if (this.invActive()) {
                this.addFromInventory(this.invCache.get(gi), QuestEditorScreen.hasControlDown());
            } else {
                this.addId(this.filtered.get(gi), QuestEditorScreen.hasShiftDown() ? 10 : 1);
            }
            return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    private void bump(List<String> l, int i, int sign, int cap) {
        int step = QuestEditorScreen.hasControlDown() ? 100 : (QuestEditorScreen.hasShiftDown() ? 10 : 1);
        ItemSpec sp = ItemSpec.parse(l.get(i));
        int n = Mth.clamp((int) (sp.count + sign * step), (int) 1, (int) cap);
        l.set(i, ItemSpec.encode(sp.id, sp.nbt, n));
    }

    public boolean mouseScrolled(double mx, double my, double delta) {
        int sign = delta > 0.0 ? 1 : -1;
        int i = this.slotAt(this.q.targets, this.lx, this.tgtY, mx, my);
        if (i >= 0) {
            this.bump(this.q.targets, i, sign, 100000);
            return true;
        }
        i = this.slotAt(this.q.rewards, this.lx, this.rewY, mx, my);
        if (i >= 0) {
            this.bump(this.q.rewards, i, sign, 2304);
            return true;
        }
        if (Ui.in(mx, my, this.rx, this.gy, this.rw, GRID_H)) {
            this.gridScroll = Mth.clamp((int)(this.gridScroll - sign), (int)0, (int)this.maxScroll());
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    private void drawEntries(GuiGraphics g, List<String> l, int ox, int oy, int mx, int my, boolean targets) {
        for (int i = 0; i < l.size(); ++i) {
            int x = ox + i % 8 * 17;
            int y = oy + i / 8 * 17;
            String raw = l.get(i);
            String id = Entry.idOf(raw);
            int n = Quest.countOf(raw);
            Ui.slot(g, x - 1, y - 1, false);
            ItemStack st = targets ? Icons.target(this.q.type, id) : Icons.spec(raw);
            if (st != null) {
                g.renderItem(st, x, y);
            }
            if (n > 1) {
                String s = n >= 10000 ? n / 1000 + "k" : String.valueOf(n);
                g.pose().pushPose();
                g.pose().translate(0.0f, 0.0f, 200.0f);
                g.drawString(this.font, s, x + 17 - this.font.width(s), y + 8, -1, true);
                g.pose().popPose();
            }
            if (!Ui.in(mx, my, x, y, 16, 16)) continue;
            String hint = "x" + n + "  (clic der.: quitar, rueda: cantidad)";
            if (targets) {
                this.hoverTip = Component.literal((String) (Icons.targetName(this.q.type, id).getString() + " " + hint));
            } else if (st != null) {
                this.hoverStack = st;
                this.hoverExtra = Component.literal((String) hint);
            }
        }
    }

    private void drawPreview(GuiGraphics g) {
        List t;
        Ui.inset(g, this.mxx, this.pvY, 156, this.pvH);
        g.enableScissor(this.mxx + 2, this.pvY + 2, this.mxx + 154, this.pvY + this.pvH - 2);
        int x = this.mxx + 5;
        int y = this.pvY + 5;
        ItemStack ic = Icons.quest(this.q);
        if (ic != null) {
            g.renderItem(ic, x, y);
        }
        if (!(t = this.font.split((FormattedText)TextFmt.parse(this.title.isEmpty() ? "(sin t\u00edtulo)" : this.title), 122)).isEmpty()) {
            g.drawString(this.font, (FormattedCharSequence)t.get(0), x + 20, y + 4, -1, true);
        }
        y += 22;
        if (!this.desc.isEmpty()) {
            for (FormattedCharSequence line : this.font.split((FormattedText)TextFmt.parse(this.desc), 146)) {
                g.drawString(this.font, line, x, y, -3557728, false);
                y += 10;
            }
            y += 3;
        }
        String verb = this.q.type.equals("kill") ? "Elimina" : (this.q.type.equals("obtain") ? "Consigue" : "Craftea");
        for (String tg : this.q.targets) {
            String id = Entry.idOf(tg);
            String nm = Icons.targetName(this.q.type, id).getString();
            g.drawString(this.font, Ui.fit(this.font, verb + " " + Quest.countOf(tg) + " " + nm, 146), x, y, -11141291, false);
            y += 10;
        }
        if (!this.q.rewards.isEmpty() || this.xpText.matches("[1-9]\\d*")) {
            String rs = "Premio: " + this.q.rewards.size() + " item(s)" + (String)(this.xpText.matches("[1-9]\\d*") ? " + " + this.xpText + " XP" : "");
            g.drawString(this.font, Ui.fit(this.font, rs, 146), x, y += 3, -14741, false);
        }
        g.disableScissor();
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        ItemStack qi;
        this.fmt.track();
        this.hoverTip = null;
        this.hoverStack = null;
        this.hoverExtra = null;
        this.frame(g, (this.orig == null ? "NUEVA MISI\u00d3N" : "EDITAR MISI\u00d3N") + "  -  " + this.chapterName());
        this.label(g, "Tipo de misi\u00f3n", this.lx, this.cy);
        this.label(g, "T\u00edtulo", this.mxx, this.cy);
        this.label(g, "Descripci\u00f3n", this.mxx, this.cy + 28);
        this.label(g, "Colores y formato", this.mxx, this.cy + 56);
        this.fmt.render(g, this.mxx, this.fmtY, mx, my);
        this.label(g, "Vista previa", this.mxx, this.cy + 116);
        this.drawPreview(g);
        this.drawEntries(g, this.q.targets, this.lx, this.tgtY, mx, my, true);
        this.drawEntries(g, this.q.rewards, this.lx, this.rewY, mx, my, false);
        int cols = this.cols();
        boolean mobs = this.mobMode();
        boolean inv = this.invActive();
        if (inv) {
            this.refreshInv();
        }
        int count = this.gridCount();
        for (int r = 0; r < GRID_ROWS; ++r) {
            for (int c = 0; c < cols; ++c) {
                int idx = (this.gridScroll + r) * cols + c;
                int x = this.rx + c * 18;
                int y = this.gy + r * 18;
                if (idx >= count) {
                    Ui.slot(g, x, y, false);
                    continue;
                }
                boolean hov = Ui.in(mx, my, x, y, 18, 18);
                Ui.slot(g, x, y, hov);
                if (inv) {
                    ItemStack st = this.invCache.get(idx);
                    g.renderItem(st, x + 1, y + 1);
                    g.renderItemDecorations(this.font, st, x + 1, y + 1);
                    if (hov) {
                        this.hoverStack = st;
                        this.hoverExtra = Component.literal((String) "Clic: a\u00f1adir x" + st.getCount() + "  (Ctrl: x1)");
                    }
                    continue;
                }
                String id = this.filtered.get(idx);
                ItemStack st = mobs ? Icons.egg(id) : Icons.stack(id, 1);
                if (st != null) {
                    g.renderItem(st, x + 1, y + 1);
                }
                if (!hov) continue;
                this.hoverTip = Component.literal((String) (Icons.targetName(mobs ? "kill" : "obtain", id).getString() + "  " + id));
            }
        }
        if (this.maxScroll() > 0) {
            int total = (count + cols - 1) / cols;
            int bh = Math.max(8, GRID_H * GRID_ROWS / Math.max(GRID_ROWS, total));
            int by = this.gy + (GRID_H - bh) * this.gridScroll / Math.max(1, this.maxScroll());
            g.fill(this.rx + this.rw - 2, this.gy, this.rx + this.rw, this.gy + GRID_H, 0x55000000);
            g.fill(this.rx + this.rw - 2, by, this.rx + this.rw, by + bh, -14741);
        }
        String what = inv ? "Inventario (" : (mobs ? "Mobs (" : "Items (");
        g.drawString(this.font, what + count + ")", this.rx, this.gy + GRID_H + 3, -7570788, false);
        this.label(g, "XP", this.rx, this.cy + 104);
        ItemStack itemStack = qi = this.q.icon == null || this.q.icon.isBlank() ? null : Icons.stack(this.q.icon, 1);
        if (qi != null) {
            Ui.slot(g, this.rx + this.rw - 18, this.cy + 113, false);
            g.renderItem(qi, this.rx + this.rw - 17, this.cy + 114);
        }
        int hy = this.cy + 174;
        for (FormattedCharSequence line : this.font.split((FormattedText)Component.literal((String)"Clic en un item: a\u00f1adir (Shift x10). Rueda sobre un slot: cantidad. Clic der.: quitar. Recompensas: bot\u00f3n Inventario para usar items custom."), this.rw)) {
            if (hy + 8 > this.botY - 2) break;
            g.drawString(this.font, line, this.rx, hy, -7570788, false);
            hy += 9;
        }
        if (!this.err.isEmpty()) {
            g.drawString(this.font, Ui.fit(this.font, this.err, this.px + this.pw - 10 - (this.lx + 244)), this.lx + 244, this.botY + 5, -43691, false);
        }
        super.render(g, mx, my, pt);
        if (this.hoverStack != null) {
            List<Component> lines = new ArrayList<Component>(Screen.getTooltipFromItem(this.minecraft, this.hoverStack));
            if (this.hoverExtra != null) {
                lines.add(this.hoverExtra.copy().withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            }
            g.renderComponentTooltip(this.font, lines, mx, my);
        } else if (this.hoverTip != null) {
            g.renderTooltip(this.font, this.hoverTip, mx, my);
        }
    }

    private String chapterName() {
        Chapter c = ClientData.data.chapter(this.chapterId);
        return c == null ? "" : TextFmt.strip(c.name);
    }

    static {
        ITEM_NAMES = new HashMap<String, String>();
        MOB_NAMES = new HashMap<String, String>();
    }
}

