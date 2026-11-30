/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 *  org.apache.logging.log4j.LogManager
 */
package com.libromx.net;

import com.libromx.data.BookData;
import com.libromx.data.Chapter;
import com.libromx.data.Entry;
import com.libromx.data.Quest;
import com.libromx.server.Actions;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.apache.logging.log4j.LogManager;

public class EditPacket {
    public static final int ADD = 0;
    public static final int REMOVE = 1;
    public static final int APPLY = 2;
    public static final int QUEST_SAVE = 3;
    public static final int QUEST_DELETE = 4;
    public static final int CHAPTER_SAVE = 5;
    public static final int CHAPTER_DELETE = 6;
    public static final int QUEST_CHUNK = 7;
    private static final int CHUNK = 9000;
    private static final java.util.Map<java.util.UUID, StringBuilder> CHUNKS = new java.util.HashMap<java.util.UUID, StringBuilder>();
    public final int action;
    public final int book;
    public final int index;
    public final String entry;

    public EditPacket(int action, int book, int index, String entry) {
        this.action = action;
        this.book = book;
        this.index = index;
        this.entry = entry == null ? "" : entry;
    }

    public static EditPacket of(int action, int book, int index, Object obj) {
        return new EditPacket(action, book, index, obj == null ? "" : BookData.NET_GSON.toJson(obj));
    }

    /** Envia una mision al servidor; si es grande (items con NBT) la parte en trozos (limite de 32 KB por paquete). */
    public static void sendQuest(Quest q) {
        String json = BookData.NET_GSON.toJson(q);
        if (json.length() <= CHUNK) {
            Net.CHANNEL.sendToServer((Object) new EditPacket(QUEST_SAVE, 0, -1, json));
            return;
        }
        int pos = 0;
        int idx = 0;
        while (pos < json.length()) {
            int end = Math.min(json.length(), pos + CHUNK);
            if (end < json.length() && Character.isHighSurrogate(json.charAt(end - 1))) {
                end--;
            }
            boolean last = end >= json.length();
            Net.CHANNEL.sendToServer((Object) new EditPacket(QUEST_CHUNK, last ? 1 : 0, idx++, json.substring(pos, end)));
            pos = end;
        }
    }

    public static EditPacket id(int action, int book, String id) {
        return new EditPacket(action, book, -1, id);
    }

    public static void encode(EditPacket m, FriendlyByteBuf b) {
        b.writeByte(m.action);
        b.writeByte(m.book);
        b.writeInt(m.index);
        b.writeUtf(m.entry, Short.MAX_VALUE);
    }

    public static EditPacket decode(FriendlyByteBuf b) {
        return new EditPacket(b.readByte(), b.readByte(), b.readInt(), b.readUtf(Short.MAX_VALUE));
    }

    private static void fail(ServerPlayer p, String err) {
        if (err != null) {
            p.sendSystemMessage((Component)Component.literal((String)err).withStyle(ChatFormatting.RED));
        }
    }

    public static void handle(EditPacket m, Supplier<NetworkEvent.Context> sup) {
        NetworkEvent.Context ctx = sup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer p = ctx.getSender();
            if (p == null) {
                return;
            }
            if (!Actions.isAdmin(p)) {
                EditPacket.fail(p, "Solo en modo creativo o siendo operador puedes editar el libro.");
                LogManager.getLogger((String)"libromx").warn("{} intent\u00f3 editar el libro sin ser administrador (acci\u00f3n {})", (Object)p.getGameProfile().getName(), (Object)m.action);
                return;
            }
            MinecraftServer s = p.getServer();
            if (s == null) {
                return;
            }
            try {
                switch (m.action) {
                    case 0: {
                        Entry e = (Entry)BookData.NET_GSON.fromJson(m.entry, Entry.class);
                        if (e == null) {
                            return;
                        }
                        e.fix();
                        EditPacket.fail(p, Actions.saveEntry(s, m.book, e));
                        break;
                    }
                    case 1: {
                        Actions.remove(s, m.book, m.index);
                        break;
                    }
                    case 2: {
                        Actions.apply(s, m.book, m.index);
                        break;
                    }
                    case 3: {
                        Quest q = (Quest)BookData.NET_GSON.fromJson(m.entry, Quest.class);
                        if (q == null) {
                            return;
                        }
                        q.fix();
                        EditPacket.fail(p, Actions.saveQuest(s, q));
                        break;
                    }
                    case 4: {
                        Actions.deleteQuest(s, m.entry);
                        break;
                    }
                    case 5: {
                        Chapter c = (Chapter)BookData.NET_GSON.fromJson(m.entry, Chapter.class);
                        if (c == null) {
                            return;
                        }
                        EditPacket.fail(p, Actions.saveChapter(s, c));
                        break;
                    }
                    case 6: {
                        Actions.deleteChapter(s, m.entry);
                        break;
                    }
                    case 7: {
                        StringBuilder sb = CHUNKS.computeIfAbsent(p.getUUID(), k -> new StringBuilder());
                        if (m.index == 0) {
                            sb.setLength(0);
                        }
                        if (sb.length() + m.entry.length() > 400000) {
                            CHUNKS.remove(p.getUUID());
                            EditPacket.fail(p, "La misi\u00f3n es demasiado grande.");
                            break;
                        }
                        sb.append(m.entry);
                        if (m.book == 1) {
                            String json = sb.toString();
                            CHUNKS.remove(p.getUUID());
                            Quest cq = (Quest) BookData.NET_GSON.fromJson(json, Quest.class);
                            if (cq != null) {
                                cq.fix();
                                EditPacket.fail(p, Actions.saveQuest(s, cq));
                            }
                        }
                        break;
                    }
                }
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        });
        ctx.setPacketHandled(true);
    }
}

