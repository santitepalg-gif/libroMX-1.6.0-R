/*
 * Decompiled with CFR 0.152.
 */
package com.libromx.data;

import com.libromx.data.Entry;
import java.util.UUID;

public class Chapter {
    public String id = "";
    public String name = "";
    public String icon = "minecraft:book";
    public String color = "FFC66B";

    public static String newId() {
        return "c" + UUID.randomUUID().toString().substring(0, 6);
    }

    public void fix() {
        if (this.id == null || this.id.isBlank()) {
            this.id = Chapter.newId();
        }
        if (this.name == null) {
            this.name = "";
        }
        if (this.icon == null || this.icon.isBlank()) {
            this.icon = "minecraft:book";
        }
        if (this.color == null || this.color.length() != 6) {
            this.color = "FFC66B";
        }
    }

    public int rgb() {
        return Entry.hex(this.color, 16762475);
    }
}

