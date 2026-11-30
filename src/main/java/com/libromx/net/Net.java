/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.libromx.net;

import com.libromx.data.BookData;
import com.libromx.net.ClaimPacket;
import com.libromx.net.EditPacket;
import com.libromx.net.RequestPacket;
import com.libromx.net.SyncPacket;
import com.libromx.net.ToastPacket;
import com.libromx.server.Actions;
import com.libromx.server.ProgressStore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Net {
    private static final String PROTOCOL = "4";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel((ResourceLocation)new ResourceLocation("libromx", "main"), () -> "4", "4"::equals, "4"::equals);

    private Net() {
    }

    public static void init() {
        int id = 0;
        CHANNEL.registerMessage(id++, RequestPacket.class, RequestPacket::encode, RequestPacket::decode, RequestPacket::handle);
        CHANNEL.registerMessage(id++, SyncPacket.class, SyncPacket::encode, SyncPacket::decode, SyncPacket::handle);
        CHANNEL.registerMessage(id++, EditPacket.class, EditPacket::encode, EditPacket::decode, EditPacket::handle);
        CHANNEL.registerMessage(id++, ClaimPacket.class, ClaimPacket::encode, ClaimPacket::decode, ClaimPacket::handle);
        CHANNEL.registerMessage(id++, ToastPacket.class, ToastPacket::encode, ToastPacket::decode, ToastPacket::handle);
    }

    private static String progressJson(ServerPlayer p) {
        return ProgressStore.get(p.getUUID()).toJson();
    }

    public static void sync(ServerPlayer p, boolean open) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), (Object)new SyncPacket(BookData.server().toJson(), Net.progressJson(p), Actions.isAdmin(p), open));
    }

    public static void syncProgress(ServerPlayer p) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), (Object)new SyncPacket("", Net.progressJson(p), Actions.isAdmin(p), false));
    }

    public static void syncAll(MinecraftServer s) {
        String json = BookData.server().toJson();
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), (Object)new SyncPacket(json, Net.progressJson(p), Actions.isAdmin(p), false));
        }
    }

    public static void toast(ServerPlayer p, ToastPacket t) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), (Object)t);
    }

    public static void toastAll(MinecraftServer s, ToastPacket t) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), (Object)t);
    }
}

