/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.libromx.client;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue TOASTS;
    public static final ForgeConfigSpec.BooleanValue SOUNDS;
    public static final ForgeConfigSpec.IntValue TOAST_SECONDS;

    private ClientConfig() {
    }

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        TOASTS = b.comment("Mostrar avisos emergentes (toasts) de Libro MX").define("toasts", true);
        SOUNDS = b.comment("Reproducir los sonidos de los avisos y misiones").define("sounds", true);
        TOAST_SECONDS = b.comment("Segundos que dura cada aviso en pantalla").defineInRange("toastSeconds", 6, 2, 20);
        SPEC = b.build();
    }
}

