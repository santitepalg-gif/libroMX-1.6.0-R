/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package com.libromx;

import net.minecraft.server.level.ServerPlayer;

public final class PermServer {
    private PermServer() {
    }

    public static boolean isAdmin(ServerPlayer serverPlayer) {
        return serverPlayer.hasPermissions(2) || serverPlayer.isCreative();
    }
}

