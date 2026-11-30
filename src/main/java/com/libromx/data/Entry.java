/*
 * Decompiled with CFR 0.152.
 */
package com.libromx.data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Entry {
    public static final String[] LEVELS = new String[]{"peaceful", "easy", "normal", "hard", "custom"};
    public static final String[] LEVEL_LABEL = new String[]{"Pac\u00edfico", "F\u00e1cil", "Normal", "Dif\u00edcil", "Personalizado"};
    public static final int[] LEVEL_COLOR = new int[]{8379391, 0x66FF66, 16765774, 0xFF5555, 14191615};
    public String id = "";
    public String title = "";
    public String desc = "";
    public String base = "normal";
    public String label = "";
    public String result = "";
    public List<String> grid = new ArrayList<String>();
    public String icon = "";
    public String color = "";
    public String sound = "chime";
    public boolean toast = true;
    public boolean chat = true;
    public long time = 0L;

    public static String newId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public void fix() {
        if (this.id == null || this.id.isBlank()) {
            this.id = Entry.newId();
        }
        if (this.title == null) {
            this.title = "";
        }
        if (this.desc == null) {
            this.desc = "";
        }
        if (this.base == null) {
            this.base = "normal";
        }
        if (this.label == null) {
            this.label = "";
        }
        if (this.result == null) {
            this.result = "";
        }
        if (this.icon == null) {
            this.icon = "";
        }
        if (this.color == null) {
            this.color = "";
        }
        if (this.sound == null) {
            this.sound = "chime";
        }
        if (this.grid == null) {
            this.grid = new ArrayList<String>();
        }
        ArrayList<String> g = new ArrayList<String>(9);
        for (int i = 0; i < 9; ++i) {
            String s = i < this.grid.size() ? this.grid.get(i) : "";
            g.add(s == null ? "" : s);
        }
        this.grid = g;
    }

    public int levelIndex() {
        for (int i = 0; i < LEVELS.length; ++i) {
            if (!LEVELS[i].equals(this.base)) continue;
            return i;
        }
        return 2;
    }

    public String levelLabel() {
        int i = this.levelIndex();
        if (i == 4) {
            return this.label.isBlank() ? "Especial" : this.label;
        }
        return LEVEL_LABEL[i];
    }

    public int levelColor() {
        return LEVEL_COLOR[this.levelIndex()];
    }

    public int accent(int fallback) {
        return Entry.hex(this.color, fallback);
    }

    public static int hex(String s, int fallback) {
        if (s == null) {
            return fallback;
        }
        String t = s.trim();
        if (t.startsWith("#")) {
            t = t.substring(1);
        }
        if (t.length() != 6) {
            return fallback;
        }
        try {
            return Integer.parseInt(t, 16);
        }
        catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static String idOf(String s) {
        return com.libromx.util.ItemSpec.parse(s).id;
    }

    public static int countOf(String s) {
        if (s == null) {
            return 1;
        }
        int i = s.indexOf(42);
        if (i < 0) {
            return 1;
        }
        try {
            return Math.max(1, Math.min(64, Integer.parseInt(s.substring(i + 1).trim())));
        }
        catch (NumberFormatException e) {
            return 1;
        }
    }
}

