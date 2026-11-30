/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 */
package com.libromx.client;

import com.libromx.client.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class Sounds {
    public static final String[] KEYS = new String[]{"none", "chime", "bell", "pling", "levelup", "orb", "complete"};
    public static final String[] LABELS = new String[]{"Silencio", "Cristal", "Campana", "Tintineo", "Nivel", "Orbe", "Logro"};

    private Sounds() {
    }

    public static SoundEvent get(String key) {
        if (key == null) {
            return null;
        }
        return switch (key) {
            case "chime" -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case "bell" -> SoundEvents.BELL_BLOCK;
            case "pling" -> SoundEvents.NOTE_BLOCK_PLING.get();
            case "levelup" -> SoundEvents.PLAYER_LEVELUP;
            case "orb" -> SoundEvents.EXPERIENCE_ORB_PICKUP;
            case "complete" -> SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
            default -> null;
        };
    }

    public static int indexOf(String key) {
        for (int i = 0; i < KEYS.length; ++i) {
            if (!KEYS[i].equals(key)) continue;
            return i;
        }
        return 1;
    }

    public static void play(String key, float pitch) {
        SoundEvent ev = Sounds.get(key);
        if (ev == null || !((Boolean)ClientConfig.SOUNDS.get()).booleanValue()) {
            return;
        }
        Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)ev, (float)pitch));
    }

    public static void preview(String key) {
        SoundEvent ev = Sounds.get(key);
        if (ev != null) {
            Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)ev, (float)1.0f));
        }
    }
}

