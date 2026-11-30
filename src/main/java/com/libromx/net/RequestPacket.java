/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.libromx.net;

import com.libromx.net.Net;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class RequestPacket {
    public static void encode(RequestPacket m, FriendlyByteBuf b) {
    }

    public static RequestPacket decode(FriendlyByteBuf b) {
        return new RequestPacket();
    }

    public static void handle(RequestPacket m, Supplier<NetworkEvent.Context> sup) {
        NetworkEvent.Context ctx = sup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer p = ctx.getSender();
            if (p != null) {
                Net.sync(p, false);
            }
        });
        ctx.setPacketHandled(true);
    }
}

