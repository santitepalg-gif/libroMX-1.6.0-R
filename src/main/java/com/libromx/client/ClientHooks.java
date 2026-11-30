/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.components.toasts.Toast
 *  net.minecraft.client.gui.screens.Screen
 */
package com.libromx.client;

import com.libromx.client.ClientConfig;
import com.libromx.client.ClientData;
import com.libromx.client.MenuScreen;
import com.libromx.client.MxToast;
import com.libromx.client.Refreshable;
import com.libromx.client.Sounds;
import com.libromx.data.BookData;
import com.libromx.data.Progress;
import com.libromx.net.SyncPacket;
import com.libromx.net.ToastPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.Screen;

public final class ClientHooks {
    private ClientHooks() {
    }

    public static void reset() {
        ClientData.data = new BookData();
        ClientData.progress = new Progress();
        ClientData.admin = false;
    }

    public static void onSync(SyncPacket m) {
        Minecraft mc = Minecraft.getInstance();
        if (!m.bookJson.isEmpty()) {
            ClientData.data = BookData.fromJson(m.bookJson);
        }
        ClientData.progress = Progress.fromJson(m.progressJson);
        ClientData.admin = m.admin;
        Screen screen = mc.screen;
        if (screen instanceof Refreshable) {
            Refreshable r = (Refreshable)screen;
            r.onData();
        } else if (m.open && screen == null) {
            mc.setScreen((Screen)new MenuScreen());
        }
    }

    public static void onToast(ToastPacket m) {
        Minecraft mc = Minecraft.getInstance();
        if (m.show && ((Boolean)ClientConfig.TOASTS.get()).booleanValue()) {
            mc.getToasts().addToast((Toast)new MxToast(m.title, m.body, m.icon, m.color, (long)((Integer)ClientConfig.TOAST_SECONDS.get()).intValue() * 1000L));
        }
        Sounds.play(m.sound, 1.0f);
    }
}

