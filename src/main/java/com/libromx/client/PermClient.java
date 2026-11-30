/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 */
package com.libromx.client;

import com.libromx.client.ClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class PermClient {
    private PermClient() {
    }

    public static boolean admin() {
        if (ClientData.admin) {
            return true;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft == null ? null : minecraft.player;
        return localPlayer != null && localPlayer.isCreative();
    }
}

