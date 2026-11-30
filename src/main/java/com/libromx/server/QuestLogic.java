/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraftforge.items.ItemHandlerHelper
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.libromx.server;

import com.libromx.data.BookData;
import com.libromx.data.Entry;
import com.libromx.data.Progress;
import com.libromx.data.Quest;
import com.libromx.data.QuestState;
import com.libromx.net.Net;
import com.libromx.net.ToastPacket;
import com.libromx.server.ProgressStore;
import com.libromx.util.ItemSpec;
import com.libromx.util.TextFmt;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

public final class QuestLogic {
    private static final Set<UUID> DIRTY = new HashSet<UUID>();
    private static int tick = 0;

    private QuestLogic() {
    }

    private static Progress prog(ServerPlayer p) {
        return ProgressStore.get(p.getUUID());
    }

    private static void mark(ServerPlayer p) {
        DIRTY.add(p.getUUID());
        ProgressStore.markDirty();
    }

    public static void onKill(ServerPlayer p, LivingEntity victim) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(victim.getType());
        if (key != null) {
            QuestLogic.add(p, "kill", key.toString(), 1);
        }
    }

    public static void onCraft(ServerPlayer p, ItemStack st) {
        if (st.isEmpty()) {
            return;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(st.getItem());
        if (key != null) {
            QuestLogic.add(p, "craft", key.toString(), st.getCount());
        }
    }

    private static boolean open(Quest q, Progress pr, BookData d) {
        return !pr.claimed.contains(q.id) && !pr.done.contains(q.id) && QuestState.unlocked(q, pr, d);
    }

    private static void add(ServerPlayer p, String type, String id, int amount) {
        BookData d = BookData.server();
        Progress pr = QuestLogic.prog(p);
        boolean any = false;
        for (Quest q : d.quests) {
            if (!q.type.equals(type) || !QuestLogic.open(q, pr, d)) continue;
            int[] c = pr.counts(q);
            boolean changed = false;
            for (int i = 0; i < q.targets.size(); ++i) {
                int nv;
                if (!q.targetId(i).equals(id) || (nv = Math.min(q.need(i), c[i] + amount)) == c[i]) continue;
                c[i] = nv;
                changed = true;
            }
            if (!changed) continue;
            any = true;
            QuestLogic.checkDone(p, q, pr);
        }
        if (any) {
            QuestLogic.mark(p);
        }
    }

    public static void scanObtain(ServerPlayer p) {
        BookData d = BookData.server();
        Progress pr = QuestLogic.prog(p);
        Map<String, Integer> have = null;
        boolean any = false;
        for (Quest q : d.quests) {
            if (!q.type.equals("obtain") || !QuestLogic.open(q, pr, d)) continue;
            if (have == null) {
                have = QuestLogic.inventoryCounts(p);
            }
            int[] c = pr.counts(q);
            boolean changed = false;
            for (int i = 0; i < q.targets.size(); ++i) {
                int nv = Math.min(q.need(i), have.getOrDefault(q.targetId(i), 0));
                if (nv == c[i]) continue;
                c[i] = nv;
                changed = true;
            }
            if (!changed) continue;
            any = true;
            QuestLogic.checkDone(p, q, pr);
        }
        if (any) {
            QuestLogic.mark(p);
        }
    }

    private static Map<String, Integer> inventoryCounts(ServerPlayer p) {
        HashMap<String, Integer> m = new HashMap<String, Integer>();
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); ++i) {
            ResourceLocation k;
            ItemStack st = inv.getItem(i);
            if (st.isEmpty() || (k = ForgeRegistries.ITEMS.getKey(st.getItem())) == null) continue;
            m.merge(k.toString(), st.getCount(), Integer::sum);
        }
        return m;
    }

    private static void checkDone(ServerPlayer p, Quest q, Progress pr) {
        int[] c = pr.counts(q);
        for (int i = 0; i < q.targets.size(); ++i) {
            if (c[i] >= q.need(i)) continue;
            return;
        }
        if (!pr.done.add(q.id)) {
            return;
        }
        MutableComponent msg = Component.literal((String)"[Misi\u00f3n] ").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}).append((Component)Component.literal((String)"\u00a1Completada! ").withStyle(ChatFormatting.GREEN)).append((Component)TextFmt.parse(q.title)).append((Component)Component.literal((String)"  Abre el libro (G) para reclamar.").withStyle(ChatFormatting.GRAY));
        p.sendSystemMessage((Component)msg);
        Net.toast(p, new ToastPacket("\u00a1Misi\u00f3n completada!", q.title, q.iconId(), 0x55FF55, "complete", true));
    }

    public static boolean claim(ServerPlayer p, String id) {
        BookData d = BookData.server();
        Quest q = d.quest(id);
        if (q == null) {
            return false;
        }
        Progress pr = QuestLogic.prog(p);
        QuestState st = QuestState.of(q, pr, d);
        if (st != QuestState.READY) {
            p.sendSystemMessage((Component)Component.literal((String)(st == QuestState.CLAIMED ? "Ya reclamaste esta misi\u00f3n." : "A\u00fan no completas esta misi\u00f3n.")).withStyle(ChatFormatting.RED));
            return false;
        }
        if (q.consume && q.type.equals("obtain")) {
            int i;
            Map<String, Integer> have = QuestLogic.inventoryCounts(p);
            for (i = 0; i < q.targets.size(); ++i) {
                if (have.getOrDefault(q.targetId(i), 0) >= q.need(i)) continue;
                p.sendSystemMessage((Component)Component.literal((String)"Te faltan items en el inventario para entregar.").withStyle(ChatFormatting.RED));
                pr.done.remove(q.id);
                pr.counts.remove(q.id);
                QuestLogic.mark(p);
                Net.syncProgress(p);
                return false;
            }
            for (i = 0; i < q.targets.size(); ++i) {
                QuestLogic.take(p, q.targetId(i), q.need(i));
            }
        }
        for (String r : q.rewards) {
            ItemSpec sp = ItemSpec.parse(r);
            ItemStack proto = sp.toStack();
            if (proto.isEmpty()) continue;
            int max = Math.max(1, proto.getMaxStackSize());
            for (int left = sp.count; left > 0; ) {
                int n = Math.min(left, max);
                ItemStack stack = proto.copy();
                stack.setCount(n);
                ItemHandlerHelper.giveItemToPlayer((Player) p, stack);
                left -= n;
            }
        }
        if (q.xp > 0) {
            p.giveExperiencePoints(q.xp);
        }
        pr.claimed.add(q.id);
        QuestLogic.mark(p);
        Net.toast(p, new ToastPacket("Recompensa reclamada", q.title, q.iconId(), 16762475, "levelup", true));
        QuestLogic.scanObtain(p);
        Net.syncProgress(p);
        return true;
    }

    private static void take(ServerPlayer p, String id, int amount) {
        Inventory inv = p.getInventory();
        int left = amount;
        for (int i = 0; i < inv.getContainerSize() && left > 0; ++i) {
            ResourceLocation k;
            ItemStack st = inv.getItem(i);
            if (st.isEmpty() || (k = ForgeRegistries.ITEMS.getKey(st.getItem())) == null || !k.toString().equals(id)) continue;
            int n = Math.min(left, st.getCount());
            st.shrink(n);
            left -= n;
        }
        inv.setChanged();
    }

    public static void reset(ServerPlayer p) {
        ProgressStore.reset(p.getUUID());
        Net.syncProgress(p);
    }

    public static boolean forceComplete(ServerPlayer p, String id) {
        BookData d = BookData.server();
        Quest q = d.quest(id);
        if (q == null) {
            return false;
        }
        Progress pr = QuestLogic.prog(p);
        int[] c = pr.counts(q);
        for (int i = 0; i < q.targets.size(); ++i) {
            c[i] = q.need(i);
        }
        QuestLogic.checkDone(p, q, pr);
        QuestLogic.mark(p);
        return true;
    }

    public static void tick(MinecraftServer s) {
        if (++tick % 20 == 0) {
            boolean obtain = false;
            for (Quest q : BookData.server().quests) {
                if (!q.type.equals("obtain")) continue;
                obtain = true;
                break;
            }
            if (obtain) {
                for (ServerPlayer p : s.getPlayerList().getPlayers()) {
                    QuestLogic.scanObtain(p);
                }
            }
        }
        if (tick % 5 == 0 && !DIRTY.isEmpty()) {
            for (UUID id : DIRTY) {
                ServerPlayer p;
                p = s.getPlayerList().getPlayer(id);
                if (p == null) continue;
                Net.syncProgress(p);
            }
            DIRTY.clear();
        }
        if (tick % 1200 == 0) {
            ProgressStore.save(s);
        }
    }
}

